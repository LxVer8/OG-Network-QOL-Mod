package com.example.ognpricetooltips.mixin;

import me.shedaniel.clothconfig2.gui.ClothConfigScreen;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClothConfigScreen.class)
public abstract class ClothConfigScreenMixin extends Screen {

    protected ClothConfigScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "renderBackground", at = @At("TAIL"))
    private void addDarkOverlay(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
        context.fill(0, 0, this.width, this.height, 0xAA000000); 
    }
}