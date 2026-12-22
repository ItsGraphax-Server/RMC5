package de.itsgraphax.rmc5.customItems.recipes;

import de.itsgraphax.grphxLib.citems.CitemManager;
import de.itsgraphax.rmc5.managers.Namespaces;
import org.bukkit.Server;

import static de.itsgraphax.rmc5.RmcPlugin.rmc;

public interface RecipeHelper {
    Namespaces ns = rmc.ns;
    CitemManager ci = rmc.cim;
    Server s = rmc.getServer();
}
