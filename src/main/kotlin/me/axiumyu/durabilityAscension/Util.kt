package me.axiumyu.durabilityAscension

import io.papermc.paper.datacomponent.DataComponentTypes
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import io.papermc.paper.registry.keys.tags.EnchantmentTagKeys.TREASURE
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.defaultConfig
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.mm
import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.specificConfig
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.enchantments.Enchantment
import org.bukkit.inventory.ItemStack
import kotlin.math.floor
import kotlin.math.max

object Util {
    @JvmStatic
    fun Component.toPlainText() : String{
        return PlainTextComponentSerializer.plainText().serialize(this)
    }

    @JvmStatic
    fun calculateQuality(item: ItemStack): Double {
        var finalScore = 0.0
        val meta = item.itemMeta ?: return 0.0
        val thisConfig = specificConfig[item.type] ?: defaultConfig

        // 1. 附魔计算
        var enchantScore = 0.0
        meta.enchants.forEach { (enchant, level) ->
            val anvilCost = enchant.anvilCost
            val weight = enchant.weight
            val curseScore = if (enchant.isCursed) thisConfig.enchantCurseScore else 1.0
            val treasureScore = if (isTreasure(enchant)) thisConfig.enchantTreasureScore else 1.0
            val levelScore = level / enchant.maxLevel.toDouble()

            // 单级附魔分数
            enchantScore += max(thisConfig.lowBorder, levelScore * (anvilCost + 3) * 3 - weight)

            // 如果是诅咒/宝藏附魔，则附魔分数乘以诅咒/宝藏系数,最后乘以附魔等级（前面的都是百分比计算）
            enchantScore *= curseScore * treasureScore * level
        }
        finalScore += enchantScore * thisConfig.enchantBaseScore

        // 2. 耐久度计算
        val (durabilityRate, maxDur) = if (item.hasData(DataComponentTypes.DAMAGE)) {
            item.getData(DataComponentTypes.DAMAGE)!! / item.getData(DataComponentTypes.MAX_DAMAGE)!! to
                    item.getData(DataComponentTypes.MAX_DAMAGE)!!
        } else {
            (0 to 0)
        }

        val defaultMaxDur = item.type.maxDurability.toDouble()

        finalScore += maxDur / defaultMaxDur * thisConfig.maxDurabilityScore

        finalScore += durabilityRate * thisConfig.durabilityPercentScore

        // 3. 其他属性计算
        val loreCount = meta.lore()?.size ?: 0
        val attrCount = meta.attributeModifiers?.size() ?: 0
        val flagCount = meta.itemFlags.size

        finalScore += (loreCount + attrCount + flagCount) * thisConfig.rarityScore

        return finalScore.coerceAtLeast(1.0)
    }

    @JvmStatic
    fun isTreasure(enchant: Enchantment) : Boolean {
        val registry = RegistryAccess.registryAccess()
        val treasures = registry.getRegistry(RegistryKey.ENCHANTMENT).getTagValues(TREASURE)
        return treasures.contains(enchant)
    }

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
     * 返回RGB16进制字符串 (RRGGBB格式)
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
}