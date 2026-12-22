package de.itsgraphax.rmc5.customItems.recipes.token;

import de.itsgraphax.grphxLib.citems.Citem;
import de.itsgraphax.grphxLib.citems.RequireCitemOverride;
import de.itsgraphax.rmc5.customItems.recipes.RecipeHelper;
import de.itsgraphax.rmc5.token.TokenIdentifier;
import org.bukkit.Material;
import org.bukkit.inventory.ShapedRecipe;

import static de.itsgraphax.rmc5.RmcPlugin.rmc;

public class BeaconTokenRecipe implements RecipeHelper {
    public static void register() {
        Citem token = rmc.tokenManager.tokenFromId(TokenIdentifier.BEACON);
        Citem noxiumIngot = ci.get(ns.itemNoxiumIngot());
        assert noxiumIngot != null;

        ShapedRecipe recipe = new ShapedRecipe(ns.recipeBeaconToken(), token.createItem());

        recipe.shape("ggg", "gng", "oso");
        recipe.setIngredient('n', noxiumIngot.createItem().getType());
        recipe.setIngredient('g', Material.GLASS);
        recipe.setIngredient('o', Material.OBSIDIAN);
        recipe.setIngredient('s', Material.NETHER_STAR);

        ci.override(ns.recipeBeaconToken(), new RequireCitemOverride(noxiumIngot, 5));

        s.addRecipe(recipe);
    }
}
