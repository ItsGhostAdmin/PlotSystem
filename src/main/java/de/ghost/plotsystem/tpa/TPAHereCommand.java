package de.ghost.plotsystem.tpa;

import de.ghost.plotsystem.main.Main;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TPAHereCommand implements CommandExecutor {
    private final Main plugin;

    public TPAHereCommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Main.tpa + "Nur Spieler können diesen Befehl nutzen.");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(Main.tpa + "Bitte benutze: /tpahere <Spieler>");
            return true;
        }

        Player receiver = (Player) sender;
        Player target = Bukkit.getPlayer(args[0]);

        if (target == null || !target.isOnline()) {
            receiver.sendMessage(Main.tpa + "Dieser Spieler ist nicht online.");
            return true;
        }

        if (target.equals(receiver)) {
            receiver.sendMessage(Main.tpa + "Du kannst dich nicht selbst anfragen.");
            return true;
        }

        // Anfrage speichern (Sender = receiver, Empfänger = target)
        plugin.getTpaRequestManager().addRequest(receiver, target);

        // Nachricht an Zielspieler mit anklickbaren Buttons
        net.md_5.bungee.api.chat.TextComponent message = new net.md_5.bungee.api.chat.TextComponent(Main.tpa +  "§b" + receiver.getName() + " §7möchte, dass du dich zu ihm teleportierst. ");

        net.md_5.bungee.api.chat.TextComponent accept = new net.md_5.bungee.api.chat.TextComponent("[Annehmen]");
        accept.setColor(net.md_5.bungee.api.ChatColor.GREEN);
        accept.setBold(true);
        accept.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/tpaccept"));
        accept.setHoverEvent(new net.md_5.bungee.api.chat.HoverEvent(net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT, new net.md_5.bungee.api.chat.hover.content.Text("Teleportation annehmen")));

        net.md_5.bungee.api.chat.TextComponent deny = new net.md_5.bungee.api.chat.TextComponent("[Ablehnen]");
        deny.setColor(net.md_5.bungee.api.ChatColor.RED);
        deny.setBold(true);
        deny.setClickEvent(new net.md_5.bungee.api.chat.ClickEvent(net.md_5.bungee.api.chat.ClickEvent.Action.RUN_COMMAND, "/tpadeny"));
        deny.setHoverEvent(new net.md_5.bungee.api.chat.HoverEvent(net.md_5.bungee.api.chat.HoverEvent.Action.SHOW_TEXT, new net.md_5.bungee.api.chat.hover.content.Text("Teleportation ablehnen")));

        message.addExtra(accept);
        message.addExtra(" ");
        message.addExtra(deny);

        target.spigot().sendMessage(message);

        receiver.sendMessage(Main.tpa + "Teleportanfrage an §b" + target.getName() + " §7gesendet.");

        return true;
    }
}