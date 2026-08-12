package com.mc_xiaoming.GoetySpellSource.api;

import com.Polarice3.Goety.api.magic.ISpell;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;

/**
 * 法术来源渲染器接口
 * 用于自定义聚晶轮盘中法术来源的渲染方式
 * <p>
 * Spell Source Renderer Interface
 * Used to customize how spell sources are rendered in the focus wheel
 *
 * @author mc_xiaoming
 */
public interface ISpellSourceRenderer {

    /**
     * 渲染法术来源
     * <p>
     * Render the spell source
     *
     * @param gui        GuiGraphics 实例
     * @param x          中心 X 坐标 / Center X
     * @param y          中心 Y 坐标 / Center Y
     * @param sourceItem 来源物品 / Source item
     * @param spell      法术实例 / Spell instance
     * @param isHovered  是否悬浮 / Is hovered
     * @param isActive   是否激活 / Is active
     * @param partialTick 渲染插值 / Partial tick
     */
    void render(GuiGraphics gui, int x, int y, ItemStack sourceItem, ISpell spell,
                boolean isHovered, boolean isActive, float partialTick);

    /**
     * 渲染悬浮提示
     * <p>
     * Render tooltips
     *
     * @param gui        GuiGraphics 实例
     * @param x          鼠标 X 坐标 / Mouse X
     * @param y          鼠标 Y 坐标 / Mouse Y
     * @param sourceItem 来源物品 / Source item
     * @param spell      法术实例 / Spell instance
     */
    void renderTooltip(GuiGraphics gui, int x, int y, ItemStack sourceItem, ISpell spell);
}
