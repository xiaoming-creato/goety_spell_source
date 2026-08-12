package com.mc_xiaoming.GoetySpellSource.render.render_class;

import com.Polarice3.Goety.api.magic.ISpell;
import com.mc_xiaoming.GoetySpellSource.api.ISpellSourceRenderer;
import com.mc_xiaoming.GoetySpellSource.config.SpellSourceConfigData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 默认法术来源渲染器
 * <p>
 * Default Spell Source Renderer
 *
 * @author mc_xiaoming
 */
public class DefaultSpellSourceRenderer implements ISpellSourceRenderer {

    private final SpellSourceConfigData config;

    public DefaultSpellSourceRenderer(SpellSourceConfigData config) {
        this.config = config;
    }

    @Override
    public void render(GuiGraphics gui, int x, int y, ItemStack sourceItem, ISpell spell,
                       boolean isHovered, boolean isActive, float partialTick) {

        Font font = Minecraft.getInstance().font;
        int iconSize = config.iconSize;

        if (isActive) {
            gui.fill(x - 14, y - 14, x + 14, y + 14, 0x33FFD700);
            gui.fill(x - 13, y - 13, x + 13, y + 13, 0x22FFD700);
        }

        if (isHovered) {
            float pulse = 0.6F + 0.4F * (float) Math.sin(System.currentTimeMillis() / 300.0);
            int alpha = (int) (60 * pulse);
            gui.fill(x - 18, y - 18, x + 18, y + 18, (alpha << 24) | config.hoverColor);
        }

        gui.renderFakeItem(sourceItem, x - iconSize / 2, y - iconSize / 2);

        if (isActive) {
            gui.fill(x + 10, y - 10, x + 14, y - 6, 0xFF00FF00);
        }

        String spellName = spell.getSpellType().getName().getString();
        int nameColor = isActive ? config.activeColor : (isHovered ? 0xFFFFFF : config.textColor);

        int textX = x - font.width(spellName) / 2;
        int textY = y + 14;
        gui.drawString(font, spellName, textX, textY, nameColor, true);

        if (config.showSourceName && isHovered) {
            String sourceName = sourceItem.getHoverName().getString();
            int subX = x - font.width(sourceName) / 2;
            int subY = textY + 10;
            gui.drawString(font, Component.literal(sourceName).withStyle(ChatFormatting.GRAY),
                    subX, subY, config.subtitleColor, true);
        }
    }

    @Override
    public void renderTooltip(GuiGraphics gui, int x, int y, ItemStack sourceItem, ISpell spell) {
        Font font = Minecraft.getInstance().font;
        List<Component> tooltips = new ArrayList<>();

        if (config.showSpellType) {
            tooltips.add(Component.literal(spell.getSpellType().getName().getString()));
        }

        gui.renderTooltip(font, tooltips, java.util.Optional.empty(), x, y);
    }
}