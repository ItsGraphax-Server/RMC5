package de.itsgraphax.rmc5.misc;

import net.kyori.adventure.audience.Audience;
import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.TextColor;
import net.kyori.adventure.text.format.TextDecoration;
import org.bukkit.entity.EntityType;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;

public class HintListener implements Listener {
    @EventHandler
    void onEntityDeath(EntityDeathEvent event) {
        Audience a = Audience.audience(event.getEntity().getLocation().getNearbyPlayers(50));
        if (event.getEntityType() == EntityType.WARDEN) {
            a.sendMessage(Component
                    .text("Your next quest is found after defeating the big monster of the oceans")
                    .decorate(TextDecoration.ITALIC));
        } else if (event.getEntityType() == EntityType.ELDER_GUARDIAN) {
            a.sendMessage(Component
                    .text("Now get yourself 3 black skulls and defeat your monstrous creation")
                    .decorate(TextDecoration.ITALIC));
        } else if (event.getEntityType() == EntityType.WITHER) {
            a.sendMessage(Component.text("Error: org.bukkit.location.Location[:67]: Can't teleport player to coordinates (3402, -64, -2031)")
                    .color(TextColor.color(0xFF0000)));
        }
    }
}
