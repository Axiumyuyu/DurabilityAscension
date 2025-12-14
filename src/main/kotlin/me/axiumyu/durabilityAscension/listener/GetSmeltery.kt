package me.axiumyu.durabilityAscension.listener

import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.mm
import me.axiumyu.durabilityAscension.items.ItemFactory.getSmelteryItem
import me.axiumyu.durabilityAscension.items.ItemFactory.isSmelteryItem
import org.bukkit.Material
import org.bukkit.Sound
import org.bukkit.block.Beacon
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.block.Action
import org.bukkit.event.player.PlayerInteractEvent

object GetSmeltery : Listener{

    @EventHandler
    fun onGetSmeltery(event: PlayerInteractEvent) {
        if (!event.player.isSneaking || event.action != Action.RIGHT_CLICK_BLOCK) return
        val block = event.clickedBlock ?: return
        val item = event.item ?: return

        if (block.type == Material.BEACON && item.type == Material.BLAST_FURNACE && !isSmelteryItem(item)) {
            val beacon = block.state as? Beacon ?: return
            if (beacon.tier >= 4 && beacon.primaryEffect != null) {
                event.isCancelled = true
                item.subtract()
                event.player.world.dropItemNaturally(block.location.add(0.5, 1.0, 0.5), getSmelteryItem())
                event.player.sendMessage(mm.deserialize("<green>信标的能量注入了高炉，你获得了装备熔炼池！"))
                event.player.playSound(block.location, Sound.BLOCK_BEACON_POWER_SELECT, 1f, 1.5f)
            }
        }
    }
}