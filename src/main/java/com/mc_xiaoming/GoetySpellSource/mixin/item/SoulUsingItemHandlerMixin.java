package com.mc_xiaoming.GoetySpellSource.mixin.item;

import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.mc_xiaoming.GoetySpellSource.api.SpellSourceManager;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.ItemStackHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Overwrite;

@Mixin(SoulUsingItemHandler.class)
public abstract class SoulUsingItemHandlerMixin extends ItemStackHandler {

    /**
     * @reason 覆盖无参版本，转发到有参版本
     * @author mc_xiaoming
     */
    @Overwrite
    public ItemStack extractItem() {
        return this.extractItem(0, 1, false);
    }

    /**
     * @author mc_xiaoming
     */
    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        ItemStack stackInSlot = super.getStackInSlot(slot);

        if (stackInSlot.isEmpty()) {
            return ItemStack.EMPTY;
        }

        if (SpellSourceManager.isLockedFocus(stackInSlot)) {
            if (simulate) {
                return ItemStack.EMPTY;
            }
            super.setStackInSlot(slot, ItemStack.EMPTY);
            return ItemStack.EMPTY;
        }

        ItemStack result = stackInSlot.copy();
        if (!simulate) {
            super.setStackInSlot(slot, ItemStack.EMPTY);
        }
        return result;
    }
}
