package com.example.enchantstone.currency;

import com.example.enchantstone.EnchantStoneMod;
import com.example.enchantstone.net.Net;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EnchantStoneMod.MOD_ID)
public final class CurrencyEvents {
    private CurrencyEvents() {}

    /** Keep the balance when the player dies or changes dimension. */
    @SubscribeEvent
    public static void onClone(PlayerEvent.Clone event) {
        Currency.setBalance(event.getEntity(), Currency.getBalance(event.getOriginal()));
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            Net.sendBalance(player);
        }
    }
}
