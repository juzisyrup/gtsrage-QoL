package com.aimc.gtsrage.command;

import com.aimc.gtsrage.config.RageConfig;
import com.aimc.gtsrage.rage.RageManager;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import net.mcreator.gts.entity.GtsEntity;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;

public final class RageCommand {
    private RageCommand() {
    }

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.m_82127_("gtsrage")
                .requires(src -> src.m_6761_(2))
                .then(Commands.m_82127_("get")
                        .then(Commands.m_82129_("target", EntityArgument.m_91449_())
                                .executes(ctx -> {
                                    Entity entity = EntityArgument.m_91452_(ctx, "target");
                                    if (!(entity instanceof GtsEntity giantess)) {
                                        ctx.getSource().m_81352_(Component.m_237113_("Target is not a giantess."));
                                        return 0;
                                    }
                                    double rage = RageManager.getRage(giantess);
                                    double max = RageConfig.MAX_RAGE.get();
                                    ctx.getSource().m_288197_(() -> Component.m_237113_(
                                            String.format("Rage of %s (%s): %.1f / %.1f",
                                                    entity.m_7755_().getString(),
                                                    giantess.definition().id(),
                                                    rage, max)), false);
                                    return 1;
                                })))
                .then(Commands.m_82127_("set")
                        .then(Commands.m_82129_("target", EntityArgument.m_91449_())
                                .then(Commands.m_82129_("value", DoubleArgumentType.doubleArg(0.0))
                                        .executes(ctx -> {
                                            Entity entity = EntityArgument.m_91452_(ctx, "target");
                                            if (!(entity instanceof GtsEntity giantess)) {
                                                ctx.getSource().m_81352_(Component.m_237113_("Target is not a giantess."));
                                                return 0;
                                            }
                                            double val = DoubleArgumentType.getDouble(ctx, "value");
                                            RageManager.setRage(giantess, val);
                                            double actual = RageManager.getRage(giantess);
                                            ctx.getSource().m_288197_(() -> Component.m_237113_(
                                                    String.format("Set rage of %s to %.1f",
                                                            entity.m_7755_().getString(), actual)), true);
                                            return 1;
                                        }))))
        );
    }
}
