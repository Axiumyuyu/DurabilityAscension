package me.axiumyu.durabilityAscension.particle

import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.plugin
import org.bukkit.Location
import org.bukkit.Particle
import org.bukkit.Sound
import org.bukkit.Color
import org.bukkit.Particle.DustOptions
import org.bukkit.scheduler.BukkitRunnable
import kotlin.math.cos
import kotlin.math.sin

object MagicStarDS {
    fun spawnMagicParticle(location: Location) {
        val world = location.world ?: return

        // 创建魔法阵动画的协程任务
        object : BukkitRunnable() {
            private var tick = 0
            private val totalDuration = 80 // 4秒 = 80 tick (20 tick/秒)
            private val fadeInDuration = 20 // 1秒淡入
            private val fadeOutStart = 60 // 3秒后开始淡出

            override fun run() {
                if (tick > totalDuration) {
                    // 动画结束，播放爆炸效果
                    playExplosionEffect(location)
                    this.cancel()
                    return
                }

                // 计算当前透明度 (0-1)
                val alpha = when {
                    tick < fadeInDuration -> tick.toFloat() / fadeInDuration.toFloat() // 淡入
                    tick < fadeOutStart -> 1.0f // 持续
                    else -> 1.0f - ((tick - fadeOutStart).toFloat() / (totalDuration - fadeOutStart).toFloat()) // 淡出
                }

                // 魔法阵半径（3个方块）
                val radius = 3.0

                // 绘制魔法阵圆环
                drawMagicCircle(location, radius, alpha)

                // 绘制内部符文
                drawInnerRunes(location, radius * 0.7, alpha)

                // 绘制旋转的火焰粒子
                drawRotatingFlames(location, radius, tick, alpha)

                // 每5tick播放一次魔法音效
                if (tick % 5 == 0) {
                    world.playSound(location, Sound.BLOCK_ENCHANTMENT_TABLE_USE, 0.3f * alpha, 0.8f + tick * 0.01f)
                }

                tick++
            }
        }.runTaskTimer(plugin, 0L, 1L) // 每tick执行一次
    }

    private fun drawMagicCircle(center: Location, radius: Double, alpha: Float) {
        val world = center.world ?: return

        // 绘制外圈魔法阵（火焰效果）
        val points = 60 // 圆环的精细度
        for (i in 0 until points) {
            val angle = 2 * Math.PI * i / points
            val x = center.x + radius * cos(angle)
            val z = center.z + radius * sin(angle)
            val y = center.y + 0.1 // 稍微高于地面

            // 使用火焰粒子
            world.spawnParticle(
                Particle.FLAME,
                x, y, z,
                1, // 数量
                0.0, 0.0, 0.0, // 偏移
                0.0, // 速度
                null,
                true
            )

            // 添加橙色粒子效果
            if (i % 3 == 0) {
                val dustOptions = DustOptions(Color.fromRGB(255, 140, 0), 0.8f * alpha) // 橙色
                world.spawnParticle(
                    Particle.DUST,
                    x, y + 0.1, z,
                    0, // 数量
                    0.0, 0.0, 0.0, // 偏移
                    0.0, // 速度
                    dustOptions,
                    true
                )
            }
        }

        // 绘制内圈（魔法能量）
        val innerRadius = radius * 0.5
        for (i in 0 until points / 2) {
            val angle = 2 * Math.PI * i / (points / 2)
            val x = center.x + innerRadius * cos(angle)
            val z = center.z + innerRadius * sin(angle)

            // 使用末影粒子效果
            world.spawnParticle(
                Particle.REVERSE_PORTAL,
                x, center.y + 0.15, z,
                1,
                0.05, 0.05, 0.05,
                0.01
            )
        }
    }

    private fun drawInnerRunes(center: Location, radius: Double, alpha: Float) {
        val world = center.world ?: return

        // 绘制符文图案（六芒星）
        val runes = 6
        for (i in 0 until runes) {
            val angle = 2 * Math.PI * i / runes
            val angle2 = 2 * Math.PI * (i + 3) / runes // 交错角度形成六芒星

            val x1 = center.x + radius * cos(angle)
            val z1 = center.z + radius * sin(angle)
            val x2 = center.x + radius * cos(angle2)
            val z2 = center.z + radius * sin(angle2)

            // 在符文之间绘制连线
            val steps = 15
            for (j in 0..steps) {
                val progress = j.toDouble() / steps
                val x = x1 + (x2 - x1) * progress
                val z = z1 + (z2 - z1) * progress
                val y = center.y + 0.2 + sin(progress * Math.PI) * 0.3

                // 使用灵魂火粒子
                world.spawnParticle(
                    Particle.SOUL_FIRE_FLAME,
                    x, y, z,
                    1,
                    0.02, 0.02, 0.02,
                    0.0
                )

                // 添加闪烁效果
                if (j % 3 == 0) {
                    world.spawnParticle(
                        Particle.FIREWORK,
                        x, y + 0.05, z,
                        1,
                        0.01, 0.01, 0.01,
                        0.02
                    )
                }
            }
        }
    }

    private fun drawRotatingFlames(center: Location, radius: Double, tick: Int, alpha: Float) {
        val world = center.world ?: return

        // 创建旋转的火焰粒子
        val rotationSpeed = 0.3
        val rotationAngle = tick * rotationSpeed

        // 三个旋转的火焰点
        for (i in 0 until 3) {
            val angle = rotationAngle + 2 * Math.PI * i / 3
            val flameRadius = radius * 0.8

            val x = center.x + flameRadius * cos(angle)
            val z = center.z + flameRadius * sin(angle)
            val y = center.y + 0.1 + sin(tick * 0.2 + i) * 0.2 // 上下浮动

            // 主火焰粒子
            world.spawnParticle(
                Particle.LAVA,
                x, y, z,
                3,
                0.1, 0.1, 0.1,
                0.0
            )

            // 火焰尾迹
            for (j in 0 until 3) {
                val trailAngle = angle - j * 0.3
                val trailRadius = flameRadius * (1.0 - j * 0.05)
                val trailX = center.x + trailRadius * cos(trailAngle)
                val trailZ = center.z + trailRadius * sin(trailAngle)
                val trailY = center.y + 0.05 + sin((tick - j) * 0.2 + i) * 0.15

                world.spawnParticle(
                    Particle.FLAME,
                    trailX, trailY, trailZ,
                    1,
                    0.02, 0.02, 0.02,
                    0.0
                )
            }
        }
    }

    private fun playExplosionEffect(center: Location) {
        val world = center.world ?: return

        // 播放爆炸音效
        world.playSound(center, Sound.ENTITY_DRAGON_FIREBALL_EXPLODE, 0.8f, 1.0f)
        world.playSound(center, Sound.BLOCK_FIRE_EXTINGUISH, 1.0f, 0.7f)

        // 产生大量烟雾
        world.spawnParticle(
            Particle.CAMPFIRE_COSY_SMOKE,
            center.x, center.y + 1.0, center.z,
            50,
            0.5, 0.5, 0.5,
            0.1
        )

        world.spawnParticle(
            Particle.LARGE_SMOKE,
            center.x, center.y + 1.5, center.z,
            30,
            0.7, 0.7, 0.7,
            0.05
        )

        // 瞬间伤害药水的粒子效果（紫色）
        val damageColor = DustOptions(Color.fromRGB(100, 0, 200), 1.5f) // 紫色

        // 圆形爆炸效果
        for (i in 0..360 step 15) {
            val angle = Math.toRadians(i.toDouble())
            val distance = 2.0

            val x = center.x + distance * cos(angle)
            val z = center.z + distance * sin(angle)

            // 伤害药水粒子
            world.spawnParticle(
                Particle.DUST,
                x, center.y + 0.5, z,
                3,
                0.0, 0.0, 0.0,
                0.0,
                damageColor,
                true
            )

            // 爆炸火焰
            world.spawnParticle(
                Particle.FLASH,
                x, center.y + 0.8, z,
                1,
                0.0, 0.0, 0.0,
                0.0,
                null,
                true
            )
        }

        // 中心点的强光效果
        for (i in 0..10) {
            world.spawnParticle(
                Particle.FIREWORK,
                center.x, center.y + 1.0, center.z,
                20,
                0.3, 0.5, 0.3,
                0.5
            )
        }

        // 垂直上升的烟雾柱
        object : BukkitRunnable() {
            private var smokeTick = 0

            override fun run() {
                if (smokeTick >= 40) { // 持续2秒
                    this.cancel()
                    return
                }

                val height = 2.0 + smokeTick * 0.1
                world.spawnParticle(
                    Particle.CLOUD,
                    center.x, center.y, center.z,
                    5,
                    0.3, 0.0, 0.3,
                    0.02
                )

                smokeTick++
            }
        }.runTaskTimer(plugin, 0L, 1L)
    }
}