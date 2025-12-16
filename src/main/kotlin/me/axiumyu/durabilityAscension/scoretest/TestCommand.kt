package me.axiumyu.durabilityAscension.scoretest

import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.defaultItemConfig
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.mm
import me.axiumyu.durabilityAscension.calc.EnchantScore.calculateEnchantScore
import me.axiumyu.durabilityAscension.calc.EnchantScoreGM.calculateEnchantScoreGM
import me.axiumyu.durabilityAscension.calc.EnchantScoreQWEN.calculateEnchantScoreQWEN
import me.axiumyu.durabilityAscension.calc.TotalQualityScore
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.block.Container
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender
import org.bukkit.entity.Player

object TestCommand : CommandExecutor {
    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>
    ): Boolean {
        if (command.label != "test") return false
        val pl = sender as? Player ?: return true
        val block = pl.location.block
        val type = block.type
        if (type == Material.CHEST || type == Material.BARREL) {
            val chest = block.state as? Container ?: return true
            chest.inventory.forEach { itemStack ->
                itemStack ?: return@forEach
                itemStack.editMeta {
                    it ?: return@editMeta
                    var lore = it.lore()
                    if (lore.isNullOrEmpty()) {
                        lore = mutableListOf()
                    }
                    lore.add(Component.empty())
                    lore.add(mm.deserialize("<!i><white>score(All): ${"%.2f".format(TotalQualityScore.calculateQuality(itemStack))}"))
                    lore.add(mm.deserialize("<!i><white> --------------- "))
                    lore.add(mm.deserialize("<!i><white>enchant score(My): ${"%.2f".format(calculateEnchantScore(it.enchants,defaultItemConfig))}"))
                    lore.add(mm.deserialize("<!i><white>enchant score(QWEN): ${"%.2f".format(calculateEnchantScoreQWEN(it.enchants,defaultItemConfig))}"))
                    lore.add(mm.deserialize("<!i><white>enchant score(GM): ${"%.2f".format(calculateEnchantScoreGM(it.enchants, defaultItemConfig))}"))
                    it.lore(lore)
                }
            }
        }
        return true
    }
}