package de.itsgraphax.rmc5;

import de.itsgraphax.grphxLib.citems.CitemListener;
import de.itsgraphax.grphxLib.citems.CitemManager;
import de.itsgraphax.grphxLib.config.ConfigUpdater;
import de.itsgraphax.grphxLib.shorthands.OnEnable;
import de.itsgraphax.grphxLib.utils.ResourcepackSender;
import de.itsgraphax.grphxLib.utils.RichText;
import de.itsgraphax.rmc5.commands.*;
import de.itsgraphax.rmc5.customItems.*;
import de.itsgraphax.rmc5.customItems.listeners.AdvancementListener;
import de.itsgraphax.rmc5.customItems.listeners.DolphinFinListener;
import de.itsgraphax.rmc5.customItems.listeners.RecipeListener;
import de.itsgraphax.rmc5.customItems.listeners.WanderingTraderListener;
import de.itsgraphax.rmc5.customItems.recipes.RecipeManager;
import de.itsgraphax.rmc5.events.EventManager;
import de.itsgraphax.rmc5.managers.Namespaces;
import de.itsgraphax.rmc5.managers.PdcData;
import de.itsgraphax.rmc5.managers.RmcDataManager;
import de.itsgraphax.rmc5.managers.UIManager;
import de.itsgraphax.rmc5.misc.Cure4AllListener;
import de.itsgraphax.rmc5.misc.DisableFireAspectListener;
import de.itsgraphax.rmc5.misc.NoMaceEnchantListener;
import de.itsgraphax.rmc5.misc.TraderSpawner;
import de.itsgraphax.rmc5.token.TokenListener;
import de.itsgraphax.rmc5.token.TokenManager;
import net.kyori.adventure.text.logger.slf4j.ComponentLogger;
import org.bukkit.plugin.java.JavaPlugin;

public final class RmcPlugin extends JavaPlugin {
    public static RmcPlugin rmc;

    public final CitemManager cim = new CitemManager();
    public final RichText rt = new RichText();

    public final Namespaces ns = new Namespaces(this);
    public final PdcData pdc;
    public final RmcDataManager data;

    public final UIManager uiManager;
    public EventManager eventManager;
    public TokenManager tokenManager;

    public RmcPlugin() {
        super();

        rmc = this;

        pdc = new PdcData();
        data = new RmcDataManager();
        uiManager = new UIManager();
    }

    @Override
    public void onEnable() {
        new ConfigUpdater(this, "config.yml").updateConfig();
        reloadConfig();

        tokenManager = new TokenManager();
        eventManager = new EventManager();

        cim.register(new NoxiumIngot());
        cim.register(new NoxiumNugget());
        cim.register(new BlueMatter());
        cim.register(new DarkMatter());
        cim.register(new GoldenMatter());
        cim.register(new Repairer());
        cim.register(new DolphinFin());
        RecipeManager.registerRecipe();


        OnEnable.registerEvents(this,
                new CitemListener(cim),
                new TokenListener(),
                new AdvancementListener(),
                new WanderingTraderListener(),
                new RecipeListener(),
                new DisableFireAspectListener(),
                new NoMaceEnchantListener(),
                new Cure4AllListener(),
                new DolphinFinListener(),
                new ResourcepackSender("rmc5", "1.3.0")
        );
        OnEnable.registerEvents(this, tokenManager.allTokens());
        OnEnable.registerCommands(this,
                DebugBrigadier::register,
                TokenBrigadier::register,
                UnequipBrigadier::register,
                PayBrigadier::register,
                BalanceBrigadier::register
        );

        getServer().getScheduler().runTaskTimer(this, () -> {
            tokenManager.tick();
            TraderSpawner.tick();
            uiManager.render();
        }, 1, 1);

    }

    @Override
    public void onDisable() {
        logger().info(rt.parse("RmcPlugin successfully disabled"));
    }

    @Deprecated
    public static RmcPlugin instance() {
        return rmc;
    }

    @Deprecated
    public ComponentLogger logger() {
        return getComponentLogger();
    }

    @Deprecated
    public CitemManager cim() {
        return cim;
    }

    @Deprecated
    public RichText rt() {
        return rt;
    }

    @Deprecated
    public Namespaces ns() {
        return ns;
    }

    @Deprecated
    public PdcData pdc() {
        return pdc;
    }

    @Deprecated
    public RmcDataManager data() {
        return data;
    }

    @Deprecated
    public TokenManager tokenManager() {
        return tokenManager;
    }
}
