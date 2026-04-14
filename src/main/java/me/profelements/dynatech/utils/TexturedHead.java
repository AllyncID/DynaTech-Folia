package me.profelements.dynatech.utils;

import java.net.MalformedURLException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

import org.bukkit.Bukkit;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.SkullMeta;
import org.bukkit.profile.PlayerProfile;
import org.bukkit.profile.PlayerTextures;

public final class TexturedHead {

    private static final String TEXTURE_BASE_URL = "https://textures.minecraft.net/texture/";

    private TexturedHead() {
    }

    public static ItemStack of(String textureHash) {
        ItemStack head = new ItemStack(Material.PLAYER_HEAD);
        SkullMeta meta = (SkullMeta) head.getItemMeta();

        if (meta == null) {
            return head;
        }

        PlayerProfile profile = Bukkit.createPlayerProfile(
                UUID.nameUUIDFromBytes(textureHash.getBytes(StandardCharsets.UTF_8)),
                "dynatech"
        );
        PlayerTextures textures = profile.getTextures();
        textures.setSkin(toTextureUrl(textureHash));
        profile.setTextures(textures);

        meta.setOwnerProfile(profile);
        head.setItemMeta(meta);
        return head;
    }

    private static URL toTextureUrl(String textureHash) {
        try {
            return URI.create(TEXTURE_BASE_URL + textureHash).toURL();
        } catch (MalformedURLException e) {
            throw new IllegalArgumentException("Invalid texture hash: " + textureHash, e);
        }
    }
}
