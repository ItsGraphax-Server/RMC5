package de.itsgraphax.rmc5.token.beacon;

import de.itsgraphax.fusion.engine.text.positionedText.Offset;
import de.itsgraphax.rmc5.misc.Utils;
import de.itsgraphax.rmc5.token.Token;
import de.itsgraphax.rmc5.token.TokenIdentifier;
import de.itsgraphax.rmc5.token.TokenRarity;
import io.papermc.paper.registry.RegistryAccess;
import io.papermc.paper.registry.RegistryKey;
import net.kyori.adventure.key.Key;
import net.kyori.adventure.sound.Sound;
import net.kyori.adventure.text.Component;
import org.bukkit.Bukkit;
import org.bukkit.Color;
import org.bukkit.Registry;
import org.bukkit.configuration.ConfigurationSection;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.event.entity.EntityDamageByEntityEvent;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.potion.PotionEffectType;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import static de.itsgraphax.rmc5.RmcPlugin.rmc;

public class BeaconToken extends Token {
    protected static final int BAR_WIDTH = 70;

    protected final Registry<@NotNull PotionEffectType> potionEffectRegistry = RegistryAccess.registryAccess()
            .getRegistry(RegistryKey.MOB_EFFECT);

    protected final Map<UUID, BeaconPlayerData> uuidToData = new HashMap<>();

    public BeaconToken() {
        super(TokenIdentifier.BEACON, TokenRarity.EPIC);
    }


    protected void resetPlayerData(Player p) {
        UUID uuid = p.getUniqueId();
        uuidToData.put(uuid, new BeaconPlayerData());
    }

    protected void rewardPoints(Player p, int amount) {
        var data = getPlayerData(p);

        data.points += amount;
        data.nextPointDeduction = System.currentTimeMillis() + (long) (config.getDouble("pointDeductionGrace") * 1000);

    }

    protected BeaconPlayerData getPlayerData(Player p) {
        return uuidToData.get(p.getUniqueId());
    }

    protected int getMaxPointsForLevel(int level) {
        return (int) (config.getInt("pointReqBase")
                * Math.pow(config.getDouble("pointReqMultiplier"),
                level));
    }


    protected void updateLevel(Player p) {
        var data = getPlayerData(p);

        if (data.points < 0) {
            if (data.level > 0) {
                data.level--;
                data.points = getMaxPointsForLevel(data.level) - 1;

                p.playSound(Sound.sound(Key.key("minecraft", "block.beacon.deactivate"),
                        Sound.Source.MASTER, 1, (float) (1 + data.level * 0.2)), p);
            } else data.points = 0;
        }

        if (data.points >= getMaxPointsForLevel(data.level) && data.level < 4) {
            data.level++;
            data.points = 0;

            p.playSound(Sound.sound(Key.key("minecraft", "block.beacon.activate"),
                    Sound.Source.MASTER, 1, (float) (1 + data.level * 0.2)), p);

        }

        if (data.level < 0) {
            data.level = 0;
            data.points = 0;
        }
        if (data.level > 4) {
            data.level = 4;
            data.points = getMaxPointsForLevel(4) - 1;
        }
    }


    @Override
    public @NotNull Component renderUi(Player p) {
        var data = getPlayerData(p);

        int charOffset = 16 * data.level;
        var onChar = (char) (charOffset + 1) + "\u1000";
        var offChar = (char) (charOffset + 2) + "\u1000";
        var outerChar = (char) (charOffset + 3) + "\u1000";
        var innerChar = (char) (charOffset + 4) + "\u1000";

        var maxPoints = getMaxPointsForLevel(data.level);
        int onParts = (int) ((double) data.points / maxPoints * BAR_WIDTH);


        StringBuilder builder = new StringBuilder();

        builder.append(outerChar);

        if (onParts > 0) builder.append(onChar);
        else builder.append(offChar);
        builder.append("\u1000");
        builder.append(innerChar);

        builder.repeat(onChar, Math.max(0, (onParts - 1)));
        builder.repeat(offChar, Math.max(0, (BAR_WIDTH - onParts - 1)));

        builder.append("\u1000");
        builder.append(innerChar).append(outerChar);

        return Offset.createOffset((-BAR_WIDTH / 2) - 1)
                .append(Component.text(builder.toString()).font(rmc.ns.hasteTokenBarsFont()))
                .append(Offset.createOffset((-BAR_WIDTH / 2) - 1));
    }


    @Override
    public void onEquip(Player p) {
        resetPlayerData(p);
    }

    @EventHandler
    void onJoin(PlayerJoinEvent e) {
        resetPlayerData(e.getPlayer());
    }


    @EventHandler
    void onBlockBreak(BlockBreakEvent e) {
        Player p = e.getPlayer();
        if (!hasWorkingToken(p) || isActive(p)) return;

        rewardPoints(p, 2);
        updateLevel(p);
    }

    @EventHandler
    void onDamage(EntityDamageByEntityEvent e) {
        if (!(e.getDamager() instanceof Player p)) return;
        if (!hasWorkingToken(p) || isActive(p)) return;

        rewardPoints(p, (int) Math.ceil(e.getDamage() * 0.5));
        updateLevel(p);
    }

    @Override
    public void onTick(Player p) {
        var data = getPlayerData(p);


        if (System.currentTimeMillis() > data.nextPointDeduction) {
            data.points -= (int) Math.ceil(getMaxPointsForLevel(data.level) *
                            config.getDouble("pointDeductionMultiplier"));
            updateLevel(p);

            data.nextPointDeduction = System.currentTimeMillis() + 250;
        }


        ConfigurationSection effects = config.getConfigurationSection(
                String.format("effects.%s", data.level));

        if (effects == null) return;

        for (String effect : effects.getKeys(false)) {
            int val = effects.getInt(effect);
            switch (effect) {
                case "minHunger" -> {
                    if (p.getFoodLevel() < val) p.setFoodLevel(val);
                }
                default -> p.addPotionEffect(Utils.tokenEffect(potionEffectRegistry.get(Key.key(effect)), val));
            }
        }

        if (data.level == 4) {
            Utils.tokenCirclePlayerParticles(p, Color.GRAY);
        }
    }


    @Override
    public void onActiveEnd(Player p) {
        resetPlayerData(p);
    }

    @Override
    public void onActiveTick(Player p) {
        if (Bukkit.getCurrentTick() % 20 != 0) return;

        var data = getPlayerData(p);
        data.points -= (int) (getMaxPointsForLevel(data.level) / getDurationMs() / 1000);
    }

    @Override
    public void onTrigger(Player p) {
        var data = getPlayerData(p);

        if (data.level < 4) data.level++;
        data.points = getMaxPointsForLevel(data.level);
        data.nextPointDeduction = System.currentTimeMillis() + getDurationMs();
    }
}
