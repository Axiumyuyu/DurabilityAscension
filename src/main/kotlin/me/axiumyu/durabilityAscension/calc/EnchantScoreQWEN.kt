package me.axiumyu.durabilityAscension.calc

import me.axiumyu.durabilityAscension.Util.isTreasure
import me.axiumyu.durabilityAscension.config.ItemConfig
import org.bukkit.enchantments.Enchantment
import kotlin.math.min
import kotlin.math.pow

object EnchantScoreQWEN {
    @JvmStatic
    fun calculateSingleEnchantScoreQWEN(enchant: Enchantment, level: Int, config : ItemConfig): Double {
        val anvilCost = enchant.anvilCost
        val weight = enchant.weight
        val maxLevel = enchant.maxLevel
        val baseValue: Double = (anvilCost + 1.0).pow(1.5) * (11.0 / (weight + 1))
        val levelCoefficient = if (level >= maxLevel) 1.2 * level / maxLevel.toDouble() else level / maxLevel.toDouble()
        val rarityCoefficient = if (enchant.isCursed && isTreasure(enchant)) {
            config.enchantCurseScore * config.enchantTreasureScore * 1.1
        } else if (enchant.isCursed) {
            config.enchantCurseScore
        } else if (isTreasure(enchant)) {
            config.enchantTreasureScore
        } else{
            1.0
        }
        return baseValue * levelCoefficient * rarityCoefficient
    }

    @JvmStatic
    fun calculateEnchantScoreQWEN(enchants : Map<Enchantment, Int>, config: ItemConfig): Double {
        var score = 0.0
        enchants.forEach { (enchant, level) ->
            score += calculateSingleEnchantScoreQWEN(enchant, level, config)
        }
        val enchantCountBonus = 1.0 + min(0.5, 0.1 * (enchants.size - 1))
        return score * enchantCountBonus
    }
}