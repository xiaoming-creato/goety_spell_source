package com.mc_xiaoming.GoetySpellSource.utils;

import com.mc_xiaoming.GoetySpellSource.api.ISpellSourceRenderer;
import com.mc_xiaoming.GoetySpellSource.config.SpellSourceConfig;
import com.mc_xiaoming.GoetySpellSource.render.SpellSourceRenderers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * 法术来源客户端工具
 * <p>
 * Spell Source Client Utility
 *
 * @author mc_xiaoming
 */
public final class SpellSourceClientUtil {

    private SpellSourceClientUtil() {}

    /**
     * 获取当前客户端玩家
     * <p>
     * Get current client player
     *
     * @return 玩家 / Player (nullable)
     */
    public static Player getClientPlayer() {
        return Minecraft.getInstance().player;
    }

    /**
     * 获取渲染器
     * <p>
     * Get renderer
     *
     * @param name 渲染器名称 / Renderer name
     * @return 渲染器 / Renderer
     */
    public static ISpellSourceRenderer getRenderer(String name) {
        return SpellSourceRenderers.get(name);
    }

    /**
     * 获取默认渲染器
     * <p>
     * Get default renderer
     *
     * @return 默认渲染器 / Default renderer
     */
    public static ISpellSourceRenderer getDefaultRenderer() {
        return SpellSourceRenderers.getDefault();
    }

    /**
     * 渲染法术来源（便捷方法）
     * <p>
     * Render spell source (convenience method)
     *
     * @param gui        GuiGraphics
     * @param x          中心 X / Center X
     * @param y          中心 Y / Center Y
     * @param sourceItem 来源物品 / Source item
     * @param spell      法术 / Spell
     * @param isHovered  是否悬浮 / Is hovered
     * @param isActive   是否激活 / Is active
     * @param partialTick 渲染插值 / Partial tick
     */
    public static void renderSpellSource(GuiGraphics gui, int x, int y, ItemStack sourceItem,
                                         com.Polarice3.Goety.api.magic.ISpell spell,
                                         boolean isHovered, boolean isActive, float partialTick) {
        ISpellSourceRenderer renderer = SpellSourceRenderers.getDefault();
        renderer.render(gui, x, y, sourceItem, spell, isHovered, isActive, partialTick);
    }

    /**
     * 检查是否应该显示法术来源
     * <p>
     * Check if spell sources should be displayed
     *
     * @return true 应该显示 / should display
     */
    public static boolean shouldDisplaySpellSources() {
        if (Minecraft.getInstance().player == null) return false;
        return SpellSourceConfig.getData().showInWheel;
    }

    /**
     * 计算轮盘中每个选项的角度
     * <p>
     * Calculate angle for each option in the wheel
     *
     * @param index    选项索引 / Option index
     * @param total    总选项数 / Total options
     * @param offset   偏移角度 / Offset angle (radians)
     * @return 角度 (radians) / Angle (radians)
     */
    public static double getWheelAngle(int index, int total, double offset) {
        if (total == 0) return 0;
        return (index / (double) total) * 2 * Math.PI + Math.PI / 4 + offset;
    }
}

