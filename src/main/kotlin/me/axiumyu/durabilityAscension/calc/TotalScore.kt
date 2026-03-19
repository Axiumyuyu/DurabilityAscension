package me.axiumyu.durabilityAscension.calc

import me.axiumyu.durabilityAscension.DurabilityAscension
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.defaultItemConfig
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.enchantConfig
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.specificConfig
import me.axiumyu.durabilityAscension.Util.isCurse
import me.axiumyu.durabilityAscension.Util.isTreasures
import me.axiumyu.durabilityAscension.config.ItemConfig
import org.bukkit.Bukkit
import org.bukkit.Bukkit.getServer
import org.bukkit.inventory.ItemFactory
import org.bukkit.inventory.ItemRarity
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.ArmorMeta
import org.bukkit.inventory.meta.Damageable
import org.bukkit.inventory.meta.Repairable
import kotlin.math.max

object TotalScore {
    @JvmStatic
    fun calculateQuality(item: ItemStack): Double {
        val thisConfig = specificConfig[item.type] ?: defaultItemConfig
        return evaluateItem(item, thisConfig)

    }
    /**
     * 评估物品的总分数
     * @param item 需要评估的物品
     * @param config 评估权重配置
     * @return 物品最终得分
     */
    private fun evaluateItem(item: ItemStack, config: ItemConfig): Double {

        val durabilityScore = calculateDurabilityScore(item, config)
        getServer().sendPlainMessage("Durability Score: $durabilityScore")
        val enchantScore = calculateEnchantScore(item, config)
        getServer().sendPlainMessage("Enchant Score: $enchantScore")
        val specialScore = calculateSpecialScore(item, config)
        getServer().sendPlainMessage("Special Score: $specialScore")


        return durabilityScore + enchantScore + specialScore
    }

    /**
     * 计算耐久板块分数
     */
    private fun calculateDurabilityScore(item: ItemStack, config: ItemConfig): Double {
        val meta = item.itemMeta as? Damageable ?: return 0.0
        getServer().sendPlainMessage("is Damagable")
        val defaultMaxDurability = item.type.maxDurability.toDouble()

        // 兼容 1.21+ 的自定义最大耐久度 (DataComponentTypes.MAX_DAMAGE)
        val currentMaxDurability = if (meta.hasMaxDamage()) meta.maxDamage.toDouble() else defaultMaxDurability
        val currentDamage = if (meta.hasDamage()) meta.damage.toDouble() else 0.0
        val remainingDurability = max(0.0, currentMaxDurability - currentDamage)

        // 1. 剩余耐久百分比
        val percent = remainingDurability / currentMaxDurability

        // 2. 最大耐久偏移乘区计算
        val maxRatio = currentMaxDurability / defaultMaxDurability
        val maxMultiplier = if (maxRatio < 1.0) {
            1.0
        } else {
            maxRatio * config.maxDurabilityScore
        }

        // 最终公式：基础分 * (剩余百分比 * 百分比权重) * 最大耐久偏移乘区 * 耐久板块总权重
        // 这里融入了 config.durabilityPercentScore，如果不希望百分比被放缩，可在配置中填 1.0
        getServer().sendPlainMessage("""
            config.durabilityBaseScore:${config.durabilityBaseScore},
            percent:$percent,
            config.durabilityPercentScore:${config.durabilityPercentScore},
            maxMultiplier:$maxMultiplier,
            config.durabilityAmplifier:${config.durabilityAmplifier}
        """.trimIndent())
        return config.durabilityBaseScore * (percent * config.durabilityPercentScore) * maxMultiplier * config.durabilityAmplifier
    }

    /**
     * 计算附魔板块分数
     */
    private fun calculateEnchantScore(item: ItemStack, config: ItemConfig): Double {
        if (!item.hasItemMeta() || !item.itemMeta.hasEnchants()) return 0.0

        var totalEnchantsScore = 0.0

        for ((enchantment, level) in item.enchantments) {
            val correction = enchantConfig[enchantment] ?: 1.0
            val maxLevel = enchantment.maxLevel

            // 核心逻辑重构：由于Minecraft中weight越低越稀有，我们采用 10.0 / weight 来赋予稀有附魔更高价值
            // 基础单项分 = (当前等级 / 最大等级) * 稀有度反转乘数 * 铁砧消耗
            var singleScore = (level.toDouble() / maxLevel.toDouble()) * correction

            // 宝藏与诅咒的额外乘区
            if (enchantment.isTreasures) singleScore *= config.enchantTreasureScore
            if (enchantment.isCurse) singleScore *= config.enchantCurseScore

            // 满级额外奖励
            if (level >= maxLevel) {
                singleScore *= config.maxBonus
            }

            // 确保不低于配置的最低保底分
            singleScore = max(singleScore, config.lowBorder)

            totalEnchantsScore += singleScore
        }

        getServer().sendPlainMessage("""
            totalEnchantsScore:$totalEnchantsScore,
            config.enchantAmplifier:${config.enchantAmplifier}
        """.trimIndent())
        return totalEnchantsScore * config.enchantAmplifier
    }

    /**
     * 计算特殊属性板块分数（稀有度、Lore、锻造、RepairCost）
     */
    private fun calculateSpecialScore(item: ItemStack, config: ItemConfig): Double {
        var baseSpecialScore = 0.0
        val meta = item.itemMeta

        // 1. 稀有度 (1.21.2+ 支持 Rarity 组件)
        val rarity = if (meta.hasRarity()) meta.rarity else ItemRarity.COMMON
        baseSpecialScore += rarity.ordinal * config.baseScore

        // 2. 描述文本 (Lore)
        if (meta.hasLore()) {
            val loreSize = meta.lore()?.size ?: 0
            baseSpecialScore += loreSize * config.baseScore
        }

        // 3. 锻造情况 (Trim)
        if (meta is ArmorMeta && meta.hasTrim()) {
            baseSpecialScore += config.trimScore
        }

        // 4. 铁砧消耗 (RepairCost) - "越低越好" 的本质是"潜力巨大"
        if (meta is Repairable) {
            val currentCost = if (meta.hasRepairCost()) meta.repairCost.toDouble() else 0.0

            baseSpecialScore -= currentCost * config.repairCostScore
        }

        getServer().sendPlainMessage("""
            baseSpecialScore:$baseSpecialScore,
            config.specialAmplifier:${config.specialAmplifier}
        """.trimIndent())
        return baseSpecialScore.coerceAtLeast(0.0) * config.specialAmplifier
    }
}

