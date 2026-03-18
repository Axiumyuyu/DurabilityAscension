package me.axiumyu.durabilityAscension.config

data class ItemConfig(
    // 附魔板块的权重(默认1.0)
    val enchantAmplifier : Double,
    // 如果是宝藏型附魔,则额外乘以以下的权重
    val enchantTreasureScore : Double,
    // 如果是诅咒型附魔,则额外乘以以下的权重
    val enchantCurseScore : Double,
    // 无论如何单项附魔的最低分数
    val lowBorder : Double,
    // 满级奖励,当某项附魔达到最大等级后额外的奖励分数
    val maxBonus : Double,

    // 耐久板块权重
    val durabilityAmplifier: Double,
    // 耐久板块基础分数
    val durabilityBaseScore : Double,
    // 剩余耐久百分比权重
    val durabilityPercentScore: Double,
    // 最大耐久分数(用于那些最大耐久和默认最大耐久不一致的物品,因为物品最大耐久可能被其他插件增加或减少)
    val maxDurabilityScore : Double,

    // 特殊属性板块权重
    val specialAmplifier : Double,
    // 每增加一个特殊属性/每上升一个稀有度增加的分数
    val baseScore : Double,
    // 如果物品拥有锻造增加的分数
    val trimScore: Double,
    // 最终物品分数转换为最大耐久的比例
    val boostRate : Double,
    // 熔炼时间(tick)
    val smeltTime : Int,
    // 越低则得分越高
    val repairCostScore: Double
)