package dev.j3fftw.extrautils.utils;

import me.profelements.dynatech.utils.DynamicLore;

public final class LoreBuilderDynamic {

    private LoreBuilderDynamic() {
    }

    public static String power(int amount, String suffix) {
        return DynamicLore.power(amount, suffix);
    }

    public static String powerPerTick(int amount) {
        return DynamicLore.powerPerTick(amount);
    }

    public static String powerPerSecond(int amount) {
        return DynamicLore.powerPerSecond(amount);
    }
}
