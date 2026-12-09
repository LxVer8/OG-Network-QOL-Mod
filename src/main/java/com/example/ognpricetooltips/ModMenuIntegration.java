package com.example.ognpricetooltips;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import me.shedaniel.clothconfig2.gui.ClothConfigScreen;
import me.shedaniel.clothconfig2.gui.entries.BooleanListEntry;
import me.shedaniel.clothconfig2.impl.builders.SubCategoryBuilder;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.text.Style;

public class ModMenuIntegration implements ModMenuApi {

    private static Text[] wrap(String tooltip) {
        return MinecraftClient.getInstance().textRenderer.getTextHandler()
                .wrapLines(tooltip, 220, Style.EMPTY).stream()
                .map(line -> (Text) Text.literal(line.getString()))
                .toArray(Text[]::new);
    }

    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return ModMenuIntegration::getConfigScreen;
    }

    public static Screen getConfigScreen(Screen parent) {
        ModConfig config = ModConfig.INSTANCE;

        ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Text.literal("OG-Network QOL"));

        ConfigEntryBuilder eb = builder.entryBuilder();
        ConfigCategory general = builder.getOrCreateCategory(Text.literal("General"));

        general.addEntry(eb.startStrField(Text.literal("Open Menu Combo"), config.menuKey)
                .setDefaultValue("Y+U")
                .setSaveConsumer(newValue -> config.menuKey = newValue)
                .setTooltip(
                    wrap("The keys used to open this menu. Use + for combinations (for example, Y+U). Type 'NONE' to disable the keybind.")
                )
                .build());

        general.addEntry(eb.startKeyCodeField(
                        Text.literal("HUD Editor Key"),
                        InputUtil.fromTranslationKey(KeybindHandler.openHudEditorKey.getBoundKeyTranslationKey()))
                .setDefaultValue(KeybindHandler.openHudEditorKey.getDefaultKey())
                .setKeySaveConsumer(newKey -> {
                KeybindHandler.openHudEditorKey.setBoundKey(newKey);
                KeyBinding.updateKeysByCode();
                MinecraftClient.getInstance().options.write();
                })
                .setTooltip(wrap("The key used to open the HUD editor. Click the field, then press the key you want. Default: H."))
                .build());

        SubCategoryBuilder prices = eb.startSubCategory(Text.literal("Prices & Values"))
                .setExpanded(false);

        prices.add(toggle(eb, "Enable Vanilla Price Tooltips", config.enablePriceTooltips, false,
                "Shows the 'buy' and 'sell' prices at the bottom of the tooltip for items available on /shop, and items that you can sell in /sell.",
                v -> config.enablePriceTooltips = v));

        prices.add(toggle(eb, "Enable OakHaven Price Tooltips", config.enableOakHavenPrices, false,
                "Shows the 'sell' price at the bottom of the tooltip for items from OakHaven.",
                v -> config.enableOakHavenPrices = v));

        prices.add(toggle(eb, "Enable Vanilla Inventory Value", config.enableInventoryValue, false,
                "Displays the total 'sell' value of all vanilla items in your inventory and open container. This applies only to items available on /shop, and items that you can sell in /sell. You can hover over the numbers to see a list of the most expensive items from that inventory.",
                v -> config.enableInventoryValue = v));

        prices.add(toggle(eb, "Enable OakHaven Inventory Value", config.enableOakHavenInventoryValue, false,
                "Displays the total 'sell' value of all OakHaven items in your inventory and open container. You can hover over the numbers to see a list of the most expensive items from that inventory.",
                v -> config.enableOakHavenInventoryValue = v));

        prices.add(toggle(eb, "Enable Vanilla Shulker Box Value", config.enableShulkerTooltip, false,
                "Adds a 'Total Value' number to the tooltip of Shulker Boxes, and it calculates the combined sell price of all vanilla items inside it. This applies only to items available on /shop, and items that you can sell in /sell.",
                v -> config.enableShulkerTooltip = v));

        prices.add(toggle(eb, "Enable OakHaven Shulker Box Value", config.enableOakHavenShulkerValue, false,
                "Adds a 'Total Value' number to the tooltip of Shulker Boxes, and it calculates the combined sell price of all OakHaven items inside it.",
                v -> config.enableOakHavenShulkerValue = v));

        prices.add(toggle(eb, "Enable Ignore Renamed and Custom Items", config.enableItemNameCheck, false,
                "Skips items that have a different displayed name to their item ID. This applies to player-renamed items and server-renamed items. Items from OakHaven don't count towards this feature. To disable them, turn off OakHaven Price Tooltips",
                v -> config.enableItemNameCheck = v));

        prices.add(toggle(eb, "Enable Theoretical Sell Price", config.enableTheoreticalSellPrice, true,
                "Shows the 'sell' price for items that can't be sold in /sell as they are, but could be turned into something that can be sold (for example a Diamond Block uncrafted into Diamonds).",
                v -> config.enableTheoreticalSellPrice = v));

        general.addEntry(prices.build());

        SubCategoryBuilder runes = eb.startSubCategory(Text.literal("Runes"))
                .setExpanded(false);

        runes.add(toggle(eb, "Enable Rune Level Visualizer", config.enableRuneLevelVisualizer, false,
                "Adds a dot to all Runes to indicate their level based on the possible max level of the Rune (green dot = max level // orange dot = a level bellow max // red dot = two or more levels bellow max).",
                v -> config.enableRuneLevelVisualizer = v));

        runes.add(toggle(eb, "Enable Rune Type Visualizer", config.enableRuneTypeVisualizer, false,
                "Changes the texture of paper items used for Runes based on its kind (Rare, Legendary, Celestial, Omni, Astral)",
                v -> config.enableRuneTypeVisualizer = v));

        runes.add(toggle(eb, "Enable Rune Success Visualizer", config.enableRuneSuccessVisualizer, false,
                "Displays the success percentage on the bottom side of all Runes as a line; the longer the line, the more success rate.",
                v -> config.enableRuneSuccessVisualizer = v));

        general.addEntry(runes.build());

        SubCategoryBuilder enchants = eb.startSubCategory(Text.literal("Enchantments"))
                .setExpanded(false);

        enchants.add(toggle(eb, "Enable Enchantment Color Fix", config.enableEnchantmentColorFix, false,
                "Colors the names of enchantments based on their Rune type.",
                v -> config.enableEnchantmentColorFix = v));

        enchants.add(toggle(eb, "Enable Enhancer Enchantment Indicator", config.enableOverMaxIndicator, false,
                "Adds a '+' at the beginning of an enchantment if its level exceeds the maximum possible level for that Rune. A '+' is added for evert extra level. (Sharpness 10 becomes ++Sharpness 10).",
                v -> config.enableOverMaxIndicator = v));

        enchants.add(toggle(eb, "Enable Overcapped Enchantment Fix", config.enableHighLevelEnchantFix, false,
                "Fixes the broken text on enchantments that go above the vanilla maximum level (e.g. 'Smite enchantment.level.11' becomes 'Smite XI').",
                v -> config.enableHighLevelEnchantFix = v));

        enchants.add(toggle(eb, "Enable Convert Roman Numerals", config.enableRomanToArabicFix,
                "Converts the roman numerals on enchantments into arabic numerals (e.g. 'Sharpness VIII' becomes 'Sharpness 8').",
                v -> config.enableRomanToArabicFix = v));

        general.addEntry(enchants.build());

        SubCategoryBuilder chat = eb.startSubCategory(Text.literal("Chat"))
                .setExpanded(false);

        chat.add(toggle(eb, "Enable Chat Message Color Remover", config.enableChatMessageColorRemover, false,
                "Recolors any message in chat to be plain white.",
                v -> config.enableChatMessageColorRemover = v));

        chat.add(toggle(eb, "Enable Chat Name Color Remover", config.enableChatNameColorRemover, false,
                "Recolors names to appear white.",
                v -> config.enableChatNameColorRemover = v));

        chat.add(toggle(eb, "Enable Chat Rank Remover", config.enableChatRankRemover, false,
                "Removes all ranks from chat.",
                v -> config.enableChatRankRemover = v));

        chat.add(toggle(eb, "Enable Chat Tag Remover", config.enableChatTagRemover, false,
                "Removes all tags from chat.",
                v -> config.enableChatTagRemover = v));

        chat.add(toggle(eb, "Enable Real Name Display", config.enableRealNameDisplay, false,
                "Removes the custom names that players can set in chat, displaying their actual name instead.",
                v -> config.enableRealNameDisplay = v));

        general.addEntry(chat.build());

        SubCategoryBuilder announcements = eb.startSubCategory(Text.literal("Server Messages"))
                .setExpanded(false);

        announcements.add(toggle(eb, "Hide 'PvP Disabled' Message", config.hidePvpDisabledMessage, false,
                "Hides the 'PvP is disabled in this world!' message that appears when you hit a player.",
                v -> config.hidePvpDisabledMessage = v));

        announcements.add(toggle(eb, "Hide 'Rules and ToS' Join Message", config.hideRulesMessage, false,
                "Hides the message reminding you to follow the server rules and terms of service when you join.",
                v -> config.hideRulesMessage = v));

        for (AnnouncementFilter.Announcement announcement : AnnouncementFilter.ANNOUNCEMENTS) {
            announcements.add(toggle(eb, "Hide " + announcement.label(), announcement.isHidden(), false,
                    "Hides the automatic '" + announcement.label() + "' announcement that the server sends in chat. Turn this off to see it again.",
                    announcement::setHidden));
        }

        SubCategoryBuilder visuals = eb.startSubCategory(Text.literal("Visuals"))
                .setExpanded(false);

        visuals.add(toggle(eb, "Disable Glowing Effect", config.enableGlowingRemover, false,
                "Hides the glowing outline from all players, making them appear as if they don't have the glowing effect.",
                v -> config.enableGlowingRemover = v));

        visuals.add(toggle(eb, "Enable Personal Glowing", config.enablePersonalGlowing, false,
                "Keeps your own glowing effect active, while the rest of the players don't have it. (Requires 'Remove Glowing Effect' to be ON)",
                v -> config.enablePersonalGlowing = v));

        visuals.add(toggle(eb, "Disable Glowing Through Walls", config.disableGlowingThroughWalls, false,
                "Makes glowing still visible, but not when through walls or players. (Requires 'Remove Glowing Effect' to be ON)",
                v -> config.disableGlowingThroughWalls = v));

        general.addEntry(visuals.build());

        general.addEntry(announcements.build());

        builder.setSavingRunnable(config::save);

        builder.setDoesConfirmSave(false);
        builder.setAfterInitConsumer(screen -> {
            addSeparateSaveButton(screen);
            addEditHudButton(screen);
        });

        SubCategoryBuilder hudFolder = eb.startSubCategory(Text.literal("HUD"))
                .setExpanded(false);

        for (HudElements.Entry entry : HudElements.ALL) {
            if (!entry.name().equals("Custom Time Tracker")) {
                hudFolder.add(toggle(eb, "Enable " + entry.name(), entry.get(), entry.tooltip(), entry::set));
            }
        }

        hudFolder.add(eb.startEnumSelector(Text.literal("Quest Tracker Style"), ModConfig.QuestStyle.class, config.questStyle)
                .setDefaultValue(ModConfig.QuestStyle.COMPACT)
                .setTooltip(wrap("Select the visual style of the OakHaven and Daily Quest Trackers."))
                .setSaveConsumer(newValue -> config.questStyle = newValue)
                .build());

        hudFolder.add(toggle(eb, "Enable Custom Time Tracker", config.enableCustomTimers, true,
                "Allows you to create custom countdown timers on your screen using '/qol timer'.",
                v -> config.enableCustomTimers = v));

        if (config.customTimers != null && !config.customTimers.isEmpty()) {
            SubCategoryBuilder customTimersFolder = eb.startSubCategory(Text.literal("Active Custom Timers"))
                    .setExpanded(true); 

            for (ModConfig.CustomTimer timer : config.customTimers) {
                SubCategoryBuilder tFolder = eb.startSubCategory(Text.literal(timer.name))
                        .setExpanded(false);

                boolean isVisible = timer.visible == null || timer.visible;
                
                tFolder.add(toggle(eb, "Show Timer", isVisible, true,
                        "Turn this timer on or off. If turned off, the timer will keep counting down in the background, but won't show on your screen.",
                        v -> timer.visible = v));

                tFolder.add(toggle(eb, "Auto Restart", timer.autoRestart, false,
                        "If enabled, the timer will automatically restart after reaching 0.",
                        v -> timer.autoRestart = v));

                tFolder.add(eb.startStrField(Text.literal("Restart Cooldown"), CustomTimerCommand.formatDurationForInput(timer.autoRestartDelay))
                        .setDefaultValue("0s")
                        .setTooltip(wrap("How long to wait after reaching 0 before restarting. Accepts plain seconds ('120'), short-hand ('5m', '1h 30m'), or HH:MM:SS ('01:30:00')."))
                        .setSaveConsumer(v -> timer.autoRestartDelay = CustomTimerCommand.parseDuration(v))
                        .build());

                tFolder.add(eb.startStrField(Text.literal("Add Time"), "0s")
                        .setDefaultValue("0s")
                        .setTooltip(wrap("Adds time to the CURRENT countdown only (e.g., '5m'). The next time it restarts, it will use its original duration."))
                        .setSaveConsumer(v -> {
                            long ms = CustomTimerCommand.parseDuration(v);
                            if (ms > 0) {
                                timer.endTime += ms;
                                if (timer.endTime > System.currentTimeMillis()) {
                                    timer.isReady = false;
                                }
                            }
                        }).build());

                tFolder.add(eb.startStrField(Text.literal("Set Base Time"), CustomTimerCommand.formatDurationForInput(timer.totalDuration))
                        .setDefaultValue("0s")
                        .setTooltip(wrap("Changes the starting time for FUTURE restarts. Does not affect the current countdown."))
                        .setSaveConsumer(v -> {
                            long ms = CustomTimerCommand.parseDuration(v);
                            if (ms > 0) {
                                timer.totalDuration = ms;
                            }
                        }).build());

                tFolder.add(toggle(eb, "Reset Timer", false, false,
                        "Toggle this ON and hit Save to instantly reset the timer back to its base duration.",
                        v -> {
                            if (v) {
                                timer.endTime = System.currentTimeMillis() + timer.totalDuration;
                                timer.isReady = false;
                                timer.readySince = 0;
                            }
                        }));

                tFolder.add(toggle(eb, "Delete Timer", false, false,
                        "Toggle this ON and hit Save to permanently delete this timer.",
                        v -> {
                            if (v) {
                                ModConfig.INSTANCE.customTimers.remove(timer);
                            }
                        }));

                customTimersFolder.add(tFolder.build());
            }

            SubCategoryBuilder createFolder = eb.startSubCategory(Text.literal("Create New Timer"))
                    .setExpanded(false);

            final String[] newName = {""};
            final long[] newDuration = {0};

            createFolder.add(eb.startStrField(Text.literal("Name"), "")
                    .setTooltip(wrap("The name of the new timer (e.g., 'Boss Spawn')."))
                    .setSaveConsumer(v -> newName[0] = v).build());

            createFolder.add(eb.startStrField(Text.literal("Duration"), "0s")
                    .setTooltip(wrap("The starting duration (e.g., '5m', '1h 30m', '120')."))
                    .setSaveConsumer(v -> newDuration[0] = CustomTimerCommand.parseDuration(v)).build());

            createFolder.add(toggle(eb, "Create Timer", false, false,
                    "Toggle ON and hit Save to add the timer. You may need to reopen this menu to see it.",
                    v -> {
                        if (v && !newName[0].isEmpty() && newDuration[0] > 0) {
                            boolean exists = config.customTimers.stream().anyMatch(t -> t.name.equalsIgnoreCase(newName[0]));
                            if (!exists) {
                                CustomTimerCommand.spawnNewTimer(newName[0], newDuration[0]);
                            }
                        }
                    }));

            customTimersFolder.add(createFolder.build());
            hudFolder.add(customTimersFolder.build());
        }

        general.addEntry(hudFolder.build());

        return builder.build();
    }

    private static void addEditHudButton(Screen screen) {
        ButtonWidget editHud = ButtonWidget.builder(Text.literal("Edit HUD Layout"), button ->
                        MinecraftClient.getInstance().setScreen(new HudEditScreen(screen)))
                .dimensions(screen.width - 110, 6, 104, 20)
                .build();

        Screens.getButtons(screen).add(editHud);
    }

    private static void addSeparateSaveButton(Screen screen) {
        List<ClickableWidget> widgets = Screens.getButtons(screen);

        int bottomY = Integer.MIN_VALUE;
        for (ClickableWidget w : widgets) {
            if (w instanceof ButtonWidget) bottomY = Math.max(bottomY, w.getY());
        }

        List<ButtonWidget> footer = new ArrayList<>();
        for (ClickableWidget w : widgets) {
            if (w instanceof ButtonWidget b && b.getY() == bottomY) footer.add(b);
        }
        if (footer.size() != 2) return;

        footer.sort(Comparator.comparingInt(ClickableWidget::getX));
        ButtonWidget cancel = footer.get(0);
        ButtonWidget saveAndQuit = footer.get(1);

        int left = cancel.getX();
        int span = saveAndQuit.getX() + saveAndQuit.getWidth() - left;
        int gap = 4;
        int width = (span - 2 * gap) / 3;

        cancel.setX(left);
        cancel.setWidth(width);
        saveAndQuit.setX(left + 2 * (width + gap));
        saveAndQuit.setWidth(width);

        ButtonWidget save = ButtonWidget.builder(Text.literal("Save"), button -> {
                    if (screen instanceof ClothConfigScreen clothScreen) {
                        clothScreen.saveAll(false);
                        button.setMessage(Text.literal("Saved!"));
                    }
                })
                .dimensions(left + width + gap, bottomY, width, cancel.getHeight())
                .build();

        widgets.add(save);
    }

    private static BooleanListEntry toggle(ConfigEntryBuilder eb, String label, boolean current,
                                           String tooltip, Consumer<Boolean> onSave) {
        return toggle(eb, label, current, true, tooltip, onSave);
    }

    private static BooleanListEntry toggle(ConfigEntryBuilder eb, String label, boolean current,
                                           boolean defaultValue, String tooltip, Consumer<Boolean> onSave) {
        return eb.startBooleanToggle(Text.literal(label), current)
                .setDefaultValue(defaultValue)
                .setTooltip(wrap(tooltip))
                .setSaveConsumer(onSave)
                .build();
    }
}