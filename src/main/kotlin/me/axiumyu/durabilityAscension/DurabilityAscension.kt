package me.axiumyu.durabilityAscension

import io.papermc.paper.datacomponent.DataComponentTypes
import me.axiumyu.durabilityAscension.config.Config
import me.axiumyu.durabilityAscension.items.ItemFactory.getResidueItem
import me.axiumyu.durabilityAscension.listener.AnvilUpgrade
import me.axiumyu.durabilityAscension.listener.GetSmeltery
import me.axiumyu.durabilityAscension.listener.OnSmelt
import me.axiumyu.durabilityAscension.listener.SmelteryChange
import net.kyori.adventure.text.minimessage.MiniMessage
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.configuration.ConfigurationSection
import org.bukkit.configuration.file.YamlConfiguration
import org.bukkit.inventory.BlastingRecipe
import org.bukkit.inventory.RecipeChoice
import org.bukkit.plugin.java.JavaPlugin
import java.util.*

/**
 * DurabilityAscension - 突破装备耐久上限
 * * 核心逻辑 (v2 - 原版高炉版)：
 * 1. 蹲下右键满级信标 + 手持高炉 -> 获得特殊熔炼池(高炉方块)
 * 2. 放置熔炼池 -> 打开原版高炉界面 -> 放入燃料和装备
 * 3. 熔炼完成 -> 触发事件 -> 替换产物为精髓
 * 4. 铁砧 + 装备 + 精髓 -> 提升最大耐久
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

        lateinit var defaultConfig: Config

        @JvmField
        val specificConfig : HashMap<Material, Config> = HashMap()
    }

    override fun onEnable() {
        saveDefaultConfig()
        loadConfigValues()

        // 注册配方
        registerRecipes()

        listOf(AnvilUpgrade, GetSmeltery, OnSmelt, SmelteryChange).forEach {
            server.pluginManager.registerEvents(it, this)
        }
        getCommand("durabilityascension")?.setExecutor(MainCommand)

        logger.info("DurabilityAscension 已加载 - 原版高炉适配模式")
    }

    fun loadConfigValues() {
        // 默认配置
        defaultConfig = createConfig(config)

        // 特定配置
        val itemsDir = plugin.dataFolder.resolve("items")
        if (!itemsDir.exists()) return
        itemsDir.walk().filter { it.isFile && it.extension == "yml" }.forEach {
            val mat = Material.matchMaterial(it.nameWithoutExtension.uppercase(Locale.ROOT)) ?: return@forEach
            val specConfig = YamlConfiguration.loadConfiguration(it)
            specificConfig[mat] = createConfig(specConfig)
        }
    }

    private fun createConfig(config : ConfigurationSection): Config = Config(
        config.getDouble("calculation.weight.enchantment.base", 1.0),
        config.getDouble("calculation.weight.enchantment.curse-add", 1.2),
        config.getDouble("calculation.weight.enchantment.treasure-add", 1.2),
        config.getDouble("calculation.weight.durability-percent", 2.5),
        config.getDouble("calculation.weight.max-durability", 0.5),
        config.getDouble("calculation.weight.rarity", 4.0),
        config.getDouble("calculation.weight.enchantment.low-border", 0.5),
        config.getDouble("boost.durability-per-quality", 0.5),
        config.getInt("smelt.time", 300)
    )

    // ==========================================
    // 配方注册逻辑 (Recipe Logic)
    // ==========================================

    private fun registerRecipes() {
        val residue = getResidueItem()
//        val recipeIterator = server.recipeIterator()

        // 1. 清理原版冲突配方 (比如 铁胸甲->铁粒)
        // 为了避免 ConcurrentModificationException，先收集要删除的 Key
//        val recipesToRemove = mutableListOf<NamespacedKey>()
//        while (recipeIterator.hasNext()) {
//            val recipe = recipeIterator.next() ?: continue
//        }

        // 注意：遍历所有配方开销较大，且直接移除原版配方可能会影响其他数据包
        // 这里采用更安全的策略：我们只添加新配方。
        // 由于我们的配方是 ExactChoice (针对具体物品)，且在 SmeltEvent 中会拦截，
        // 只要能让高炉跑起来就行。
        // 但为了统一时间，最好还是覆盖。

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
                defaultConfig.smeltTime
            )

            server.addRecipe(recipe)
        }
        logger.info("已注册装备熔炼配方。")
    }
}