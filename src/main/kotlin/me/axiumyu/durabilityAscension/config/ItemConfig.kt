package me.axiumyu.durabilityAscension.config

data class ItemConfig(
    var enchantBaseScore : Double,
    var enchantTreasureScore : Double,
    var enchantCurseScore : Double,
    var lowBorder : Double,
    var maxBonus : Double,

    var durabilityBaseScore: Double,
    var durabilityPercentScore: Double,
    var maxDurabilityScore : Double,


    var rarityBaseScore : Double,
    var trimScore : Double,

    var boostRate : Double,

    var smeltTime : Int
)
