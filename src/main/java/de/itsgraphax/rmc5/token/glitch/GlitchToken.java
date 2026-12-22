package de.itsgraphax.rmc5.token.glitch;

import de.itsgraphax.rmc5.misc.Utils;
import de.itsgraphax.rmc5.token.Token;
import de.itsgraphax.rmc5.token.TokenIdentifier;
import de.itsgraphax.rmc5.token.TokenRarity;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import org.bukkit.Bukkit;
import org.bukkit.Particle;
import org.bukkit.entity.LivingEntity;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.inventory.EntityEquipment;

import java.util.Random;

import static de.itsgraphax.rmc5.RmcPlugin.rmc;

public class GlitchToken extends Token {
    private static final Random rand = new Random();
    private static final Sound sound = Sound.sound(Key.key("item.armor.crack_wolf"), Sound.Source.MASTER, 1.4f, 1f);

    public GlitchToken() {
        super(TokenIdentifier.GLITCH, TokenRarity.MYTHIC);
    }

    @EventHandler
    void onDamage(EntityDamageEvent event) {
        if (!(event.getDamageSource().getCausingEntity() instanceof Player p)) return;
        if (!hasWorkingToken(p)) return;

        if (!(event.getEntity() instanceof LivingEntity e)) return;
        EntityEquipment equipment = e.getEquipment();
        if (equipment == null) return;

        if (rand.nextDouble() >= config.getDouble("unequipChance")) return;


        var armor = equipment.getArmorContents();
        var slot = rand.nextInt(armor.length);

        if (armor[slot] == null) return;

        Utils.circleParticles(e.getLocation(), 1, 0.1, Particle.DRAGON_BREATH, 1f);
        Utils.getOnlineAudience().playSound(sound, e);

        if (e instanceof Player pI) pI.give(armor[slot]);

        armor[slot] = null;
        equipment.setArmorContents(armor);
    }

    @Override
    public void onTrigger(Player p) {
        for (var pI : Bukkit.getOnlinePlayers()) {
            if (pI == p) continue;

            var t0 = rmc.pdc.getEquippedToken(pI, 0);
            var t1 = rmc.pdc.getEquippedToken(pI, 1);

            rmc.pdc.setLastUse(pI, t0, System.currentTimeMillis());
            rmc.pdc.setLastUse(pI, t1, System.currentTimeMillis());
        }
    }
}
