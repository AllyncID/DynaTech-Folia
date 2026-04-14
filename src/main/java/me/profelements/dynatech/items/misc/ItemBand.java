package me.profelements.dynatech.items.misc;

import io.github.thebusybiscuit.slimefun4.api.items.ItemGroup;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItem;
import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;
import io.github.thebusybiscuit.slimefun4.api.recipes.RecipeType;
import io.github.thebusybiscuit.slimefun4.libraries.dough.data.persistent.PersistentDataAPI;
import me.profelements.dynatech.DynaTech;
import me.profelements.dynatech.registries.Items;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.potion.PotionEffect;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ItemBand extends SlimefunItem {

    public static final NamespacedKey KEY = new NamespacedKey(DynaTech.getInstance(), "item_band");
    private static final String LORE_PREFIX = "Bandaid: ";
    private final PotionEffect[] potionEffects;

    public ItemBand(ItemGroup itemGroup, SlimefunItemStack item, RecipeType recipeType, ItemStack[] recipe, PotionEffect[] potionEffects) {
        super(itemGroup, item, recipeType, recipe);
        
        this.potionEffects = potionEffects;
    }

    public PotionEffect[] getPotionEffects() {
        return potionEffects;
    }

    public static boolean containsItemBand(ItemStack item) {
        return getAppliedBandId(item) != null;
    }

    @Nullable
    public static String getAppliedBandId(@Nullable ItemStack item) {
        if (item == null || item.getType() == Material.AIR || !item.hasItemMeta()) {
            return null;
        }

        ItemMeta itemMeta = item.getItemMeta();
        String id = PersistentDataAPI.getString(itemMeta, KEY);
        if (id != null) {
            return id;
        }

        String legacyId = resolveLegacyBandId(itemMeta);
        if (legacyId != null) {
            PersistentDataAPI.setString(itemMeta, KEY, legacyId);
            item.setItemMeta(itemMeta);
        }

        return legacyId;
    }

    @Nullable
    public ItemStack applyToItem(@Nullable ItemStack item) {
        if (item != null && item.getType() != Material.AIR) {
            ItemMeta im = item.getItemMeta();
            if (im == null) {
                return null;
            }

            List<String> lore = im.hasLore() ? new ArrayList<>(im.getLore()) : new ArrayList<>();

            removeBandLore(lore);
            lore.add(ChatColor.WHITE + LORE_PREFIX + getPotionEffects()[0].getType().getKey().getKey());
            PersistentDataAPI.setString(im, KEY, this.getId());

            im.setLore(lore);
            item.setItemMeta(im);
            return item;
        }
        return null;
    }

    @Nullable
    public static ItemStack removeFromItem(@Nullable ItemStack item) {
        if (item != null && item.getType() != Material.AIR) {
            ItemMeta im = item.getItemMeta();
            if (im == null) {
                return null;
            }

            List<String> lore = im.hasLore() ? new ArrayList<>(im.getLore()) : new ArrayList<>();

            im.getPersistentDataContainer().remove(KEY);

            removeBandLore(lore);

            im.setLore(lore.isEmpty() ? null : lore);
            item.setItemMeta(im);

            return item;
        }
        return null;
    }

    @Nullable
    private static String resolveLegacyBandId(@Nullable ItemMeta itemMeta) {
        if (itemMeta == null || !itemMeta.hasLore()) {
            return null;
        }

        for (String line : itemMeta.getLore()) {
            String strippedLine = ChatColor.stripColor(line);
            if (strippedLine == null || !strippedLine.startsWith(LORE_PREFIX)) {
                continue;
            }

            String effectToken = strippedLine.substring(LORE_PREFIX.length()).trim();
            String bandId = resolveBandId(effectToken);
            if (bandId != null) {
                return bandId;
            }
        }

        return null;
    }

    @Nullable
    private static String resolveBandId(String effectToken) {
        String normalized = effectToken.toLowerCase(Locale.ROOT).replace(' ', '_');

        return switch (normalized) {
            case "health", "health_boost", "healthy_item_band", "health_item_band" ->
                    Items.ITEM_BAND_HEALTH.stack().getItemId();
            case "haste", "hasty_item_band", "haste_item_band" ->
                    Items.ITEM_BAND_HASTE.stack().getItemId();
            default -> null;
        };
    }

    private static void removeBandLore(List<String> lore) {
        lore.removeIf(line -> {
            String strippedLine = ChatColor.stripColor(line);
            return strippedLine != null && strippedLine.startsWith(LORE_PREFIX);
        });
    }

}
