package me.profelements.dynatech.listeners;

import org.bukkit.Bukkit;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.inventory.ItemStack;
import org.bukkit.plugin.Plugin;

import io.github.bakedlibs.dough.collections.Pair;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.events.SlimefunItemRegistryFinalizedEvent;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.implementation.Slimefun;
import me.mrCookieSlime.Slimefun.Objects.SlimefunItem.abstractItems.MachineRecipe;
import me.profelements.dynatech.items.backpacks.PicnicBasket;
import me.profelements.dynatech.items.electric.SeedPlucker;
import me.profelements.dynatech.items.electric.generators.CulinaryGenerator;
import me.profelements.dynatech.registries.Items;
import me.profelements.dynatech.utils.AddonReflection;

public class GastronomiconIntegrationListener implements Listener {

    public GastronomiconIntegrationListener(Plugin plugin) {
        plugin.getServer().getPluginManager().registerEvents(this, plugin);
    }

    @EventHandler
    public void onSlimefunRegistyFinalized(SlimefunItemRegistryFinalizedEvent e) {
        boolean gastronomiconInstalled = Bukkit.getServer().getPluginManager().isPluginEnabled("Gastronomicon");
        SlimefunItem item1 = SlimefunItem.getByItem(Items.FOOD_GENERATOR.stack());
        SlimefunItem item2 = SlimefunItem.getByItem(Items.SEED_PLUCKER.stack());
        RecipeType harvestRecipe = AddonReflection.getRecipeType(
                "io.github.schntgaispock.gastronomicon.core.slimefun.recipes.GastroRecipeType",
                "HARVEST");
        Object noTexture = AddonReflection.getStaticFieldValue(
                "io.github.schntgaispock.gastronomicon.util.item.HeadTextures",
                "NONE");

        if (item1 instanceof CulinaryGenerator cg && item2 instanceof SeedPlucker sp && gastronomiconInstalled
                && harvestRecipe != null) {
            for (SlimefunItem item : Slimefun.getRegistry().getEnabledSlimefunItems()) {
                ItemStack itemStack = item.getItem();

                if (AddonReflection.isInstance(itemStack, "io.github.schntgaispock.gastronomicon.api.items.FoodItemStack")
                        && !item.getId().contains("GN_PERFECT")) {
                    Object texture = AddonReflection.invokeMethod(itemStack, "getTexture");
                    Integer hunger = AddonReflection.invokeInt(itemStack, "getHunger");
                    Float saturation = AddonReflection.invokeFloat(itemStack, "getSaturation");

                    if (hunger != null && saturation != null && (noTexture == null || !noTexture.equals(texture))) {
                        cg.registerFuel(itemStack, hunger * 4);
                        PicnicBasket.registerFood(itemStack, new Pair<>(hunger, saturation));
                    }
                }

                if (item.getRecipeType() == harvestRecipe && item.getRecipe().length > 4 && item.getRecipe()[4] != null) {
                    sp.registerRecipe(new MachineRecipe(10, new ItemStack[] { item.getRecipeOutput() },
                            new ItemStack[] { item.getRecipe()[4] }));
                }
            }
        }
    }
}
