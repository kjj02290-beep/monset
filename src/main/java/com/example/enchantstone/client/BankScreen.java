package com.example.enchantstone.client;

import com.example.enchantstone.net.Net;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class BankScreen extends Screen {
    private final Screen parent;
    private EditBox amountBox;
    private Component message = Component.empty();

    public BankScreen(Screen parent) {
        super(Component.literal("은행"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int cx = width / 2;
        int cy = height / 2;

        amountBox = new EditBox(font, cx - 70, cy - 20, 140, 20, Component.literal("금액"));
        amountBox.setMaxLength(9);
        amountBox.setFilter(s -> s.isEmpty() || s.chars().allMatch(Character::isDigit));
        addRenderableWidget(amountBox);

        // Each quick button ADDS its amount, so 500 clicked 3 times = 1500.
        int[] presets = {500, 1000, 5000, 10000};
        for (int i = 0; i < presets.length; i++) {
            int value = presets[i];
            addRenderableWidget(Button.builder(Component.literal("+" + ClientBalance.format(value)),
                            b -> amountBox.setValue(String.valueOf(currentAmount() + value)))
                    .bounds(cx - 125 + i * 50, cy + 8, 46, 18).build());
        }
        addRenderableWidget(Button.builder(Component.literal("전액"),
                        b -> amountBox.setValue(String.valueOf(ClientBalance.get())))
                .bounds(cx - 125 + 4 * 50, cy + 8, 46, 18).build());
        addRenderableWidget(Button.builder(Component.literal("지우기"),
                        b -> amountBox.setValue(""))
                .bounds(cx - 125 + 5 * 50, cy + 8, 46, 18).build());

        addRenderableWidget(Button.builder(Component.literal("인출"), b -> withdraw())
                .bounds(cx - 50, cy + 36, 100, 20).build());
        addRenderableWidget(Button.builder(Component.literal("닫기"), b -> onClose())
                .bounds(cx - 50, cy + 62, 100, 20).build());
    }

    private long currentAmount() {
        String text = amountBox.getValue();
        if (text.isEmpty()) return 0;
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    /** Withdraws the typed amount. The amount stays in the box so you can press again for another withdrawal. */
    private void withdraw() {
        long amount = currentAmount();
        if (amount <= 0 || amount % 500 != 0) {
            message = Component.literal("500원 단위로 입력해 주세요.");
        } else if (amount > ClientBalance.get()) {
            message = Component.literal("잔액이 부족합니다.");
        } else {
            Net.CHANNEL.sendToServer(new Net.WithdrawPacket(amount));
            message = Component.literal("인출했습니다. (입력 금액은 그대로 유지)");
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        renderBackground(g);
        super.render(g, mouseX, mouseY, partialTick);
        int cx = width / 2;
        int cy = height / 2;
        g.drawCenteredString(font, title, cx, cy - 70, 0xFFFFFF);
        g.drawCenteredString(font, "보유 금액: " + ClientBalance.format(ClientBalance.get()) + "원", cx, cy - 55, 0x9FE8FF);
        g.drawCenteredString(font, "인출할 금액 (500원 단위)", cx, cy - 35, 0xAAAAAA);
        g.drawCenteredString(font, message, cx, cy + 88, 0xFF8080);
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
