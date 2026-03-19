package me.axiumyu.durabilityAscension

import io.papermc.paper.registry.RegistryAccess.registryAccess
import io.papermc.paper.registry.RegistryKey
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys.TREASURE
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.mm
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.NamespacedKey
import org.bukkit.enchantments.Enchantment
import kotlin.math.floor

object Util {
    @JvmStatic
    fun Component.toPlainText() = PlainTextComponentSerializer.plainText().serialize(this)

    @JvmStatic
    val Enchantment.isTreasures get() = registryAccess().getRegistry(RegistryKey.ENCHANTMENT).getTagValues(TREASURE).contains(this)

    @JvmStatic
    val Enchantment.isCurse get() = registryAccess().getRegistry(RegistryKey.ENCHANTMENT).getTagValues(EnchantmentTagKeys.CURSE).contains(this)

    @JvmStatic
    fun finalRate(oldTime: Byte) = (14.0 / (9.0 + oldTime.toDouble()) - (13.0 / 29.0)).coerceIn(0.0, 1.0)

    @JvmStatic
    fun fullNameSpace(fullName: String): NamespacedKey {
        val split = fullName.split(":").map { it.lowercase() }
        return if (split.size >= 2) {
            NamespacedKey(split[0], split[1])
        } else {
            NamespacedKey.minecraft(split[0])
        }
    }
}