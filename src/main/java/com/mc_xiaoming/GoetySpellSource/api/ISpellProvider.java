package com.mc_xiaoming.GoetySpellSource.api;

import com.Polarice3.Goety.api.magic.ISpell;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.List;


/**
 * 特殊法术源接口
 * 实现此接口的物品可以在聚晶轮盘中提供法术
 * <p>
 * Spell Provider Interface
 * Items implementing this interface can provide spells in the focus wheel
 *
 * @author mc_xiaoming
 */
public interface ISpellProvider {


    /**
     * 获取该物品提供的所有聚晶
     * 每个聚晶对应一个法术
     * <p>
     * Get all focus items provided by this item
     * Each focus corresponds to one spell
     *
     * @param stack 物品堆叠 / ItemStack
     * @return 聚晶列表 / List of focus items
     */
    List<Item> getProvidedFocusItems(ItemStack stack);

    /**
     * 获取当前激活的聚晶
     * 默认返回列表中的第一个
     * <p>
     * Get the currently active focus
     * Default returns the first item in the list
     *
     * @param stack 物品堆叠 / ItemStack
     * @return 当前激活的聚晶 / Active focus item
     */
    default Item getActiveFocusItem(ItemStack stack) {
        List<Item> items = getProvidedFocusItems(stack);
        return items.isEmpty() ? null : items.get(0);
    }

    /**
     * 该物品是否可用作法术来源
     * 例如：检查耐久度、是否损坏等
     * <p>
     * Check if this item is available as a spell source
     * For example: check durability, broken status, etc.
     *
     * @param stack 物品堆叠 / ItemStack
     * @return true 可用 / available, false 不可用 / unavailable
     */
    default boolean isSpellSourceAvailable(ItemStack stack) {
        return !stack.isEmpty();
    }


    /**
     * 获取法术在轮盘中显示的名称
     * 可覆盖以自定义显示名称
     * <p>
     * Get the display name of the spell in the wheel
     * Override to customize the display name
     *
     * @param stack 物品堆叠 / ItemStack
     * @param spell 法术实例 / Spell instance
     * @return 显示名称 / Display name
     */
    default Component getSpellDisplayName(ItemStack stack, ISpell spell) {
        return spell.getSpellType().getName();
    }

    /**
     * 获取法术在轮盘中显示的颜色
     * 返回十六进制颜色值
     * <p>
     * Get the display color of the spell in the wheel
     * Returns hex color value
     *
     * @param stack 物品堆叠 / ItemStack
     * @param spell 法术实例 / Spell instance
     * @return 颜色值 (0xRRGGBB) / Color value (0xRRGGBB)
     */
    default int getSpellColor(ItemStack stack, ISpell spell) {
        return 0xFFFFFF;
    }

    /**
     * 是否在轮盘中显示来源物品名称
     * <p>
     * Whether to show the source item name in the wheel
     *
     * @param stack 物品堆叠 / ItemStack
     * @return true 显示 / show, false 隐藏 / hide
     */
    default boolean showSourceNameInWheel(ItemStack stack) {
        return true;
    }

    /**
     * 获取自定义渲染器
     * 返回 null 则使用默认渲染器
     * <p>
     * Get custom renderer
     * Return null to use default renderer
     *
     * @param stack 物品堆叠 / ItemStack
     * @return 自定义渲染器 / Custom renderer
     */
    default ISpellSourceRenderer getCustomRenderer(ItemStack stack) {
        return null;
    }
}
