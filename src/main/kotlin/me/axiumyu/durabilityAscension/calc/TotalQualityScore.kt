package me.axiumyu.durabilityAscension.calc

import io.papermc.paper.datacomponent.DataComponentTypes
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.defaultItemConfig
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.specificConfig
import me.axiumyu.durabilityAscension.calc.EnchantScore.calculateEnchantScore
import me.axiumyu.durabilityAscension.config.ItemConfig
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.Damageable

object TotalQualityScore {


    @JvmStatic
    fun calculateQuality(item: ItemStack): Double {
        val meta = item.itemMeta ?: return 0.0
        var finalScore = 0.0
        val thisConfig = specificConfig[item.type] ?: defaultItemConfig

        // 1. 附魔计算
        finalScore += calculateEnchantScore(meta.enchants, thisConfig) * thisConfig.enchantAmplifier

        // 2. 耐久度计算
        finalScore += calculateDurabilityScore(item, thisConfig) * thisConfig.durabilityAmplifier

        // 3. 其他属性计算
        finalScore += calculateRarityScore(item, thisConfig) * thisConfig.rarityAmplifier

        return finalScore.coerceAtLeast(10.0)
    }

    private fun calculateRarityScore(
        item: ItemStack,
        thisConfig: ItemConfig
    ): Double {
        var score = 0.0
        val meta = item.itemMeta
        val loreCount = meta.lore()?.size ?: 0
        val attrCount = meta.attributeModifiers?.size() ?: 0
        val flagCount = meta.itemFlags.size
        val trim = if (item.hasData(DataComponentTypes.TRIM)) {
            thisConfig.trimScore
        } else {
            0.0
        }

        score += loreCount + attrCount + flagCount + trim
        return score
    }

    private fun calculateDurabilityScore(
        item: ItemStack,
        thisConfig: ItemConfig
    ): Double {
        var score = 0.0
        val meta = item.itemMeta as? Damageable ?: return score
        if (!meta.hasMaxDamage()) return score

        val maxDur = meta.maxDamage
        val durabilityRate = (maxDur - meta.damage) / maxDur.toDouble()
        val defaultMaxDur = item.type.maxDurability.toDouble()

        score += maxDur / defaultMaxDur * thisConfig.maxDurabilityScore
        score += durabilityRate * thisConfig.durabilityPercentScore
        return score + thisConfig.durabilityBaseScore
    }


}