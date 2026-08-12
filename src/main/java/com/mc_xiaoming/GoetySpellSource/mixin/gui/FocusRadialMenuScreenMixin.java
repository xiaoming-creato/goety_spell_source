package com.mc_xiaoming.GoetySpellSource.mixin.gui;

import com.Polarice3.Goety.client.gui.radial.GenericRadialMenu;
import com.Polarice3.Goety.client.gui.screen.inventory.FocusRadialMenuScreen;
import com.mc_xiaoming.GoetySpellSource.render.SpellSourceHelper;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FocusRadialMenuScreen.class)
public class FocusRadialMenuScreenMixin {

    @Shadow(remap = false)
    private GenericRadialMenu menu;

    @Shadow
    private boolean needsRecheckStacks;

    @Unique
    private boolean spellsource$hasAddedSources = false;

    @Inject(
            method = "render",
            at = @At("HEAD"),
            remap = true
    )
    private void afterSuperRender(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick,
                                  CallbackInfo ci) {
        if (!this.needsRecheckStacks && !spellsource$hasAddedSources) {
            SpellSourceHelper.addSpellSources(this.menu);
            this.spellsource$hasAddedSources = true;
        }

        if (this.needsRecheckStacks) {
            this.spellsource$hasAddedSources = false;
        }
    }
}
