package me.axiumyu.durabilityAscension.config

data class ItemConfig(
    val enchantAmplifier : Double,
    val enchantTreasureScore : Double,
    val enchantCurseScore : Double,
    val lowBorder : Double,
    val maxBonus : Double,

    val durabilityAmplifier: Double,
    val durabilityBaseScore : Double,
    val durabilityPercentScore: Double,
    val maxDurabilityScore : Double,

    val rarityAmplifier : Double,
    val trimScore : Double,

    val boostRate : Double,

    val smeltTime : Int
)