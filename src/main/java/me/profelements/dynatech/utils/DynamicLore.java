package me.profelements.dynatech.utils;

public final class DynamicLore {

    private DynamicLore() {
    }

    public static String power(int amount, String suffix) {
        return "&8Energy: &e" + amount + " J" + suffix;
    }

    public static String powerPerTick(int amount) {
        return power(amount, " / tick");
    }

    public static String powerPerSecond(int amount) {
        return power(amount, " / second");
    }
}
