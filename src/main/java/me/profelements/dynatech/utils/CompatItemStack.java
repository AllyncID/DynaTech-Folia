package me.profelements.dynatech.utils;

import java.util.Arrays;
import java.util.function.Consumer;

import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;

import io.github.thebusybiscuit.slimefun4.api.items.SlimefunItemStack;

public final class CompatItemStack {

    private CompatItemStack() {
    }

    public static ItemStack of(Material material, Consumer<ItemMeta> consumer) {
        ItemStack item = new ItemStack(material);
        ItemMeta meta = item.getItemMeta();

        if (meta != null) {
            consumer.accept(meta);
            item.setItemMeta(meta);
        }

        return item;
    }

    public static ItemStack of(Material material, String name, String... lore) {
        return of(new ItemStack(material), name, lore);
    }

    public static ItemStack of(ItemStack item) {
        return item.clone();
    }

    public static ItemStack of(ItemStack item, String name, String... lore) {
        ItemStack copy = item.clone();
        ItemMeta meta = copy.getItemMeta();

        if (meta != null) {
            meta.setDisplayName(colorize(name));

            if (lore.length > 0) {
                meta.setLore(Arrays.stream(lore).map(CompatItemStack::colorize).toList());
            }

            copy.setItemMeta(meta);
        }

        return copy;
    }

    public static ItemStack[] array(Object... values) {
        ItemStack[] items = new ItemStack[values.length];

        for (int i = 0; i < values.length; i++) {
            items[i] = from(values[i]);
        }

        return items;
    }

    public static ItemStack from(Object value) {
        if (value == null) {
            return null;
        }

        if (value instanceof ItemStack itemStack) {
            return itemStack.clone();
        }

        if (value instanceof SlimefunItemStack slimefunItemStack) {
            return slimefunItemStack.item();
        }

        throw new IllegalArgumentException("Unsupported item stack type: " + value.getClass().getName());
    }

    private static String colorize(String value) {
        return ChatColor.translateAlternateColorCodes('&', value);
    }
}
