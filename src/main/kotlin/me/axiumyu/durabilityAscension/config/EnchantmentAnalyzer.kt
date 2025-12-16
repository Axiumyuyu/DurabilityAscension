package me.axiumyu.durabilityAscension.config

import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.defaultItemConfig
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.mm
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.plugin
import me.axiumyu.durabilityAscension.Util.isTreasure
import me.axiumyu.durabilityAscension.calc.EnchantScore.calculateSingleEnchantScore
import me.axiumyu.durabilityAscension.calc.EnchantScoreGM.calculateSingleEnchantScoreGM
import me.axiumyu.durabilityAscension.calc.EnchantScoreQWEN.calculateSingleEnchantScoreQWEN
import java.io.File
import java.io.FileWriter
import java.io.PrintWriter

object EnchantmentAnalyzer {

    fun analyzeAndDump() {
        val folder = plugin.dataFolder
        if (!folder.exists()) folder.mkdirs()

        val infoFile = File(folder, "analysis_enchant_info_QWEN.csv")
        val scoresFile = File(folder, "analysis_enchant_scores_QWEN.csv")

        val registry = RegistryAccess.registryAccess().getRegistry(RegistryKey.ENCHANTMENT)

        PrintWriter(FileWriter(infoFile)).use { infoWriter ->
            PrintWriter(FileWriter(scoresFile)).use { scoreWriter ->

                // 写入 CSV 表头
                infoWriter.println("Namespace,Name,MaxLevel,StartLevel,AnvilCost,Weight,IsCurse,IsTreasure")
                scoreWriter.println("Namespace,Name,AnvilCost,Weight,IsCurse,IsTreasure,Level,CalculatedScore")

                // 遍历所有附魔
                for (enchant in registry) {
                    // --- 1. 基础信息记录 ---
                    val ns = enchant.key.toString().split(':')
                    val key = ns[0]
                    val name = ns[1]
                    val maxLevel = enchant.maxLevel
                    val startLevel = enchant.startLevel
                    val anvilCost = enchant.anvilCost
                    val isCurse = enchant.isCursed
                    val isTreasure = isTreasure(enchant)
                    val weight = enchant.weight

                    infoWriter.println("$key,$name,$maxLevel,$startLevel,$anvilCost,$weight,$isCurse,$isTreasure")

                    // --- 2. 等级分数计算 ---
                    for (level in startLevel..maxLevel) {
                        val score = calculateSingleEnchantScoreQWEN(enchant, level, defaultItemConfig)
                        // 保留两位小数
                        scoreWriter.println("$key,$name,$anvilCost,$weight,$isCurse,$isTreasure,$level,${String.format("%.2f", score)}")
                    }
                }
            }
        }

        plugin.server.scheduler.runTask(plugin, Runnable {
            plugin.server.sendMessage(mm.deserialize("<green>分析完成！"))
            plugin.server.sendMessage(mm.deserialize("<gray>文件已保存至: <white>${infoFile.name}</white> 和 <white>${scoresFile.name}"))
        })
    }
}