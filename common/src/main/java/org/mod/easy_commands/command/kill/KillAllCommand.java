package org.mod.easy_commands.command.kill;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.BooleanArgument;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;

public class KillAllCommand implements Command<CommandSourceStack> {

    @Override
    public int run(CommandContext<CommandSourceStack> context) throws com.mojang.brigadier.exceptions.CommandSyntaxException {
        CommandSourceStack source = context.getSource();
        boolean shouldAlsoKillPlayers = false;
        try {
            shouldAlsoKillPlayers = BooleanArgument.getBool(context, "shouldAlsoKillPlayers");
        } catch (IllegalArgumentException _) {} // optional
        if (shouldAlsoKillPlayers) {
            source.getServer().getCommands().performPrefixedCommand(source, "kill @e");
        } else {
            source.getServer().getCommands().performPrefixedCommand(source, "kill @e[type=!player]");
        }
        return Command.SINGLE_SUCCESS;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("killall")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_ADMINS))
                    .executes(new KillAllCommand())
                .then(Commands.argument("shouldAlsoKillPlayers", BooleanArgument.bool())
                    .executes(new KillAllCommand())));
    }
}
