package com.example.enchantstone.client;

import com.example.enchantstone.EnchantStoneMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.network.chat.Component;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = EnchantStoneMod.MOD_ID, value = Dist.CLIENT)
public final class ClientEvents {
    private static final int BUTTON_W = 46;
    private static final int BUTTON_H = 18;

    private ClientEvents() {}

    /** Adds a "은행" button to the left of the inventory. */
    @SubscribeEvent
    public static void onInit(ScreenEvent.Init.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen inventory)) return;
        // left of the inventory panel, near the top
        int x = inventory.getGuiLeft() - BUTTON_W - 6;
        int y = inventory.getGuiTop() + 8;
        event.addListener(Button.builder(Component.literal("은행"),
                        b -> Minecraft.getInstance().setScreen(new BankScreen(inventory)))
                .bounds(x, y, BUTTON_W, BUTTON_H)
                .build());
    }

    /** Shows the balance to the left of the inventory. */
    @SubscribeEvent
    public static void onRender(ScreenEvent.Render.Post event) {
        if (!(event.getScreen() instanceof InventoryScreen inventory)) return;
        Font font = Minecraft.getInstance().font;
        String text = "보유 금액: " + ClientBalance.format(ClientBalance.get()) + "원";
        // right-aligned against the inventory's left edge, just below the button
        int x = inventory.getGuiLeft() - 6 - font.width(text);
        event.getGuiGraphics().drawString(font, text, x, inventory.getGuiTop() + 32, 0x9FE8FF, true);
    }
}
