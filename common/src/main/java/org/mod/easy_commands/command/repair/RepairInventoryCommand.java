package org.mod.easy_commands.command.repair;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

public class RepairInventoryCommand implements Command<CommandSourceStack> {

    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        ServerPlayer player = context.getSource().getPlayer();
        try {
            ServerPlayer target = EntityArgument.getPlayer(context, "target");
            if (target != null) player = target;
        } catch (IllegalArgumentException | CommandSyntaxException _) {}
        boolean repaired = false;
        if (player != null) {
            for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
                ItemStack stack = player.getInventory().getItem(i);
                if (stack.isDamageableItem()) {
                    stack.setDamageValue(0);
                    repaired = true;
                }
            }
            if (!repaired) {
                context.getSource().sendFailure(Component.literal("You have no items that can be repaired or damaged."));
            }
            ServerLevel world = player.level();
            world.playSound(null, player.position().x(), player.position().y(), player.position().z(), SoundEvents.ANVIL_USE, SoundSource.PLAYERS, 1.0F, 1.0F);
        }
        return Command.SINGLE_SUCCESS;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("repairinventory")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS))
                .executes(new RepairInventoryCommand())
                .then(Commands.argument("target", EntityArgument.player())
                        .executes(new RepairInventoryCommand())));
    }
}
