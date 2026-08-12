package com.mc_xiaoming.GoetySpellSource.mixin.client;

import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.common.network.client.focus.CSwapFocusTwoPacket;
import com.Polarice3.Goety.utils.WandUtil;
import com.mc_xiaoming.GoetySpellSource.api.SpellSourceManager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CSwapFocusTwoPacket.class)
public class CSwapFocusTwoPacketMixin {

    @Inject(
            method = "swapFocus",
            at = @At("HEAD"),
            remap = false
    )
    private static void beforeSwapFocus(int swapSlot, Player player, CallbackInfo ci) {
        ItemStack wand = WandUtil.findWand(player);
        if (wand.isEmpty()) return;

        SoulUsingItemHandler handler = SoulUsingItemHandler.get(wand);
        ItemStack currentFocus = handler.getSlot();

        if (SpellSourceManager.isLockedFocus(currentFocus)) {
            handler.getContents().set(0, ItemStack.EMPTY);
            SpellSourceManager.clearVirtualFocus(player);
        }
    }
}
