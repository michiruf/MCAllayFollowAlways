package de.michiruf.allayfollowalways.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.DoubleArgumentType;
import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.tree.LiteralCommandNode;
import de.michiruf.allayfollowalways.AllayFollowAlwaysMod;
import de.michiruf.allayfollowalways.config.LeashMode;
import de.michiruf.allayfollowalways.config.LogLevel;
import de.michiruf.allayfollowalways.helper.PermissionHelper;
import de.michiruf.allayfollowalways.helper.MessageSender;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.BiFunction;
import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

/**
 * @author Michael Ruf
 * @since 2022-12-03
 */
public class Command {

    private static final Map<String, Supplier<?>> commands = new LinkedHashMap<>();

    public static void registerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        LiteralCommandNode<CommandSourceStack> afaNode = Commands
                .literal("allayfollowalways")
                .requires(PermissionHelper::hasPermission)
                .executes(context -> {
                    MessageSender.send(context, "Usage: /allayfollowalways OPTION [VALUE]");
                    MessageSender.send(context, "Usage: /allayfollowalways options -> list all options");
                    return 1;
                })
                .build();

        registerConfigCommandDouble(afaNode, "rangeFactor",
                AllayFollowAlwaysMod.CONFIG::rangeFactor,
                AllayFollowAlwaysMod.CONFIG::rangeFactor);
        registerConfigCommandFloat(afaNode, "movementSpeedFactor",
                AllayFollowAlwaysMod.CONFIG::movementSpeedFactor,
                AllayFollowAlwaysMod.CONFIG::movementSpeedFactor);
        registerConfigCommandBool(afaNode, "teleportEnabled",
                AllayFollowAlwaysMod.CONFIG::teleportEnabled,
                AllayFollowAlwaysMod.CONFIG::teleportEnabled);
        registerConfigCommandFloat(afaNode, "teleportDistance",
                AllayFollowAlwaysMod.CONFIG::teleportDistance,
                AllayFollowAlwaysMod.CONFIG::teleportDistance);
        registerConfigCommandBool(afaNode, "considerEntityTeleportationCooldown",
                AllayFollowAlwaysMod.CONFIG::considerEntityTeleportationCooldown,
                AllayFollowAlwaysMod.CONFIG::considerEntityTeleportationCooldown);
        registerConfigCommandBool(afaNode, "teleportWhenDancing",
                AllayFollowAlwaysMod.CONFIG::teleportWhenDancing,
                AllayFollowAlwaysMod.CONFIG::teleportWhenDancing);
        registerConfigCommandBool(afaNode, "avoidTeleportingIntoWater",
                AllayFollowAlwaysMod.CONFIG::avoidTeleportingIntoWater,
                AllayFollowAlwaysMod.CONFIG::avoidTeleportingIntoWater);
        registerConfigCommandBool(afaNode, "avoidTeleportingIntoLava",
                AllayFollowAlwaysMod.CONFIG::avoidTeleportingIntoLava,
                AllayFollowAlwaysMod.CONFIG::avoidTeleportingIntoLava);
        registerConfigCommandBool(afaNode, "avoidTeleportingIntoWalls",
                AllayFollowAlwaysMod.CONFIG::avoidTeleportingIntoWalls,
                AllayFollowAlwaysMod.CONFIG::avoidTeleportingIntoWalls);
        registerConfigCommandBool(afaNode, "keepNoteblockInHearingRange",
                AllayFollowAlwaysMod.CONFIG::keepNoteblockInHearingRange,
                AllayFollowAlwaysMod.CONFIG::keepNoteblockInHearingRange);
        registerConfigCommandDouble(afaNode, "noteblockHearingRange",
                AllayFollowAlwaysMod.CONFIG::noteblockHearingRange,
                AllayFollowAlwaysMod.CONFIG::noteblockHearingRange);
        registerConfigCommandEnum(afaNode, "playerLeashMode", LeashMode.class,
                AllayFollowAlwaysMod.CONFIG::playerLeashMode,
                AllayFollowAlwaysMod.CONFIG::playerLeashMode);
        registerConfigCommandEnum(afaNode, "generalLeashMode", LeashMode.class,
                AllayFollowAlwaysMod.CONFIG::generalLeashMode,
                AllayFollowAlwaysMod.CONFIG::generalLeashMode);
        registerConfigCommandDouble(afaNode, "leashSlowDownDistanceStart",
                AllayFollowAlwaysMod.CONFIG::leashSlowDownDistanceStart,
                AllayFollowAlwaysMod.CONFIG::leashSlowDownDistanceStart);
        registerConfigCommandDouble(afaNode, "leashSlowDownDistanceEnd",
                AllayFollowAlwaysMod.CONFIG::leashSlowDownDistanceEnd,
                AllayFollowAlwaysMod.CONFIG::leashSlowDownDistanceEnd);
        registerConfigCommandFloat(afaNode, "leashSlowDownDegree",
                AllayFollowAlwaysMod.CONFIG::leashSlowDownDegree,
                AllayFollowAlwaysMod.CONFIG::leashSlowDownDegree);
        registerConfigCommandEnum(afaNode, "logMod", LogLevel.class,
                AllayFollowAlwaysMod.CONFIG::logMod,
                AllayFollowAlwaysMod.CONFIG::logMod);
        registerConfigCommandEnum(afaNode, "logTeleport", LogLevel.class,
                AllayFollowAlwaysMod.CONFIG::logTeleport,
                AllayFollowAlwaysMod.CONFIG::logTeleport);
        registerConfigCommandEnum(afaNode, "logLeash", LogLevel.class,
                AllayFollowAlwaysMod.CONFIG::logLeash,
                AllayFollowAlwaysMod.CONFIG::logLeash);
        registerConfigOptionsCommand(afaNode);
        dispatcher.getRoot().addChild(afaNode);
    }

    private static void registerConfigOptionsCommand(LiteralCommandNode<CommandSourceStack> node) {
        node.addChild(Commands
                .literal("options")
                .executes(context -> {
                    MessageSender.send(context, "OPTIONS FOR ALLAY FOLLOW ALWAYS");
                    MessageSender.send(context, "=============================");
                    commands.forEach((s, supplier) -> MessageSender.send(context, s + " -> " + supplier.get()));
                    return 1;
                })
                .build());
    }

    private static void registerConfigCommandBool(LiteralCommandNode<CommandSourceStack> node, String name, Supplier<Boolean> getter, Consumer<Boolean> setter) {
        commands.put(name + " [bool]", getter);
        registerConfigCommand(node, name, getter, setter, BoolArgumentType.bool(), BoolArgumentType::getBool);
    }

    private static void registerConfigCommandInt(LiteralCommandNode<CommandSourceStack> node, String name, Supplier<Integer> getter, Consumer<Integer> setter) {
        commands.put(name + " [int]", getter);
        registerConfigCommand(node, name, getter, setter, IntegerArgumentType.integer(), IntegerArgumentType::getInteger);
    }

    private static void registerConfigCommandFloat(LiteralCommandNode<CommandSourceStack> node, String name, Supplier<Float> getter, Consumer<Float> setter) {
        commands.put(name + " [float]", getter);
        registerConfigCommand(node, name, getter, setter, FloatArgumentType.floatArg(), FloatArgumentType::getFloat);
    }

    private static void registerConfigCommandDouble(LiteralCommandNode<CommandSourceStack> node, String name, Supplier<Double> getter, Consumer<Double> setter) {
        commands.put(name + " [double]", getter);
        registerConfigCommand(node, name, getter, setter, DoubleArgumentType.doubleArg(), DoubleArgumentType::getDouble);
    }

    private static <T extends Enum<T>> void registerConfigCommandEnum(LiteralCommandNode<CommandSourceStack> node, String name, Class<T> clazz, Supplier<T> getter, Consumer<T> setter) {
        commands.put(name + " [enum " + clazz.getSimpleName() + "]", getter);
        EnumSubCommand.createAndRegister(node, name, getter, setter, clazz);
    }

    private static <T> void registerConfigCommand(LiteralCommandNode<CommandSourceStack> node, String name, Supplier<T> getter, Consumer<T> setter, ArgumentType<T> type, BiFunction<CommandContext<CommandSourceStack>, String, T> valueExtractor) {
        node.addChild(Commands
                .literal(name)
                .executes(context -> {
                    MessageSender.send(context, name + " is currently set to " + getter.get());
                    return 1;
                })
                .then(Commands.argument(name, type)
                        .executes(context -> {
                            setter.accept(valueExtractor.apply(context, name));
                            MessageSender.send(context, name + " was set to " + getter.get());
                            return 1;
                        }))
                .build());
    }
}
