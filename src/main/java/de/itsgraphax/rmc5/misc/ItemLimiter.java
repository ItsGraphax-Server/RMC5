package de.itsgraphax.rmc5.misc;

import io.papermc.paper.datacomponent.DataComponentTypes;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityPickupItemEvent;
import org.bukkit.event.inventory.InventoryAction;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.event.inventory.InventoryDragEvent;
import org.bukkit.inventory.ItemStack;

import java.util.EnumMap;
import java.util.Map;

import static de.itsgraphax.rmc5.RmcPlugin.rmc;

public class ItemLimiter implements Listener {
    private Map<Material, Integer> getLimits() {
        Map<Material, Integer> limits = new EnumMap<>(Material.class);

        var section = rmc.getConfig().getConfigurationSection("misc.itemLimits");

        if (section == null) return limits;

        for (String key : section.getKeys(false)) {
            Material material = Material.matchMaterial(key);

            if (material != null && section.isInt(key)) {
                limits.put(material, Math.max(0, section.getInt(key)));
            }
        }

        return limits;
    }

    private void add(Map<Material, Integer> amounts, ItemStack item, int multiplier) {
        if (item == null || item.getType().isAir()) return;

        amounts.merge(item.getType(), item.getAmount() * multiplier, Integer::sum);

        var contents = item.getData(DataComponentTypes.BUNDLE_CONTENTS);
        if (contents != null) {
            for (ItemStack contained : contents.contents()) {
                add(amounts, contained, multiplier * item.getAmount());
            }
        }
    }

    private Map<Material, Integer> count(Player player) {
        Map<Material, Integer> amounts = new EnumMap<>(Material.class);

        for (ItemStack item : player.getInventory().getContents()) add(amounts, item, 1);

        add(amounts, player.getItemOnCursor(), 1);

        return amounts;
    }

    private boolean exceeds(Player player, Map<Material, Integer> changes) {
        var limits = getLimits();

        if (limits.isEmpty()) return false;

        var current = count(player);

        for (var entry : changes.entrySet()) {
            Material material = entry.getKey();
            Integer limit = limits.get(material);

            if (limit == null || entry.getValue() <= 0) continue;

            if (current.getOrDefault(material, 0) + entry.getValue() > limit) {
                return true;
            }
        }

        return false;
    }

    private boolean exceeds(Player player, ItemStack item) {
        Map<Material, Integer> changes = new EnumMap<>(Material.class);
        add(changes, item, 1);
        return exceeds(player, changes);
    }

    private boolean isEmpty(ItemStack item) {
        return item == null || item.getType().isAir();
    }

    private ItemStack withAmount(ItemStack item, int amount) {
        if (isEmpty(item) || amount <= 0) return null;

        var copy = item.clone();
        copy.setAmount(amount);
        return copy;
    }

    @EventHandler(ignoreCancelled = true)
    public void onPickup(EntityPickupItemEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.getGameMode() == GameMode.CREATIVE) return;

        if (exceeds(player, event.getItem().getItemStack())) {
            event.setCancelled(true);
        }
    }

    @EventHandler(ignoreCancelled = true)
    public void onClick(InventoryClickEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (player.getGameMode() == GameMode.CREATIVE) return;

        var action = event.getAction();
        int topSize = event.getView().getTopInventory().getSize();
        int rawSlot = event.getRawSlot();

        boolean fromTop = rawSlot >= 0 && rawSlot < topSize;

        var clicked = event.getCurrentItem();
        var cursor = event.getCursor();

        Map<Material, Integer> changes = new EnumMap<>(Material.class);

        if (action == InventoryAction.COLLECT_TO_CURSOR) {
            ItemStack target = !isEmpty(cursor) ? cursor : clicked;

            if (isEmpty(target)) return;

            int available = 0;

            for (var item : event.getView().getTopInventory().getContents()) {
                if (item != null && item.isSimilar(target)) available += item.getAmount();
            }

            int cursorAmount = isEmpty(cursor) ? 0 : cursor.getAmount();
            int space = target.getMaxStackSize() - cursorAmount;
            int incoming = Math.clamp(space, 0, available);

            add(changes, withAmount(target, incoming), 1);

        } else if (action == InventoryAction.CLONE_STACK) {
            if (isEmpty(clicked)) return;

            add(changes, withAmount(clicked, clicked.getMaxStackSize()), 1);
            add(changes, cursor, -1);

        } else if (fromTop) {
            switch (action) {
                case PICKUP_HALF:
                    if (!isEmpty(clicked)) add(
                            changes,
                            withAmount(clicked, (clicked.getAmount() + 1) / 2),
                            1
                    );
                    break;

                case PICKUP_ONE:
                    add(changes, withAmount(clicked, 1), 1);
                    break;

                case SWAP_WITH_CURSOR:
                    add(changes, clicked, 1);
                    add(changes, cursor, -1);
                    break;

                case HOTBAR_SWAP:
                    add(changes, clicked, 1);

                    int button = event.getHotbarButton();
                    ItemStack hotbar = null;

                    if (button >= 0 && button <= 8) {
                        hotbar = player.getInventory().getItem(button);
                    } else if (button == 40) {
                        hotbar = player.getInventory().getItemInOffHand();
                    }

                    add(changes, hotbar, -1);
                    break;

                case PLACE_ALL, PLACE_SOME, PLACE_ONE, NOTHING, DROP_ALL_SLOT, DROP_ONE_SLOT, DROP_ALL_CURSOR,
                     DROP_ONE_CURSOR:
                    break;

                default:
                    add(changes, clicked, 1);
                    break;
            }
        }

        if (exceeds(player, changes)) event.setCancelled(true);
    }

    @EventHandler(ignoreCancelled = true)
    public void onDrag(InventoryDragEvent event) {
        if (!(event.getWhoClicked() instanceof Player player)) return;
        if (player.getGameMode() == GameMode.CREATIVE) return;

        Map<Material, Integer> changes = new EnumMap<>(Material.class);

        int topSize = event.getView().getTopInventory().getSize();

        add(changes, event.getOldCursor(), -1);
        add(changes, event.getCursor(), 1);

        for (var entry : event.getNewItems().entrySet()) {

            int rawSlot = entry.getKey();

            if (rawSlot < topSize) continue;

            var previous = event.getView().getItem(rawSlot);
            var next = entry.getValue();

            add(changes, previous, -1);
            add(changes, next, 1);
        }

        if (exceeds(player, changes)) event.setCancelled(true);
    }
}
