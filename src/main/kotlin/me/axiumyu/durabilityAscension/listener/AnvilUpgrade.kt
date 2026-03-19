package me.axiumyu.durabilityAscension.listener

import io.papermc.paper.datacomponent.DataComponentTypes
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.ASCENSION_TIME
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.ESSENCE_QUALITY
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.ESSENCE_TYPE
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.defaultItemConfig
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.mm
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.specificConfig
import me.axiumyu.durabilityAscension.Util.finalRate
import me.axiumyu.durabilityAscension.Util.toPlainText
import net.kyori.adventure.text.Component
import org.bukkit.Material
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.PrepareAnvilEvent
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import kotlin.math.roundToInt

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
        val times = first.persistentDataContainer[ASCENSION_TIME, PersistentDataType.BYTE] ?: 0
        val config = specificConfig[first.type] ?: defaultItemConfig
        val boost = ((quality * config.boostRate) * finalRate(times)).roundToInt()
        if (boost <= 0) return
        val newMaxDurability = currentMaxDurability + boost

        val damage = first.getData(DataComponentTypes.DAMAGE) ?: 0
        val originDamageRate = damage / currentMaxDurability.toDouble()
        val newDamage = (originDamageRate * newMaxDurability).roundToInt()


        val resultItem = first.clone()
        resultItem.editPersistentDataContainer {
            it[ASCENSION_TIME, PersistentDataType.BYTE] = (1 + times).toByte()
        }
        resultItem.setData(DataComponentTypes.DAMAGE, newDamage)
        resultItem.setData(DataComponentTypes.MAX_DAMAGE, newMaxDurability)

        updateLore(resultItem, boost)

        event.result = resultItem
        event.view.repairCost =  (boost / 4).coerceAtLeast(1)
    }

    private fun updateLore(resultItem: ItemStack, boost: Int) {
        resultItem.editMeta { meta ->
            val resultLore = meta.lore()?.toMutableList() ?: mutableListOf()
            val reforgeTimes = resultItem.persistentDataContainer[ASCENSION_TIME, PersistentDataType.BYTE] ?: 0

            // 重铸次数Lore修改
            val timeIndex = resultLore.indexOfFirst {
                it.toPlainText().contains("重铸次数: ")
            }
            if (timeIndex != -1){
                resultLore[timeIndex] = mm.deserialize("<!i><red>重铸次数: $reforgeTimes</red>")
            } else {
                resultLore.add(mm.deserialize("<!i><red>重铸次数: $reforgeTimes</red>"))
            }

            val durabilityIndex = resultLore.indexOfFirst {
                it.toPlainText().contains("⚡ 耐久突破: +")
            }

            // 耐久突破Lore修改
            if (durabilityIndex != -1) {
                val boostOrigin = resultLore[durabilityIndex].toPlainText().filter { it.isDigit() }.toInt()
                resultLore[durabilityIndex] =
                    mm.deserialize("<!i><gradient:aqua:yellow>⚡ 耐久突破: +${boost + boostOrigin}</gradient>")
            } else {
                resultLore.add(mm.deserialize("<!i><gradient:gold:yellow>⚡ 耐久突破: +$boost</gradient>"))
            }
            meta.lore(resultLore)
        }
    }
}