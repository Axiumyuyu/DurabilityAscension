package me.axiumyu.durabilityAscension

import me.axiumyu.durabilityAscension.DurabilityAscension.Companion.plugin
import org.bukkit.command.Command
import org.bukkit.command.CommandExecutor
import org.bukkit.command.CommandSender

object MainCommand : CommandExecutor {
    override fun onCommand(
        sender: CommandSender,
        command: Command,
        label: String,
        args: Array<out String>
    ): Boolean {
        return if (sender.hasPermission("durabilityascension.reload")) {
            sender.sendMessage("Reloading config...")
            plugin.loadConfigValues()
            sender.sendMessage("Config reloaded.")
            true
        } else {
            sender.sendMessage("You do not have permission to use this command.")
            false
        }
    }
}