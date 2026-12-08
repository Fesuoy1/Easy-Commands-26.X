package org.mod.easy_commands.command.explosive;

import com.mojang.brigadier.Command;
import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.arguments.BooleanArgument;
import net.minecraft.commands.arguments.FloatArgument;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.commands.suggestions.SuggestLiteralString;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class ExplodeCommand implements Command<CommandSourceStack> {

    @Override
    public int run(CommandContext<CommandSourceStack> context) {
        CommandSourceStack source = context.getSource();
        ServerLevel world = source.getLevel();
        Vec3 pos = Vec3Argument.getVec3(context, "position");
        float explosionPower = FloatArgument.getFloat(context, "explosionPower");
        boolean createFire = false;
        try {
            createFire = BooleanArgument.getBool(context, "createFire");
        } catch (IllegalArgumentException _) {} // optional
        world.explode(null, pos.x(), pos.y(), pos.z(), explosionPower, createFire, Level.ExplosionInteraction.TNT);
        return Command.SINGLE_SUCCESS;
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("explode")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.argument("position", Vec3Argument.vec3())
                .then(Commands.argument("explosionPower", FloatArgument.floatArg(0.1f))
                    .suggests(SuggestLiteralString.suggestLiteral("1", "3", "5", "10"))
                        .executes(new ExplodeCommand())
                    .then(Commands.argument("createFire", BooleanArgument.bool())
                        .executes(new ExplodeCommand())))));
    }
}
