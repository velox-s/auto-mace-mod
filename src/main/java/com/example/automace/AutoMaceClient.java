package com.example.automace;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * AutoMaceClient: Initializes client keybindings and registers tick listeners.
 */
public class AutoMaceClient implements ClientModInitializer {
    public static final String MOD_ID = "automace";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static KeyBinding toggleKeyBinding;
    private static KeyBinding modeKeyBinding;

    private static boolean enabled = true;
    private static AutoMode currentMode = AutoMode.SMART_FALL;

    public enum AutoMode {
        SMART_FALL("Smart Fall (Switch when falling > 1.5 blocks & target in range)"),
        INSTANT_SWITCH("Instant Switch (Always hold Mace when attacking)"),
        HIGH_DROP("High Drop Only (Only switch when fall distance >= 3.0 blocks)");

        private final String description;
        AutoMode(String description) {
            this.description = description;
        }
        public String getDescription() {
            return description;
        }
    }

    @Override
    public void onInitializeClient() {
        LOGGER.info("Auto Mace client initializing...");

        // Register Keybindings
        toggleKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.automace.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.automace"
        ));

        modeKeyBinding = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.automace.mode",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                "category.automace"
        ));

        // Register Tick Event for Auto Mace logic
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) {
                return;
            }

            // Handle toggle key press
            while (toggleKeyBinding.wasPressed()) {
                enabled = !enabled;
                client.player.sendMessage(
                        net.minecraft.text.Text.literal("§6[AutoMace] §fAuto Mace is now " + (enabled ? "§aENABLED" : "§cDISABLED")),
                        true
                );
            }

            // Handle mode switch key press
            while (modeKeyBinding.wasPressed()) {
                AutoMode[] modes = AutoMode.values();
                int nextOrdinal = (currentMode.ordinal() + 1) % modes.length;
                currentMode = modes[nextOrdinal];
                client.player.sendMessage(
                        net.minecraft.text.Text.literal("§6[AutoMace] §fMode: §e" + currentMode.name() + " §7(" + currentMode.getDescription() + ")"),
                        false
                );
            }

            // If enabled, run the auto-mace tactical slot check
            if (enabled) {
                AutoMaceLogic.evaluateAndSwitch(client, currentMode);
            }
        });
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static AutoMode getCurrentMode() {
        return currentMode;
    }
}
