package com.example.automace;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.Items;
import net.minecraft.text.Text;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class AutoMaceClient implements ClientModInitializer {
    public static final Logger LOGGER = LoggerFactory.getLogger("auto_mace_client");
    private static KeyBinding toggleKey;
    private static KeyBinding modeKey;
    private static boolean enabled = true;
    private static SmashMode currentMode = SmashMode.SMART_BOOST;

    public enum SmashMode {
        SMART_BOOST("Smart Wind-Charge/Leap"),
        HIGH_FALL("High Altitude Smash"),
        INSTANT_TARGET("Target Tracker");

        private final String name;
        SmashMode(String name) { this.name = name; }
        public String getName() { return name; }
    }

    @Override
    public void onInitializeClient() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auto_mace.toggle",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_M,
                "category.auto_mace"
        ));

        modeKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.auto_mace.mode",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_N,
                "category.auto_mace"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.world == null) return;

            // Toggle activation
            while (toggleKey.wasPressed()) {
                enabled = !enabled;
                client.player.sendMessage(Text.literal("§6[AutoMace] §fAuto-Smash: " + (enabled ? "§aENABLED" : "§cDISABLED")), true);
            }

            // Cycle mode
            while (modeKey.wasPressed()) {
                currentMode = SmashMode.values()[(currentMode.ordinal() + 1) % SmashMode.values().length];
                client.player.sendMessage(Text.literal("§6[AutoMace] §fMode: §b" + currentMode.getName()), true);
            }

            if (!enabled) return;

            // Check if holding a Mace
            boolean holdingMace = client.player.getMainHandStack().isOf(Items.MACE) ||
                    client.player.getOffHandStack().isOf(Items.MACE);
            if (!holdingMace) return;

            // Check crosshair target
            HitResult hit = client.crosshairTarget;
            if (hit != null && hit.getType() == HitResult.Type.ENTITY) {
                Entity target = ((EntityHitResult) hit).getEntity();
                if (target instanceof LivingEntity && target.isAlive()) {
                    executeAutoSmash(client, (LivingEntity) target);
                }
            }
        });

        LOGGER.info("AutoMace Client initialized with keybindings (M to toggle, N to change mode).");
    }

    private void executeAutoSmash(net.minecraft.client.MinecraftClient client, LivingEntity target) {
        if (client.player == null) return;

        double distanceToTarget = client.player.distanceTo(target);
        double heightDiff = target.getY() - client.player.getY();

        switch (currentMode) {
            case SMART_BOOST:
                // If player is below or close to target and falling downwards or stationary, trigger jump/boost assist
                if (heightDiff > -2.0 && client.player.isOnGround()) {
                    client.player.jump();
                }
                // If dropping onto target at good velocity, orient gaze directly at target
                if (client.player.getVelocity().y < 0 && distanceToTarget < 15.0) {
                    lookAtEntity(client.player, target);
                }
                break;

            case HIGH_FALL:
                // Maximize fall velocity orientation
                if (client.player.fallDistance > 3.0f) {
                    lookAtEntity(client.player, target);
                } else if (client.player.isOnGround() && heightDiff < 5.0) {
                    client.player.jump();
                }
                break;

            case INSTANT_TARGET:
                // Instantly lock rotation to target for maximum precision smash hit
                lookAtEntity(client.player, target);
                if (client.player.isOnGround() && distanceToTarget < 6.0) {
                    client.player.jump();
                }
                break;
        }
    }

    private void lookAtEntity(net.minecraft.client.network.ClientPlayerEntity player, Entity target) {
        double dx = target.getX() - player.getX();
        double dy = (target.getY() + target.getEyeHeight(target.getPose())) - (player.getY() + player.getEyeHeight(player.getPose()));
        double dz = target.getZ() - player.getZ();

        double distXZ = Math.sqrt(dx * dx + dz * dz);

        float yaw = (float) (Math.atan2(dz, dx) * (180 / Math.PI)) - 90.0F;
        float pitch = (float) (-(Math.atan2(dy, distXZ) * (180 / Math.PI)));

        player.setYaw(yaw);
        player.setPitch(pitch);
        player.headYaw = yaw;
        player.bodyYaw = yaw;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    public static SmashMode getCurrentMode() {
        return currentMode;
    }
}
