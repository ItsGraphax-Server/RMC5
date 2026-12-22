package de.itsgraphax.rmc5.token.phantom;

import de.itsgraphax.rmc5.token.Token;
import de.itsgraphax.rmc5.token.TokenIdentifier;
import de.itsgraphax.rmc5.token.TokenRarity;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;

import static de.itsgraphax.rmc5.RmcPlugin.rmc;

public class PhantomToken extends Token {
    public PhantomToken() {
        super(TokenIdentifier.PHANTOM, TokenRarity.EPIC);
    }

    // TODO: Passive

    @Override
    public void onActiveEnd(Player p) {
        for (Player pI : Bukkit.getOnlinePlayers()) {
            pI.showPlayer(rmc, p);
        }
    }

    @EventHandler
    void onPlayerLeave(PlayerQuitEvent e) {
        for (Player pI : Bukkit.getOnlinePlayers()) {
            if (!isActive(pI)) continue;

            e.getPlayer().showPlayer(rmc, pI);
        }
    }

    @EventHandler
    void onPlayerJoin(PlayerJoinEvent e) {
        for (Player pI : Bukkit.getOnlinePlayers()) {
            if (!isActive(pI)) continue;

            e.getPlayer().hidePlayer(rmc, pI);
        }
    }

    @Override
    public void onTrigger(Player p) {
        for (Player pI : Bukkit.getOnlinePlayers()) {
            if (pI == p) continue;
            pI.hidePlayer(rmc, p);
        }
    }
}
