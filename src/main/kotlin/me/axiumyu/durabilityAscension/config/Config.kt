package me.axiumyu.durabilityAscension.config

data class Config(
    var enchantBaseScore : Double,
    var enchantTreasureScore : Double,
    var enchantCurseScore : Double,
    var durabilityPercentScore: Double,
    var maxDurabilityScore : Double,
    var rarityScore : Double,
    var lowBorder : Double,

    var boostRate : Double,

    var smeltTime : Int
)
