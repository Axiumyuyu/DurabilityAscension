package me.axiumyu.durabilityAscension.listener

import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.IS_SMELTERY
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.mm
import me.axiumyu.durabilityAscension.item.ItemFactory.getSmelteryItem
import me.axiumyu.durabilityAscension.item.ItemFactory.isSmelteryItem
import me.axiumyu.durabilityAscension.particle.MagicStarDS
import org.bukkit.block.TileState
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.BlockBreakEvent
import org.bukkit.event.block.BlockPlaceEvent
import org.bukkit.persistence.PersistentDataType

object SmelteryChange : Listener {
    @EventHandler
    fun onPlaceSmeltery(event: BlockPlaceEvent) {
        if (isSmelteryItem(event.itemInHand)) {
            val state = event.blockPlaced.state
            if (state is TileState) {
                state.persistentDataContainer.set(IS_SMELTERY, PersistentDataType.BYTE, 1)
                state.update()
                MagicStarDS.spawnMagicParticle(event.block.location.add(0.5, 0.0, 0.5))
                event.player.sendMessage(mm.deserialize("<green>熔炼池已就绪。请像使用高炉一样使用它。"))
            }
        }
    }

    @EventHandler
    fun onBreakSmeltery(event: BlockBreakEvent) {
        val state = event.block.state
        if (state is TileState && state.persistentDataContainer.has(IS_SMELTERY, PersistentDataType.BYTE)) {
            event.isDropItems = false
            event.block.world.dropItemNaturally(event.block.location, getSmelteryItem())
        }
    }
}