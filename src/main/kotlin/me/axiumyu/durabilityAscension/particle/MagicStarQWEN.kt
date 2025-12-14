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

object MagicStarQWEN {
    fun spawnMagicParticle(location: Location) {
        val totalDuration = 80 // 4秒 = 80 ticks (20 ticks/秒)
        val fadeInDuration = 20 // 1秒淡入
        val sustainDuration = 40 // 2秒持续
        val fadeOutDuration = 20 // 1秒淡出

        val circleRadius = 1.5 // 三个方块大小的半径
        val particleCount = 30 // 圆圈上的粒子数量

        object : BukkitRunnable() {
            var tick = 0
            var alpha = 0.0

            override fun run() {
                if (tick >= totalDuration) {
                    // 动画结束，显示烟雾和伤害效果
                    location.world?.spawnParticle(Particle.SMOKE, location, 50, 0.5, 0.5, 0.5, 0.1)
                    location.world?.spawnParticle(Particle.INSTANT_EFFECT, location, 30, 0.3, 0.3, 0.3, 0.1)
                    this.cancel()
                    return
                }

                // 计算当前透明度（淡入淡出效果）
                when {
                    tick < fadeInDuration -> {
                        // 淡入阶段
                        alpha = tick.toDouble() / fadeInDuration
                    }
                    tick < fadeInDuration + sustainDuration -> {
                        // 持续阶段
                        alpha = 1.0
                    }
                    else -> {
                        // 淡出阶段
                        val fadeOutTick = tick - (fadeInDuration + sustainDuration)
                        alpha = 1.0 - (fadeOutTick.toDouble() / fadeOutDuration)
                    }
                }

                // 生成魔法阵圆圈
                for (i in 0 until particleCount) {
                    val angle = 2 * Math.PI * i / particleCount
                    val x = circleRadius * cos(angle)
                    val z = circleRadius * sin(angle)

                    val particleLoc = location.clone().add(x, 0.1, z)

                    // 使用DUST粒子创建红色火焰效果
                    val dustOptions = Particle.DustOptions(Color.fromRGB(255, 60, 0), (alpha * 1.5).toFloat())
                    location.world?.spawnParticle(Particle.DUST, particleLoc, 1, 0.0, 0.0, 0.0, 0.0, dustOptions)

                    // 内圈小火焰
                    if (i % 3 == 0) {
                        val innerRadius = circleRadius * 0.7
                        val innerX = innerRadius * cos(angle + Math.PI / 4)
                        val innerZ = innerRadius * sin(angle + Math.PI / 4)
                        val innerLoc = location.clone().add(innerX, 0.2, innerZ)
                        location.world?.spawnParticle(Particle.FLAME, innerLoc, 0, 0.0, 0.0, 0.0, 0.0)
                    }
                }

                // 中心火焰效果
                val centerIntensity = (sin(tick / 5.0) + 1) / 2 * alpha
                location.world?.spawnParticle(Particle.FLAME, location.clone().add(0.0, 0.3, 0.0), 3,
                    0.2 * centerIntensity, 0.1 * centerIntensity, 0.2 * centerIntensity, 0.01)

                tick++
            }
        }.runTaskTimer(plugin, 0, 1) // 每tick运行一次
    }
}