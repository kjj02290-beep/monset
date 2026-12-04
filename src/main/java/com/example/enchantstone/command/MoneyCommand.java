package com.example.enchantstone.command;

import com.example.enchantstone.EnchantStoneMod;
import com.example.enchantstone.currency.Currency;
import com.example.enchantstone.net.Net;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.LongArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * /money set <player> <amount>   - set a balance
 * /money give <player> <amount>  - add to a balance
 * /money take <player> <amount>  - subtract from a balance (fails if not enough)
 * /money check <player>          - show a balance
 *
 * <player> can be a name, @p (nearest player), @a (everyone), etc.
 * Requires permission level 2 (operators).
 */
@Mod.EventBusSubscriber(modid = EnchantStoneMod.MOD_ID)
public final class MoneyCommand {
    private static final int OP_LEVEL = 2;

    private MoneyCommand() {}

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        register(event.getDispatcher());
    }

    private static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("money")
                .requires(source -> source.hasPermission(OP_LEVEL))
                .then(Commands.literal("set")
                        .then(Commands.argument("target", EntityArgument.player())
                                .then(Commands.argument("amount", LongArgumentType.longArg(0))
                                        .executes(ctx -> set(ctx)))))
                .then(Commands.literal("give")
                        .then(Commands.argument("target", EntityArgument.player())
                                .then(Commands.argument("amount", LongArgumentType.longArg(1))
                                        .executes(ctx -> give(ctx)))))
                .then(Commands.literal("take")
                        .then(Commands.argument("target", EntityArgument.player())
                                .then(Commands.argument("amount", LongArgumentType.longArg(1))
                                        .executes(ctx -> take(ctx)))))
                .then(Commands.literal("check")
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> check(ctx)))));
    }

    private static int set(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
        long amount = LongArgumentType.getLong(ctx, "amount");
        Currency.setBalance(target, amount);
        Net.sendBalance(target);
        report(ctx, target, "잔액을 " + format(amount) + "원으로 설정했습니다.");
        return 1;
    }

    private static int give(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
        long amount = LongArgumentType.getLong(ctx, "amount");
        Currency.deposit(target, amount);
        Net.sendBalance(target);
        report(ctx, target, format(amount) + "원을 지급했습니다. (잔액 " + format(Currency.getBalance(target)) + "원)");
        return 1;
    }

    private static int take(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
        long amount = LongArgumentType.getLong(ctx, "amount");
        if (Currency.getBalance(target) < amount) {
            ctx.getSource().sendFailure(Component.literal(
                    target.getName().getString() + "의 잔액이 부족합니다. (잔액 " + format(Currency.getBalance(target)) + "원)"));
            return 0;
        }
        Currency.setBalance(target, Currency.getBalance(target) - amount);
        Net.sendBalance(target);
        report(ctx, target, format(amount) + "원을 차감했습니다. (잔액 " + format(Currency.getBalance(target)) + "원)");
        return 1;
    }

    private static int check(CommandContext<CommandSourceStack> ctx) throws CommandSyntaxException {
        ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
        report(ctx, target, "잔액: " + format(Currency.getBalance(target)) + "원");
        return 1;
    }

    private static void report(CommandContext<CommandSourceStack> ctx, ServerPlayer target, String text) {
        String message = target.getName().getString() + ": " + text;
        ctx.getSource().sendSuccess(() -> Component.literal(message), true);
    }

    private static String format(long amount) {
        return String.format("%,d", amount);
    }
}
