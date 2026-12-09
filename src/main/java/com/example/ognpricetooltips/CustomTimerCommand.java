package com.example.ognpricetooltips;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public class CustomTimerCommand {

    private static final SuggestionProvider<FabricClientCommandSource> TIMER_SUGGESTIONS = (context, builder) -> {
        for (ModConfig.CustomTimer timer : ModConfig.INSTANCE.customTimers) {
            builder.suggest(timer.name);
        }
        return builder.buildFuture();
    };

    public static LiteralArgumentBuilder<FabricClientCommandSource> getCommand() {
        return ClientCommandManager.literal("timer")
            .then(ClientCommandManager.literal("create")
                .then(ClientCommandManager.argument("name", StringArgumentType.string())
                    .then(ClientCommandManager.argument("hours", IntegerArgumentType.integer(0))
                        .then(ClientCommandManager.argument("minutes", IntegerArgumentType.integer(0, 59))
                            .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(0, 59))
                                .executes(context -> createTimer(context.getSource(),
                                    StringArgumentType.getString(context, "name"),
                                    IntegerArgumentType.getInteger(context, "hours"),
                                    IntegerArgumentType.getInteger(context, "minutes"),
                                    IntegerArgumentType.getInteger(context, "seconds")))
                            )
                        )
                    )
                )
            )
            .then(ClientCommandManager.literal("delete")
                .then(ClientCommandManager.argument("name", StringArgumentType.string())
                    .suggests(TIMER_SUGGESTIONS)
                    .executes(context -> deleteTimer(context.getSource(), StringArgumentType.getString(context, "name")))
                )
            )
            .then(ClientCommandManager.literal("retime")
                .then(ClientCommandManager.literal("add")
                    .then(ClientCommandManager.argument("name", StringArgumentType.string())
                        .suggests(TIMER_SUGGESTIONS)
                        .then(ClientCommandManager.argument("hours", IntegerArgumentType.integer(0))
                            .then(ClientCommandManager.argument("minutes", IntegerArgumentType.integer(0, 59))
                                .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(0, 59))
                                    .executes(context -> retimeAdd(context.getSource(),
                                        StringArgumentType.getString(context, "name"),
                                        IntegerArgumentType.getInteger(context, "hours"),
                                        IntegerArgumentType.getInteger(context, "minutes"),
                                        IntegerArgumentType.getInteger(context, "seconds")))
                                )
                            )
                        )
                    )
                )
                .then(ClientCommandManager.literal("reset")
                    .then(ClientCommandManager.argument("name", StringArgumentType.string())
                        .suggests(TIMER_SUGGESTIONS)
                        .then(ClientCommandManager.argument("hours", IntegerArgumentType.integer(0))
                            .then(ClientCommandManager.argument("minutes", IntegerArgumentType.integer(0, 59))
                                .then(ClientCommandManager.argument("seconds", IntegerArgumentType.integer(0, 59))
                                    .executes(context -> retimeReset(context.getSource(),
                                        StringArgumentType.getString(context, "name"),
                                        IntegerArgumentType.getInteger(context, "hours"),
                                        IntegerArgumentType.getInteger(context, "minutes"),
                                        IntegerArgumentType.getInteger(context, "seconds")))
                                )
                            )
                        )
                    )
                )
            )
            .then(ClientCommandManager.literal("restart")
                .then(ClientCommandManager.argument("name", StringArgumentType.string())
                    .suggests(TIMER_SUGGESTIONS)
                    .executes(context -> restartTimer(context.getSource(), StringArgumentType.getString(context, "name")))
                )
            );
    }

    public static ModConfig.CustomTimer spawnNewTimer(String name, long duration) {
        int screenWidth = net.minecraft.client.MinecraftClient.getInstance().getWindow().getScaledWidth();
        int screenHeight = net.minecraft.client.MinecraftClient.getInstance().getWindow().getScaledHeight();
        int halfHeight = screenHeight / 2;

        int newX = screenWidth - 5;
        int newY = screenHeight - 40;
        boolean newRightAligned = true;

        if (!ModConfig.INSTANCE.customTimers.isEmpty()) {
            ModConfig.CustomTimer lastCreated = ModConfig.INSTANCE.customTimers.get(ModConfig.INSTANCE.customTimers.size() - 1);
            boolean isNorthern = lastCreated.y < halfHeight;

            ModConfig.CustomTimer anchor = lastCreated;

            if (isNorthern) {
                for (ModConfig.CustomTimer t : ModConfig.INSTANCE.customTimers) {
                    if (t.y < halfHeight && t.y > anchor.y) {
                        anchor = t;
                    }
                }
                newX = anchor.x;
                newRightAligned = anchor.rightAligned;
                newY = anchor.y + 12;
            } else {
                for (ModConfig.CustomTimer t : ModConfig.INSTANCE.customTimers) {
                    if (t.y >= halfHeight && t.y < anchor.y) {
                        anchor = t;
                    }
                }
                newX = anchor.x;
                newRightAligned = anchor.rightAligned;
                newY = anchor.y - 12;
            }
        }

        ModConfig.CustomTimer newTimer = new ModConfig.CustomTimer(name, duration, newX, newY);
        newTimer.rightAligned = newRightAligned;
        ModConfig.INSTANCE.customTimers.add(newTimer);
        return newTimer;
    }

    private static int createTimer(FabricClientCommandSource source, String name, int h, int m, int s) {
        long duration = (h * 60L * 60L * 1000L) + (m * 60L * 1000L) + (s * 1000L);
        if (duration <= 0) {
            source.sendError(Text.literal("Timer duration must be greater than 0."));
            return 0;
        }

        for (ModConfig.CustomTimer t : ModConfig.INSTANCE.customTimers) {
            if (t.name.equalsIgnoreCase(name)) {
                source.sendError(Text.literal("A timer with this name already exists."));
                return 0;
            }
        }

        spawnNewTimer(name, duration);
        ModConfig.INSTANCE.save();
        
        source.sendFeedback(Text.literal("Created timer '" + name + "' for " + h + "h " + m + "m " + s + "s.").formatted(Formatting.GREEN));
        return 1;
    }

    private static int deleteTimer(FabricClientCommandSource source, String name) {
        boolean removed = ModConfig.INSTANCE.customTimers.removeIf(t -> t.name.equalsIgnoreCase(name));
        if (removed) {
            ModConfig.INSTANCE.save();
            source.sendFeedback(Text.literal("Deleted timer '" + name + "'.").formatted(Formatting.GREEN));
            return 1;
        }
        source.sendError(Text.literal("Timer not found."));
        return 0;
    }

    private static int retimeAdd(FabricClientCommandSource source, String name, int h, int m, int s) {
        for (ModConfig.CustomTimer t : ModConfig.INSTANCE.customTimers) {
            if (t.name.equalsIgnoreCase(name)) {
                long addMs = (h * 60L * 60L * 1000L) + (m * 60L * 1000L) + (s * 1000L);
                t.endTime += addMs;
                t.totalDuration += addMs;
                if (t.endTime > System.currentTimeMillis()) {
                    t.isReady = false;
                }
                ModConfig.INSTANCE.save();
                source.sendFeedback(Text.literal("Added time to timer '" + name + "'.").formatted(Formatting.GREEN));
                return 1;
            }
        }
        source.sendError(Text.literal("Timer not found."));
        return 0;
    }

    private static int retimeReset(FabricClientCommandSource source, String name, int h, int m, int s) {
        for (ModConfig.CustomTimer t : ModConfig.INSTANCE.customTimers) {
            if (t.name.equalsIgnoreCase(name)) {
                long newDuration = (h * 60L * 60L * 1000L) + (m * 60L * 1000L) + (s * 1000L);
                t.totalDuration = newDuration;
                t.endTime = System.currentTimeMillis() + newDuration;
                t.isReady = false;
                ModConfig.INSTANCE.save();
                source.sendFeedback(Text.literal("Reset timer '" + name + "' to " + h + "h " + m + "m " + s + "s.").formatted(Formatting.GREEN));
                return 1;
            }
        }
        source.sendError(Text.literal("Timer not found."));
        return 0;
    }

    private static int restartTimer(FabricClientCommandSource source, String name) {
        for (ModConfig.CustomTimer t : ModConfig.INSTANCE.customTimers) {
            if (t.name.equalsIgnoreCase(name)) {
                t.endTime = System.currentTimeMillis() + t.totalDuration;
                t.isReady = false;
                ModConfig.INSTANCE.save();
                source.sendFeedback(Text.literal("Restarted timer '" + name + "'.").formatted(Formatting.GREEN));
                return 1;
            }
        }
        source.sendError(Text.literal("Timer not found."));
        return 0;
    }

    public static long parseDuration(String input) {
        if (input == null || input.trim().isEmpty()) return 0;
        input = input.trim().toLowerCase();
        try {
            if (input.contains(":")) {
                String[] parts = input.split(":");
                if (parts.length == 2) {
                    return (Long.parseLong(parts[0]) * 60 + Long.parseLong(parts[1])) * 1000L;
                } else if (parts.length == 3) {
                    return (Long.parseLong(parts[0]) * 3600 + Long.parseLong(parts[1]) * 60 + Long.parseLong(parts[2])) * 1000L;
                }
            } else if (input.matches("\\d+")) {
                return Long.parseLong(input) * 1000L;
            } else {
                long total = 0;
                java.util.regex.Matcher m = java.util.regex.Pattern.compile("(\\d+)([hms])").matcher(input);
                while (m.find()) {
                    long val = Long.parseLong(m.group(1));
                    char unit = m.group(2).charAt(0);
                    if (unit == 'h') total += val * 3600 * 1000;
                    else if (unit == 'm') total += val * 60 * 1000;
                    else if (unit == 's') total += val * 1000;
                }
                return total;
            }
        } catch (Exception ignored) {}
        return 0;
    }

    public static String formatDurationForInput(long ms) {
        if (ms <= 0) return "0s";
        long seconds = ms / 1000;
        long hours = seconds / 3600;
        long minutes = (seconds % 3600) / 60;
        long secs = seconds % 60;
        StringBuilder sb = new StringBuilder();
        if (hours > 0) sb.append(hours).append("h ");
        if (minutes > 0) sb.append(minutes).append("m ");
        if (secs > 0) sb.append(secs).append("s");
        return sb.toString().trim();
    }

    
}