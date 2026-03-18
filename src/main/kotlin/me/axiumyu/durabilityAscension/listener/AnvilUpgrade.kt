package me.axiumyu.durabilityAscension.listener

import io.papermc.paper.datacomponent.DataComponentTypes
import me.axiumyu.durabilityAscension.DurabilityAscension
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.ESSENCE_QUALITY
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.ESSENCE_TYPE
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.defaultItemConfig
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.mm
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.specificConfig
import me.axiumyu.durabilityAscension.Util.toPlainText
import me.axiumyu.durabilityAscension.config.ItemConfig
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.PrepareAnvilEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.text.isDigit

object AnvilUpgrade : Listener {

    @EventHandler
    fun onAnvilPrepare(event: PrepareAnvilEvent) {
        val inv = event.inventory
        val first = inv.firstItem ?: return
        if (!first.hasData(DataComponentTypes.MAX_DAMAGE) || first.hasData(DataComponentTypes.UNBREAKABLE)) return
        val second = inv.secondItem ?: return

        val meta2 = second.itemMeta ?: return
        val pdc2 = meta2.persistentDataContainer

        val quality = pdc2[ESSENCE_QUALITY, PersistentDataType.DOUBLE] ?: return
        val targetTypeName = pdc2[ESSENCE_TYPE, PersistentDataType.STRING] ?: return
        val targetType = Material.getMaterial(targetTypeName) ?: return

        if (first.type != targetType) return

        val currentMaxDurability = if (first.hasData(DataComponentTypes.MAX_DAMAGE)) {
            first.getData(DataComponentTypes.MAX_DAMAGE)!!
        } else {
            first.type.maxDurability.toInt()
        }

        val config = specificConfig[first.type] ?: defaultItemConfig
        val boost = (quality * config.boostRate).roundToInt()
        val newMaxDurability = currentMaxDurability + boost

        val damage = first.getData(DataComponentTypes.DAMAGE) ?: 0
        val originDamageRate = damage / currentMaxDurability.toDouble()
        val newDamage = (originDamageRate * newMaxDurability).roundToInt()


        val resultItem = first.clone()
        resultItem.setData(DataComponentTypes.DAMAGE, newDamage)
        resultItem.setData(DataComponentTypes.MAX_DAMAGE, newMaxDurability)

        updateLore(resultItem, boost)

        event.result = resultItem
        event.view.repairCost =
            (max(quality, boost.toDouble()) / 10).coerceAtLeast(1.0).toInt() + newMaxDurability / 200 + 3
    }

    private fun updateLore(resultItem: ItemStack, boost: Int) {
        resultItem.editMeta { meta ->
            val resultLore = meta.lore()?.toMutableList() ?: mutableListOf()
            val extraInfoIndex = resultLore.indexOfFirst {
                it.toPlainText().contains("⚡ 耐久突破: +")
            }
            if (extraInfoIndex != -1) {
                val boostOrigin = resultLore[extraInfoIndex].toPlainText().filter { it.isDigit() }.toInt()
                resultLore[extraInfoIndex] =
                    mm.deserialize("<!i><gradient:aqua:yellow>⚡ 耐久突破: +${boost + boostOrigin}</gradient>")
            } else {
                resultLore.add(Component.empty())
                resultLore.add(mm.deserialize("<!i><gradient:gold:yellow>⚡ 耐久突破: +$boost</gradient>"))
            }
            meta.lore(resultLore)
        }
    }
}