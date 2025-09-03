package de.ghost.plotsystem.tpa;

import de.ghost.plotsystem.main.Main;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.Bukkit;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class TPACommand implements CommandExecutor {
    private final Main plugin;

    public TPACommand(Main plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (!(sender instanceof Player)) {
            sender.sendMessage(Main.tpa + "Nur Spieler können diesen Befehl nutzen.");
            return true;
        }

        if (args.length != 1) {
            sender.sendMessage(Main.tpa + "Bitte benutze: /tpa <Spieler>");
            return true;
        }

        Player player = (Player) sender;
        Player target = Bukkit.getPlayer(args[0]);

        if (target == null || !target.isOnline()) {
            player.sendMessage(Main.tpa + "Dieser Spieler ist nicht online.");
            return true;
        }

        if (target.equals(player)) {
            player.sendMessage(Main.tpa + "Du kannst dich nicht selbst anfragen.");
            return true;
        }

        // Anfrage speichern
        plugin.getTpaRequestManager().addRequest(player, target);

        // Nachricht an Zielspieler mit anklickbaren Buttons
        TextComponent message = new TextComponent(Main.tpa + "§b" + player.getName() + " §7möchte sich zu dir teleportieren. ");

        TextComponent accept = new TextComponent("[Annehmen]");
        accept.setColor(net.md_5.bungee.api.ChatColor.GREEN);
        accept.setBold(true);
        accept.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tpaccept"));
        accept.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text("Teleportation annehmen")));

        TextComponent deny = new TextComponent("[Ablehnen]");
        deny.setColor(ChatColor.RED);
        deny.setBold(true);
        deny.setClickEvent(new ClickEvent(ClickEvent.Action.RUN_COMMAND, "/tpadeny"));
        deny.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text("Teleportation ablehnen")));

        message.addExtra(accept);
        message.addExtra(" ");
        message.addExtra(deny);

        target.spigot().sendMessage(message);

        player.sendMessage(Main.tpa + "Teleportanfrage an §b" + target.getName() + " §7gesendet.");

        return true;
    }
}