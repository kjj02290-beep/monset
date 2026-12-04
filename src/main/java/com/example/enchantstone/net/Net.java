package com.example.enchantstone.net;

import com.example.enchantstone.EnchantStoneMod;
import com.example.enchantstone.client.ClientBalance;
import com.example.enchantstone.currency.Currency;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

public final class Net {
    private static final String PROTOCOL = "1";

    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(EnchantStoneMod.MOD_ID, "main"),
            () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private Net() {}

    public static void register() {
        CHANNEL.registerMessage(0, BalancePacket.class,
                BalancePacket::encode, BalancePacket::decode, BalancePacket::handle);
        CHANNEL.registerMessage(1, WithdrawPacket.class,
                WithdrawPacket::encode, WithdrawPacket::decode, WithdrawPacket::handle,
                java.util.Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    public static void sendBalance(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new BalancePacket(Currency.getBalance(player)));
    }

    /** Server -> client: current balance. */
    public static final class BalancePacket {
        final long balance;

        BalancePacket(long balance) { this.balance = balance; }

        static void encode(BalancePacket msg, FriendlyByteBuf buf) { buf.writeLong(msg.balance); }

        static BalancePacket decode(FriendlyByteBuf buf) { return new BalancePacket(buf.readLong()); }

        static void handle(BalancePacket msg, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context context = ctx.get();
            context.enqueueWork(() -> ClientBalance.set(msg.balance));
            context.setPacketHandled(true);
        }
    }

    /** Client -> server: withdraw this many won. */
    public static final class WithdrawPacket {
        final long amount;

        public WithdrawPacket(long amount) { this.amount = amount; }

        static void encode(WithdrawPacket msg, FriendlyByteBuf buf) { buf.writeLong(msg.amount); }

        static WithdrawPacket decode(FriendlyByteBuf buf) { return new WithdrawPacket(buf.readLong()); }

        static void handle(WithdrawPacket msg, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context context = ctx.get();
            context.enqueueWork(() -> {
                ServerPlayer player = context.getSender();
                if (player != null) Currency.withdraw(player, msg.amount);
            });
            context.setPacketHandled(true);
        }
    }
}
