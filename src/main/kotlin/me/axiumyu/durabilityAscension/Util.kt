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
    fun formatWithGradient(input: String): Component {
        // 1. 从字符串末尾提取数字
        val matchResult = input.filter { it.isDigit() }.toDouble()

        // 2. 计算周期内的值 (每500重置)
        val cycleValue = matchResult % 500.0

        // 3. 计算起始角度和跨度
        //   - cycleValue=0: 起始角度180°(青色), 跨度30°
        //   - cycleValue=499: 起始角度0°(红色), 跨度180°
        val startAngle = 180 - (cycleValue / 499) * 180
        val span = 30 + (cycleValue / 499) * 150

        // 4. 计算渐变的两个端点颜色
        val startColor = hsvToRgb(startAngle % 360, 1.0, 1.0)
        val endAngle = (startAngle - span) % 360
        val endColor = hsvToRgb(endAngle, 1.0, 1.0)

        // 5. 计算phase参数 (0-1之间，控制渐变起始位置)
        val phase = (cycleValue / 499).coerceIn(0.0, 1.0)

        // 6. 构建MiniMessage格式字符串
        val gradientTag = "<gradient:#${startColor}:#${endColor}:${"%.2f".format(phase)}>"
        val formattedString = "$gradientTag$input<reset>"

        // 7. 使用MiniMessage解析返回Component
        return mm.deserialize(formattedString)
    }

    /**
     * HSV转RGB (H:0-360, S:0-1, V:0-1)
     * @return RGB16进制字符串 (RRGGBB格式)
     */
    @JvmStatic
    fun hsvToRgb(h: Double, s: Double, v: Double): String {
        var hh = h
        if (hh >= 360) hh -= 360
        if (hh < 0) hh += 360

        val i = floor(hh / 60).toInt()
        val ff = hh / 60 - i
        val p = v * (1 - s)
        val q = v * (1 - s * ff)
        val t = v * (1 - s * (1 - ff))

        val (r, g, b) = when (i % 6) {
            0 -> Triple(v, t, p)
            1 -> Triple(q, v, p)
            2 -> Triple(p, v, t)
            3 -> Triple(p, q, v)
            4 -> Triple(t, p, v)
            else -> Triple(v, p, q)
        }

        val red = (r * 255).toInt().coerceIn(0, 255)
        val green = (g * 255).toInt().coerceIn(0, 255)
        val blue = (b * 255).toInt().coerceIn(0, 255)

        return "%02x%02x%02x".format(red, green, blue)
    }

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