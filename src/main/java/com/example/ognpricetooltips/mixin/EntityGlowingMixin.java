package com.example.ognpricetooltips.mixin;

import com.example.ognpricetooltips.ModConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityGlowingMixin {

    @Inject(method = "isGlowing", at = @At("HEAD"), cancellable = true)
    private void onIsGlowing(CallbackInfoReturnable<Boolean> cir) {
        if (!ModConfig.INSTANCE.enableGlowingRemover) return;
        
        if (!((Object) this instanceof PlayerEntity)) return;

        MinecraftClient client = MinecraftClient.getInstance();
        PlayerEntity player = (PlayerEntity) (Object) this;

        if (ModConfig.INSTANCE.enablePersonalGlowing && client.player == player) {
            return;
        }

        if (ModConfig.INSTANCE.disableGlowingThroughWalls) {
            if (client.player != null && !client.player.canSee(player)) {
                cir.setReturnValue(false);
            }
            return;
        }

        cir.setReturnValue(false);
    }
}