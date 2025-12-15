package me.axiumyu.durabilityAscension.calc

import me.axiumyu.durabilityAscension.Util
import me.axiumyu.durabilityAscension.config.ItemConfig
import org.bukkit.enchantments.Enchantment
import kotlin.math.max
import kotlin.math.pow

object EnchantScore {

    @JvmStatic
    fun calculateEnchantScore(
        enchants: Map<Enchantment, Int>,
        config: ItemConfig
    ): Double {
        var score = 0.0
        enchants.forEach { (enchant, level) ->
            score += calculateSingleEnchantScore(enchant, level, config)
        }
        return score
    }

    @JvmStatic
    fun calculateSingleEnchantScore(
        enchant: Enchantment,
        level: Int,
        thisConfig: ItemConfig
    ): Double {
        var score = 0.0
        val anvilCost = enchant.anvilCost
        val weight = enchant.weight
        val curseScore = if (enchant.isCursed) thisConfig.enchantCurseScore else 1.0
        val treasureScore = if (Util.isTreasure(enchant)) thisConfig.enchantTreasureScore else 1.0
        val levelScore = level / enchant.maxLevel.toDouble()
        val maxBonus =  if (level >= enchant.maxLevel) thisConfig.maxBonus else 1.0

        // 单级附魔分数
        score += max(thisConfig.lowBorder, levelScore * (anvilCost + 3) * 3 - weight)

        // 如果是诅咒/宝藏附魔，则附魔分数乘以诅咒/宝藏系数,最后乘以附魔等级（前面的都是百分比计算）
        score *= curseScore * treasureScore * level.toDouble().pow(1.2) * maxBonus
        return score
    }
}