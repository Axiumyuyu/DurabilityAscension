package me.axiumyu.durabilityAscension

import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import me.axiumyu.durabilityAscension.Util.fullNameSpace
import me.axiumyu.durabilityAscension.config.ItemConfig
import me.axiumyu.durabilityAscension.config.EnchantmentAnalyzer.analyzeAndDump
import me.axiumyu.durabilityAscension.item.ItemFactory.getResidueItem
import me.axiumyu.durabilityAscension.listener.AnvilUpgrade
import me.axiumyu.durabilityAscension.listener.GetSmeltery
import me.axiumyu.durabilityAscension.listener.OnSmelt
import me.axiumyu.durabilityAscension.listener.SmelteryChange
import me.axiumyu.durabilityAscension.scoretest.TestCommand
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.BlastingRecipe
import org.bukkit.inventory.RecipeChoice
import org.bukkit.plugin.java.JavaPlugin
import java.io.File
import java.util.*
import kotlin.collections.forEach

/**
 * DurabilityAscension - 突破装备耐久上限
 * * 核心逻辑：
 * 1. 蹲下右键满级信标 + 手持高炉 -> 获得特殊熔炼池(高炉方块)
 * 2. 放置熔炼池 -> 打开原版高炉界面 -> 放入燃料和装备
 * 3. 熔炼完成 -> 触发事件 -> 替换产物为精髓
 * 4. 铁砧 : 装备 + 精髓 -> 提升最大耐久
 */
class DurabilityAscension : JavaPlugin() {

    companion object {
        @JvmField
        val mm = MiniMessage.miniMessage()

        @JvmField
        val IS_SMELTERY = NamespacedKey("durability", "is_smeltery")

        @JvmField
        val ESSENCE_TYPE = NamespacedKey("durability", "essence_target_type")

        @JvmField
        val ESSENCE_QUALITY = NamespacedKey("durability", "essence_quality")

        // 中间产物标记
        @JvmField
        val IS_RESIDUE = NamespacedKey("durability", "is_residue")

        val plugin by lazy { getPlugin(DurabilityAscension::class.java) }

        var defaultItemConfig: ItemConfig = ItemConfig(
            enchantAmplifier = 1.0,
            enchantTreasureScore = 1.2,
            enchantCurseScore = 1.2,
            lowBorder = 0.5,
            maxBonus = 1.5,
            durabilityAmplifier = 1.0,
            durabilityBaseScore = 30.0,
            durabilityPercentScore = 1.5,
            maxDurabilityScore = 0.5,
            rarityAmplifier = 4.0,
            trimScore = 10.0,
            boostRate = 0.5,
            smeltTime = 300
        )

        @JvmField
        val specificConfig : HashMap<Material, ItemConfig> = HashMap()

        @JvmField
        val enchantConfig : HashMap<Enchantment, Double> = HashMap()
    }

    override fun onEnable() {
        saveDefaultConfig()
        saveResource("items/DIAMOND_SWORD.yml",false)
        saveResource("enchants.yml",false)
        loadConfigValues()

        // 注册配方
        registerRecipes()

        listOf(AnvilUpgrade, GetSmeltery, OnSmelt, SmelteryChange).forEach {
            server.pluginManager.registerEvents(it, this)
        }
        getCommand("durabilityascension")?.setExecutor(MainCommand)
        getCommand("test")?.setExecutor(TestCommand)

        server.scheduler.runTaskAsynchronously(plugin, Runnable {
            try {
                analyzeAndDump()
            } catch (e: Exception) {
                e.printStackTrace()
                server.sendMessage(mm.deserialize("<red>分析过程中发生错误，请查看后台报错。"))
            }
        })

        logger.info("DurabilityAscension 已加载")
    }

    fun loadConfigValues() {
        reloadConfig()
        enchantConfig.clear()
        specificConfig.clear()

        // 默认配置
        defaultItemConfig = createConfig(config)

        // 特定附魔配置
        val enchantFile = YamlConfiguration.loadConfiguration(File("enchants.yml"))
        enchantFile.getKeys(false).forEach {
            val enchant = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT).get(fullNameSpace(it))
            if (enchant == null) {
                logger.warning("未知的附魔: $it")
                return@forEach
            }
            enchantConfig[enchant] = enchantFile.getDouble(it)
        }

        // 特定物品配置
        val itemsDir = plugin.dataFolder.resolve("items")
        if (!itemsDir.exists()) return
        itemsDir.walk().filter { it.isFile && it.extension == "yml" }.forEach {
            val mat = Material.matchMaterial(it.nameWithoutExtension)
            if (mat == null) {
                logger.warning("未知的物品类型: ${it.nameWithoutExtension}")
                return@forEach
            }
            val specConfig = YamlConfiguration.loadConfiguration(it)
            specificConfig[mat] = createConfig(specConfig)
        }

    }

    private fun createConfig(config : ConfigurationSection): ItemConfig {
        val weightConfig = config.getConfigurationSection("calculation.weight")

        return ItemConfig(

            enchantAmplifier = weightConfig?.getDouble("enchantment.amplifier") ?: 1.0,
            enchantTreasureScore = weightConfig?.getDouble("enchantment.curse-add") ?: 1.2,
            enchantCurseScore = weightConfig?.getDouble("enchantment.treasure-add") ?: 1.2,
            lowBorder = weightConfig?.getDouble("enchantment.low-border") ?: 0.5,
            maxBonus = weightConfig?.getDouble("enchantment.max-level-bonus") ?: 1.5,

            durabilityAmplifier = weightConfig?.getDouble("durability.amplifier") ?: 5.0,
            durabilityBaseScore = weightConfig?.getDouble("durability.base") ?: 30.0,
            durabilityPercentScore = weightConfig?.getDouble("durability.durability-percent") ?: 2.5,
            maxDurabilityScore = weightConfig?.getDouble("durability.max-durability") ?: 0.5,

            rarityAmplifier = weightConfig?.getDouble("rarity.amplifier") ?: 4.0,
            trimScore = weightConfig?.getDouble("rarity.trim") ?: 1.1,

            boostRate = config.getDouble("boost.durability-per-quality", 0.5),
            smeltTime = config.getInt("smelt.time", 300)
        )    }

    // 配方注册逻辑 (Recipe Logic)
    private fun registerRecipes() {
        val residue = getResidueItem()

        // 简易方案：遍历所有有耐久的物品，注册 BlastingRecipe
        Material.entries.filter {
            it.isItem && it.hasDefaultData(DataComponentTypes.MAX_DAMAGE)
        }.forEach { mat ->
            val key = NamespacedKey(this, "smelt_${mat.name.lowercase(Locale.ROOT)}")

            // 移除可能存在的旧配方(重载插件时)
            server.removeRecipe(key)

            // 创建高炉配方
            // 输入: 该装备
            // 输出: 废渣 (在事件中会被替换，如果是在特殊高炉里)
            // 时间: 配置的时间
            val recipe = BlastingRecipe(
                key,
                residue,
                RecipeChoice.MaterialChoice(mat),
                0f, // 经验值，我们设为0，或者可以在事件中给玩家
                defaultItemConfig.smeltTime
            )

            server.addRecipe(recipe)
        }
        logger.info("已注册装备熔炼配方。")
    }
}