package me.axiumyu.durabilityAscension.listener

import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.ASCENSION_TIME
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.IS_SMELTERY
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.mm
import me.axiumyu.durabilityAscension.Util.finalRate
import me.axiumyu.durabilityAscension.calc.TotalScore
import me.axiumyu.durabilityAscension.calc.TotalScore.calculateQuality
import me.axiumyu.durabilityAscension.item.ItemFactory.getEssenceItem
import org.bukkit.Sound
import org.bukkit.block.TileState
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.FurnaceSmeltEvent
import org.bukkit.persistence.PersistentDataType

object OnSmelt : Listener {
    @EventHandler
    fun onFurnaceSmelt(event: FurnaceSmeltEvent) {
        val block = event.block
        val source = event.source

        // 检查是否是我们的目标物品（有耐久度）
        if (source.type.maxDurability <= 0) return

        val state = block.state as? TileState ?: return
        val isSmeltery = state.persistentDataContainer.has(IS_SMELTERY, PersistentDataType.BYTE)

        if (isSmeltery) {
            // 是特殊高炉：计算品质并生成精髓
            var quality = calculateQuality(source)

            // 如果是已经由精髓强化过的物品,则需要乘以相应的倍率,使其变得非常不划算
            if (source.persistentDataContainer.has(ASCENSION_TIME)) {
                quality *= finalRate(source.persistentDataContainer[ASCENSION_TIME, PersistentDataType.BYTE]!!)
                    .coerceIn(0.1, 1.0)
            }

            val essence = getEssenceItem(source.type, quality)
            event.result = essence

            // 播放音效提示
            if (block.world.getNearbyPlayers(block.location, 5.0).isNotEmpty()) {
                block.world.playSound(block.location, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.5f, 1.5f)
            }
        }
    }
}
