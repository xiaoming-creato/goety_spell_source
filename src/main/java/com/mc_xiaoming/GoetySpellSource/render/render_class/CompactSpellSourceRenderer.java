package com.mc_xiaoming.GoetySpellSource.render.render_class;

import com.Polarice3.Goety.api.magic.ISpell;
import com.mc_xiaoming.GoetySpellSource.api.ISpellSourceRenderer;
import com.mc_xiaoming.GoetySpellSource.config.SpellSourceConfigData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class CompactSpellSourceRenderer implements ISpellSourceRenderer {

    private final SpellSourceConfigData config;

    public CompactSpellSourceRenderer(SpellSourceConfigData config) {
        this.config = config;
    }

    @Override
    public void render(GuiGraphics gui, int x, int y, ItemStack sourceItem, ISpell spell,
                       boolean isHovered, boolean isActive, float partialTick) {

        Font font = Minecraft.getInstance().font;

        gui.renderFakeItem(sourceItem, x - 10, y - 10);

        String name = spell.getSpellType().getName().getString();
        int color = isActive ? config.activeColor : (isHovered ? 0xFFFFFF : config.textColor);

        int textX = x - font.width(name) / 2;
        int textY = y + 14;
        gui.drawString(font, name, textX, textY, color, true);

        if (isActive) {
            gui.fill(x + 6, y - 6, x + 8, y - 4, 0xFF00FF00);
        }
    }

    @Override
    public void renderTooltip(GuiGraphics gui, int x, int y, ItemStack sourceItem, ISpell spell) {

        Font font = Minecraft.getInstance().font;

        List<Component> tooltips = new ArrayList<>();

        if (config.showSpellType) {
            tooltips.add(Component.literal("类型: ")
                    .append(spell.getSpellType().getName()));
        }

        gui.renderTooltip(font, tooltips, java.util.Optional.empty(), x, y);
    }
}
