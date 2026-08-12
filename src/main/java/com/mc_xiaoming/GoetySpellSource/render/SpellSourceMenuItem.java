package com.mc_xiaoming.GoetySpellSource.render;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.client.gui.radial.DrawingContext;
import com.Polarice3.Goety.client.gui.radial.GenericRadialMenu;
import com.Polarice3.Goety.client.gui.radial.RadialMenuItem;
import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.mc_xiaoming.GoetySpellSource.api.ISpellProvider;
import com.mc_xiaoming.GoetySpellSource.api.ISpellSourceRenderer;
import com.mc_xiaoming.GoetySpellSource.api.SpellSourceManager;
import com.mc_xiaoming.GoetySpellSource.network.CSelectSpellSourcePacket;
import com.mc_xiaoming.GoetySpellSource.network.SpellSourceNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public class SpellSourceMenuItem extends RadialMenuItem {

    private final ItemStack sourceItem;
    private final Item focusItem;
    private final String sourceIdentifier;
    private final ISpellSourceRenderer renderer;
    private final ISpellProvider provider;
    private final GenericRadialMenu menuOwner;

    public SpellSourceMenuItem(GenericRadialMenu owner, ItemStack sourceItem,
                               Item focusItem, String sourceIdentifier,
                               ISpellSourceRenderer renderer, ISpellProvider provider) {
        super(owner);
        this.menuOwner = owner;
        this.sourceItem = sourceItem;
        this.focusItem = focusItem;
        this.sourceIdentifier = sourceIdentifier;
        this.renderer = renderer;
        this.provider = provider;
    }

    @Override
    public void draw(DrawingContext context) {
        if (this.sourceItem.isEmpty()) return;

        ISpell spell = getSpell();
        if (spell == null) return;

        int x = (int) context.x();
        int y = (int) context.y();

        boolean isActive = false;
        if (Minecraft.getInstance().player != null) {
            isActive = SpellSourceManager.hasActiveVirtualFocus(Minecraft.getInstance().player)
                    && SpellSourceManager.getActiveVirtualFocus(Minecraft.getInstance().player)
                    .map(f -> f.focusItem == this.focusItem)
                    .orElse(false);
        }

        this.renderer.render(
                context.guiGraphics(),
                x, y,
                this.sourceItem,
                spell,
                this.isHovered(),
                isActive,
                Minecraft.getInstance().getPartialTick()
        );
    }

    @Override
    public void drawTooltips(DrawingContext context) {
        if (this.sourceItem.isEmpty()) return;

        ISpell spell = getSpell();
        if (spell == null) return;

        this.renderer.renderTooltip(
                context.guiGraphics(),
                (int) context.x(),
                (int) context.y(),
                this.sourceItem,
                spell
        );
    }

    @Override
    public boolean onClick() {
        SpellSourceNetwork.CHANNEL.sendToServer(new CSelectSpellSourcePacket(
                this.sourceIdentifier,
                this.focusItem
        ));
        if (this.menuOwner != null) {
            this.menuOwner.close();
        }
        return true;
    }

    private ISpell getSpell() {
        if (this.focusItem instanceof MagicFocus magicFocus) {
            return magicFocus.getSpell();
        }
        return null;
    }
}
