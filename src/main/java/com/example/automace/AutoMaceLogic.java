package com.example.automace;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;

/**
    * Handles tactical inventory searching for the Mace and swapping to the hotbar when appropriate.
 */
public class AutoMaceLogic {

    private static int previousNonMaceSlot = -1;
    private static boolean wasHoldingMace = false;

    public static void evaluateAndSwitch(MinecraftClient client, AutoMaceClient.AutoMode mode) {
        if (client.player == null) return;

        ItemStack currentStack = client.player.getMainHandStack();
        boolean isHoldingMaceNow = currentStack.isOf(Items.MACE);

        // Track previous non-mace slot if we weren't holding mace
        if (!isHoldingMaceNow && client.player.getInventory().selectedSlot >= 0 && client.player.getInventory().selectedSlot < 9) {
            previousNonMaceSlot = client.player.getInventory().selectedSlot;
        }

        boolean shouldHoldMace = false;

        double fallDistance = client.player.fallDistance;
        boolean isFalling = fallDistance > 0.5 && !client.player.isOnGround() && !client.player.isClimbing() && !client.player.isTouchingWater();

        // Check if looking at a living entity within reasonable attack / smash range (e.g. 5 blocks)
        boolean lookingAtEntity = false;
        if (client.crosshairTarget != null && client.crosshairTarget.getType() == HitResult.Type.ENTITY) {
            EntityHitResult entityHit = (EntityHitResult) client.crosshairTarget;
            if (entityHit.getEntity() instanceof LivingEntity && !entityHit.getEntity().isSpectator()) {
                double distance = client.player.distanceTo(entityHit.getEntity());
                if (distance <= 5.5) {
                    lookingAtEntity = true;
                }
            }
        }

        switch (mode) {
            case SMART_FALL:
                // Switch if falling significantly (> 1.2 blocks) and looking at an entity, or if about to hit
                if ((fallDistance > 1.2 && lookingAtEntity) || (isFalling && client.options.attackKey.isPressed() && lookingAtEntity)) {
                    shouldHoldMace = true;
                }
                break;
            case INSTANT_SWITCH:
                // Switch whenever attack key is held or looking at an entity while close/falling
                if (client.options.attackKey.isPressed() || lookingAtEntity) {
                    shouldHoldMace = true;
                }
                break;
            case HIGH_DROP:
                // Only switch for big smash drops (>= 2.5 blocks fall distance)
                if (fallDistance >= 2.5 && lookingAtEntity) {
                    shouldHoldMace = true;
                }
                break;
        }

        if (shouldHoldMace && !isHoldingMaceNow) {
            int maceSlot = findMaceSlot(client);
            if (maceSlot != -1) {
                if (maceSlot < 9) {
                    // Hotbar slot: switch directly
                    client.player.getInventory().selectedSlot = maceSlot;
                } else {
                    // Inventory slot (9-35): swap with current hotbar slot or previous non-mace slot
                    int targetHotbarSlot = (previousNonMaceSlot >= 0 && previousNonMaceSlot < 9) ? previousNonMaceSlot : client.player.getInventory().selectedSlot;
                    // Send interaction / inventory swap packet or controller swap
                    // In Fabric client, interactionManager can swap hotbar with inventory slot using window click
                    client.interactionManager.clickSlot(
                            client.player.playerScreenHandler.syncId,
                            maceSlot < 9 ? maceSlot : (maceSlot >= 36 ? maceSlot - 36 : maceSlot + 27), // map inventory index to container slot
                            targetHotbarSlot,
                            net.minecraft.screen.slot.SlotActionType.SWAP,
                            client.player
                    );
                    client.player.getInventory().selectedSlot = targetHotbarSlot;
                }
            }
        } else if (!shouldHoldMace && isHoldingMaceNow && wasHoldingMace) {
            // Optional: return to previous weapon/tool when no longer falling/attacking
            // To avoid annoying players, we only switch back if configured or if dropping was completed.
            // (We keep it simple: player can manually switch back or we restore previous non-mace slot if fall ended)
            if (client.player.isOnGround() && previousNonMaceSlot >= 0 && previousNonMaceSlot < 9 && !client.options.attackKey.isPressed()) {
                // Return to previous weapon after landing
                // client.player.getInventory().selectedSlot = previousNonMaceSlot;
            }
        }

        wasHoldingMace = isHoldingMaceNow;
    }

    private static int findMaceSlot(MinecraftClient client) {
        if (client.player == null) return -1;
        // Search hotbar first (0-8)
        for (int i = 0; i < 9; i++) {
            if (client.player.getInventory().getStack(i).isOf(Items.MACE)) {
                return i;
            }
        }
        // Search main inventory (9-35)
        for (int i = 9; i < 36; i++) {
            if (client.player.getInventory().getStack(i).isOf(Items.MACE)) {
                return i;
            }
        }
        return -1;
    }
}
