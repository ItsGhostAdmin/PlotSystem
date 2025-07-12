package de.ghost.plotsystem.chestshop;

import de.ghost.plotsystem.economy.EconomyManager;
import de.ghost.plotsystem.main.Main;
import io.papermc.paper.event.player.AsyncChatCommandDecorateEvent;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.Chest;
import org.bukkit.block.Sign;
import org.bukkit.entity.BreezeWindCharge;
import org.bukkit.entity.Item;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.block.SignChangeEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.util.ChatPaginator;

import java.util.HashMap;
import java.util.UUID;

public class ShopListener implements Listener {

    private final EconomyManager economyManager;
    private final ChestShopManager shopManager;

    public ShopListener(EconomyManager economyManager, ChestShopManager shopManager) {
        this.economyManager = economyManager;
        this.shopManager = shopManager;
    }

    @EventHandler
    public void onSignLeftCick(PlayerInteractEvent e) {
        if (e.getItem() == null || e.getItem().getType() != Material.REDSTONE) return;
        if (e.getAction() != Action.LEFT_CLICK_BLOCK) return;
        if (!(e.getClickedBlock().getState() instanceof Sign sign)) return;

        if (isValidSign(sign)) {
            shopManager.setPendingLink(e.getPlayer().getUniqueId(), e.getClickedBlock());
            e.getPlayer().sendMessage(Main.prefix + "Jetzt auf die Kiste klicken, um den Shop zu erstellen!");
        }

    }

    @EventHandler
    public void onChestClick(PlayerInteractEvent e) {
        if (e.getAction() != Action.LEFT_CLICK_BLOCK) return;
        if (!shopManager.hasPendingLink(e.getPlayer().getUniqueId())) return;
        if (!(e.getClickedBlock().getState() instanceof Chest)) return;

        UUID playerUUID = e.getPlayer().getUniqueId();
        Block signBlock = shopManager.getPendingSign(playerUUID); // Erst das Schild holen

        shopManager.completeLink(playerUUID, e.getClickedBlock()); // Danach verknüpfen

        // Farben setzen
        if (signBlock.getState() instanceof Sign) {
            Sign sign = (Sign) signBlock.getState();
            sign.setLine(0, ChatColor.GOLD + stripColor(sign.getLine(0)));
            sign.setLine(1, ChatColor.AQUA + stripColor(sign.getLine(1)));
            sign.setLine(2, ChatColor.YELLOW + stripColor(sign.getLine(2)));
            sign.setLine(3, ChatColor.GREEN + stripColor(sign.getLine(3)));
            sign.update();
        }

        e.getPlayer().sendMessage(Main.prefix + "Shop wurde erfolgreich verbunden!");
    }

    @EventHandler
    public void onSignRightClick(PlayerInteractEvent e) {
        if (e.getAction() != Action.RIGHT_CLICK_BLOCK) return;
        if (!(e.getClickedBlock().getState() instanceof Sign sign)) return;
        if (!shopManager.isShop(e.getClickedBlock())) return;

        Player player = e.getPlayer();
        String itemName = ChatColor.stripColor(sign.getLine(0));
        String type = ChatColor.stripColor(sign.getLine(1)).toLowerCase();
        int amount = Integer.parseInt(ChatColor.stripColor(sign.getLine(2)));
        double price = Double.parseDouble(ChatColor.stripColor(sign.getLine(3)));
        Material material = Material.matchMaterial(itemName);
        if (material == null) return;

        ItemStack item = new ItemStack(material, amount);
        Chest chest = (Chest) shopManager.getShop(e.getClickedBlock()).getChest().getState();

        if (type.equals("sell")) {
            if (!chest.getInventory().containsAtLeast(item, amount)) {
                player.sendMessage(Main.prefix + "Shop hat nicht genug Items zum Verkaufen.");
                return;
            }
            if (!hasInventorySpace(player, item)) {
                player.sendMessage(Main.prefix + "Nicht genug Platz im Inventar.");
                return;
            }

            chest.getInventory().removeItem(item);
            player.getInventory().addItem(item);
            economyManager.removeMoney(player.getUniqueId(), price);
            player.sendMessage(Main.prefix + "Gekauft für " + price + "€.");
        } else if (type.equals("buy")) {
            if (!economyManager.hasEnoughMoney(player.getUniqueId(), price)) {
                player.sendMessage(Main.prefix + "Nicht genug Geld.");
                return;
            }
            if (!chest.getInventory().containsAtLeast(item, amount)) {
                player.sendMessage(Main.prefix + "Shop hat nicht genug Items.");
                return;
            }
            chest.getInventory().removeItem(item);
            player.getInventory().addItem(item);
            economyManager.removeMoney(player.getUniqueId(), price);
            player.sendMessage(Main.prefix + "Gekauft für " + price + "€.");
        }
    }

    @EventHandler
    public void onChestBreak(BlockBreakEvent e) {
        Block block = e.getBlock();
        if (!(block.getState() instanceof Chest)) return;

        Player player = e.getPlayer();

        for (ShopData data : shopManager.getAllShops()) {
            if (data.getChest().equals(block)) {

                // Nicht Besitzer → blockieren
                if (!data.getOwner().equals(player.getUniqueId())) {
                    e.setCancelled(true);
                    player.sendMessage(Main.prefix + "Du darfst diese Shop-Kiste nicht abbauen.");
                    return;
                }

                // Keine Goldaxt in Hand → blockieren
                if (player.getInventory().getItemInMainHand() == null ||
                        player.getInventory().getItemInMainHand().getType() != Material.GOLDEN_AXE) {
                    e.setCancelled(true);
                    player.sendMessage(Main.prefix + "Du brauchst eine Goldaxt, um deinen Shop abzubauen.");
                    return;
                }

                // Shop entfernen
                shopManager.removeShopByChest(block);
                player.sendMessage(Main.prefix + "Shop wurde entfernt.");
                break;
            }
        }
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent e) {
        Block block = e.getBlock();

        if (!shopManager.isShopBlock(block)) return;

        Player player = e.getPlayer();
        ShopData shop = shopManager.getShop(block);

        if (shop == null) {
            e.setCancelled(true);
            player.sendMessage(Main.prefix + "§cDieser Shop ist ungültig.");
            return;
        }

        // Schutz: Nur der Besitzer darf abbauen
        if (!shop.getOwner().equals(player.getUniqueId())) {
            e.setCancelled(true);
            player.sendMessage(Main.prefix + "§cDu bist nicht der Besitzer dieses Shops!");
            return;
        }

        // Schutz: Nur mit Goldaxt
        if (player.getInventory().getItemInMainHand().getType() != Material.GOLDEN_AXE) {
            e.setCancelled(true);
            player.sendMessage(Main.prefix + "§cDu kannst diesen Shop nur mit einer Goldaxt abbauen!");
            return;
        }

        // Entferne den Shop
        shopManager.removeShop(shop.getSign());
        player.sendMessage(Main.prefix + "§aShop wurde erfolgreich entfernt.");
    }

    @EventHandler
    public void onSignChange(SignChangeEvent e) {
        Block block = e.getBlock();
        if (!(block.getState() instanceof Sign)) return;

        ShopData data = shopManager.getShop(block);
        if (data != null && !data.getOwner().equals(e.getPlayer().getUniqueId())) {
            e.setCancelled(true);
            e.getPlayer().sendMessage(Main.prefix + "Du darfst dieses Schild nicht ändern.");
        }
    }

    @EventHandler
    public void onChestAccess(PlayerInteractEvent e) {
        if (e.getClickedBlock() == null) return;
        if (!(e.getClickedBlock().getState() instanceof Chest)) return;

        for (ShopData data : shopManager.getAllShops()) {
            if (data.getChest().equals(e.getClickedBlock())) {
                if (!data.getOwner().equals(e.getPlayer().getUniqueId())) {
                    e.setCancelled(true);
                    e.getPlayer().sendMessage(Main.prefix + "Das ist nicht deine Shop-Kiste!");
                }
                break;
            }
        }
    }

    private boolean isValidSign(Sign sign) {
        try {
            if (Material.matchMaterial(sign.getLine(0)) == null) return false;
            String type = sign.getLine(1).toLowerCase();
            if (!(type.equals("buy") || type.equals("sell"))) return false;
            Integer.parseInt(sign.getLine(2));
            Double.parseDouble(sign.getLine(3));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private boolean hasInventorySpace(Player player, ItemStack item) {
        HashMap<Integer, ItemStack> leftover = player.getInventory().addItem(item.clone());
        for (ItemStack stack : leftover.values()) {
            if (stack != null && stack.getAmount() > 0) {
                return false;
            }
        }
        // Item wieder rausnehmen, weil dies nur ein Check war
        player.getInventory().removeItem(item);
        return true;
    }

    private String stripColor(String input) {
        return ChatColor.stripColor(input);
    }

}
