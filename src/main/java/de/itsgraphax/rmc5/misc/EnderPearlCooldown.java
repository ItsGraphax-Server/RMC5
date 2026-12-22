package de.itsgraphax.rmc5.misc;

import io.papermc.paper.event.player.PlayerItemCooldownEvent;
import org.bukkit.GameMode;
import org.bukkit.Material;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import static de.itsgraphax.rmc5.RmcPlugin.rmc;

public class EnderPearlCooldown implements Listener {
    @EventHandler
    void onThrow(PlayerItemCooldownEvent event) {
        if (event.getType() != Material.ENDER_PEARL) return;
        if (event.getPlayer().getGameMode() == GameMode.CREATIVE) return;

        event.setCooldown(rmc.getConfig().getInt("misc.enderPearlCooldown", 200));
    }
}
