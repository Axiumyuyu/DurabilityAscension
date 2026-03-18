package me.axiumyu.durabilityAscension.listener

import me.axiumyu.durabilityAscension.calc.calculateQuality
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.IS_SMELTERY
import me.axiumyu.durabilityAscension.calc.TotalScore.calculateQuality
import me.axiumyu.durabilityAscension.item.ItemFactory.getEssenceItem
import org.bukkit.Sound
import org.bukkit.block.TileState
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.inventory.FurnaceSmeltEvent
import org.bukkit.persistence.PersistentDataType

object OnSmelt : Listener{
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
            val quality = calculateQuality(source)
            val essence = getEssenceItem(source.type, quality)
            event.result = essence

            // 播放音效提示
            if (block.world.getNearbyPlayers(block.location, 5.0).isNotEmpty()) {
                block.world.playSound(block.location, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.5f, 1.5f)
            }
        }
//         else {
//            // 是普通高炉，但烧了装备
//            // 检查结果是否是我们的“废渣”（通过配方生成的）
//            // 如果是，说明玩家试图用普通高炉烧装备，保持废渣状态或者变成空气
//            val result = event.result
//            if (result != null && result.type == Material.GRAY_DYE &&
//                result.itemMeta?.persistentDataContainer?.has(IS_RESIDUE, PersistentDataType.BYTE) == true
//            ) {
//                // 这是一个由我们插件配方触发的普通高炉熔炼
//                // 维持原状(废渣)，或者在这里可以把 result 改成 AIR 来让物品消失且不给东西
//            }
//        }
    }


}