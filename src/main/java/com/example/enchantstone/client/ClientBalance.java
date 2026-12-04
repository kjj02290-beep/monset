package com.example.enchantstone.client;

/** Client-side copy of the player's balance, updated by the server. */
public final class ClientBalance {
    private static long value;

    private ClientBalance() {}

    public static long get() { return value; }

    public static void set(long newValue) { value = newValue; }

    public static String format(long amount) {
        return String.format("%,d", amount);
    }
}
