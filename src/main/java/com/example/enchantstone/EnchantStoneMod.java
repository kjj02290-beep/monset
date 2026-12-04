package com.example.enchantstone;

import com.example.enchantstone.currency.Currency;
import com.example.enchantstone.net.Net;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(EnchantStoneMod.MOD_ID)
public class EnchantStoneMod {
    public static final String MOD_ID = "enchantstone";

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);

    public static final RegistryObject<Item> ENCHANT_STONE =
            ITEMS.register("enchant_stone", () -> new Item(new Item.Properties()));

    public EnchantStoneMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        Currency.register();
        ITEMS.register(bus);
        Net.register();
        bus.addListener(this::addCreativeItems);
    }

    private void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.INGREDIENTS) {
            event.accept(ENCHANT_STONE);
            for (RegistryObject<Item> note : Currency.NOTES.values()) {
                event.accept(note);
            }
        }
    }
}
