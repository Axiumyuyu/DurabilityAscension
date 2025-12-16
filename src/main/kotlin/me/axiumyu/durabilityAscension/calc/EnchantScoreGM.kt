package me.axiumyu.durabilityAscension.calc

import me.axiumyu.durabilityAscension.Util
import me.axiumyu.durabilityAscension.config.ItemConfig
import org.bukkit.enchantments.Enchantment
import kotlin.math.pow

object EnchantScoreGM {
    @JvmStatic
    fun calculateSingleEnchantScoreGM(enchant: Enchantment, level: Int, effectiveConfig: ItemConfig): Double {
        // A. 魔法密度 (Iron Price)
        // 使用 anvilCost 作为核心指标。
        // 一般来说：保护=1, 锋利=1, 经验修补=2/4, 灵魂疾行=4/8, 诅咒=8
        // 消耗越高，代表该魔法在世界法则中越"重"，蕴含能量越高。
        val baseCost = enchant.anvilCost.toDouble()
        // 基础公式：(Cost + 3) * Weight，防止 1 费附魔数值过低
        val densityScore = (baseCost + 3.0) * effectiveConfig.enchantAmplifier

        // B. 等级深度 (Level Power)
        // 魔法强度随等级指数上升
        val maxLevel = enchant.maxLevel
        // 归一化等级 (0.2 ~ 1.0)
        val normalizedLevel = level.toDouble() / maxLevel.toDouble()
        // 应用指数 (例如 1.0^1.3 = 1, 0.5^1.3 ≈ 0.4)
        // 这里我们直接用等级本身做乘数可能更直观，结合归一化：
        // 混合逻辑：保留等级的绝对值影响，同时考虑其在当前法术中的完成度
        val levelFactor = level.toDouble().pow(1.2)

        // C. 来源类型修正 (Source Type)
        var typeMult = 1.0

        // 诅咒：不稳定的高能魔法，价值更高
        if (enchant.isCursed) typeMult *= effectiveConfig.enchantCurseScore

        // 宝藏：稀有来源，价值提升
        if (Util.isTreasure(enchant)) typeMult *= effectiveConfig.enchantTreasureScore

        // D. 完美度奖励 (Perfection Bonus)
        var completenessMult = 1.0
        if (level >= maxLevel) {
            completenessMult = effectiveConfig.maxBonus
        }

        // 最终单项分 = 密度 * 等级因子 * 类型修正 * 完美奖励
        return densityScore * levelFactor * typeMult * completenessMult
    }

    @JvmStatic
    fun calculateEnchantScoreGM(
        enchants: Map<Enchantment, Int>,
        config: ItemConfig
    ): Double {
        var score = 0.0
        enchants.forEach { (enchant, level) ->
            score += calculateSingleEnchantScoreGM(enchant, level, config)
        }
        return score
    }
}