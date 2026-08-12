package com.mc_xiaoming.GoetySpellSource.render.render_class;

import com.Polarice3.Goety.api.magic.ISpell;
import com.mc_xiaoming.GoetySpellSource.api.ISpellSourceRenderer;
import com.mc_xiaoming.GoetySpellSource.config.SpellSourceConfigData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

public class GlowSpellSourceRenderer implements ISpellSourceRenderer {
    private final SpellSourceConfigData config;

    public GlowSpellSourceRenderer(SpellSourceConfigData config) {
        this.config = config;
    }

    @Override
    public void render(GuiGraphics gui, int x, int y, ItemStack sourceItem, ISpell spell,
                       boolean isHovered, boolean isActive, float partialTick) {

        Font font = Minecraft.getInstance().font;

        float pulse = 0.7F + 0.3F * (float) Math.sin((System.currentTimeMillis() + x + y * 31) / 400.0);

        if (isActive) {
            int alpha = (int) (120 * pulse);
            gui.fill(x - 20, y - 20, x + 20, y + 20, (alpha << 24) | config.activeColor);
        }

        if (isHovered) {
            int alpha = (int) (80 * pulse);
            gui.fill(x - 22, y - 22, x + 22, y + 22, (alpha << 24) | config.hoverColor);
        }

        gui.renderFakeItem(sourceItem, x - 8, y - 8);

        String name = spell.getSpellType().getName().getString();
        int color = isActive ? config.activeColor : (isHovered ? 0xFFFFFF : config.textColor);

        int textX = x - font.width(name) / 2;
        int textY = y + 16;
        gui.drawString(font, name, textX + 1, textY + 1, 0x000000, false);
        gui.drawString(font, name, textX, textY, color, true);
    }

    @Override
    public void renderTooltip(GuiGraphics gui, int x, int y, ItemStack sourceItem, ISpell spell) {
        new DefaultSpellSourceRenderer(config).renderTooltip(gui, x, y, sourceItem, spell);
    }
}
