package com.example.automace.mixin;

import com.example.automace.AutoMaceClient;
import com.example.automace.AutoMaceLogic;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.entity.Entity;
import net.minecraft.item.Items;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPlayerInteractionManager.class)
public class ClientPlayerInteractionManagerMixin {

    @Inject(method = "attackEntity", at = @At("HEAD"))
    private void onAttackEntity(ClientPlayerEntity player, Entity target, CallbackInfo ci) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (AutoMaceClient.isEnabled() && player != null && client != null) {
            // Ensure mace is equipped right before strike if available in inventory
            if (!player.getMainHandStack().isOf(Items.MACE)) {
                // Quick check / tactical equip
                AutoMaceLogic.evaluateAndSwitch(client, AutoMaceClient.getCurrentMode());
            }
        }
    }
}
