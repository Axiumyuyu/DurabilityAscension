package me.axiumyu.durabilityAscension.items

import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.ESSENCE_QUALITY
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.ESSENCE_TYPE
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.IS_RESIDUE
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.IS_SMELTERY
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.mm
import org.bukkit.Material
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType

object ItemFactory {

    @JvmStatic
    fun getSmelteryItem(): ItemStack {
        val item = ItemStack(Material.BLAST_FURNACE)
        item.editMeta {
            it.displayName(mm.deserialize("<!i><gradient:#FF5555:#FFAA00>装备熔炼池</gradient>"))
            it.lore(
                listOf(
                    mm.deserialize("<gray>放置后可熔炼装备提取精髓"),
                    mm.deserialize("<dark_gray>需要燃料驱动"),
                    mm.deserialize("<dark_gray>来自远古科技的馈赠")
                )
            )
            it.persistentDataContainer[IS_SMELTERY, PersistentDataType.BYTE] = 1
        }
        return item
    }

    @JvmStatic
    fun isSmelteryItem(item: ItemStack?): Boolean {
        if (item == null || item.type != Material.BLAST_FURNACE) return false
        return item.itemMeta.persistentDataContainer.has(IS_SMELTERY, PersistentDataType.BYTE)
    }

    // 熔炼失败/普通高炉产物
    @JvmStatic
    fun getResidueItem(): ItemStack {
        val item = ItemStack(Material.GRAY_DYE)
        item.editMeta {
            it.displayName(mm.deserialize("<!i><gray>无效的灰烬"))
            it.lore(listOf(mm.deserialize("<red>需要在特殊的装备熔炼池中熔炼")))
            it.persistentDataContainer[IS_RESIDUE, PersistentDataType.BYTE] = 1
        }
        return item
    }

    @JvmStatic
    fun getEssenceItem(targetType: Material, quality: Double): ItemStack {
        val item = ItemStack(Material.ECHO_SHARD)
        item.editMeta { meta ->
            val qualityStr = String.format("%.1f", quality)
            val typeName = ItemStack(targetType).translationKey()

            meta.displayName(mm.deserialize("<!i><gradient:#55FFFF:#5555FF>装备精髓</gradient>"))
            val lore = mutableListOf(
                mm.deserialize("<gray>适用部位: <white><lang:$typeName>"),
                mm.deserialize("<gray>精髓品质: <gold>$qualityStr"),
                mm.deserialize("<dark_gray>在铁砧中与对应装备合并以提升耐久")
            )
            meta.lore(lore)

            meta.persistentDataContainer[ESSENCE_TYPE, PersistentDataType.STRING] = targetType.name
            meta.persistentDataContainer[ESSENCE_QUALITY, PersistentDataType.DOUBLE] = quality

            meta.setEnchantmentGlintOverride(true)
        }
        return item
    }
}