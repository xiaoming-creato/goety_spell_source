package com.mc_xiaoming.GoetySpellSource.utils;

import com.mc_xiaoming.GoetySpellSource.api.ISpellProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * 法术来源物品查找工具
 * <p>
 * Spell Source Item Finder
 *
 * @author mc_xiaoming
 */
public final class SpellSourceItemFinder {

    private SpellSourceItemFinder() {}


    /**
     * 在玩家身上查找所有 ISpellProvider 物品
     * <p>
     * Find all ISpellProvider items on player
     *
     * @param player 玩家 / Player
     * @return 物品列表 / Item list
     */
    public static List<ItemStack> findAllSpellProviders(Player player) {
        List<ItemStack> items = new ArrayList<>();
        if (player == null) return items;

        items.add(player.getMainHandItem());
        items.add(player.getOffhandItem());
        for (net.minecraft.world.entity.EquipmentSlot slot :
                net.minecraft.world.entity.EquipmentSlot.values()) {
            if (slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.ARMOR) {
                items.add(player.getItemBySlot(slot));
            }
        }
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            handler.getCurios().values().forEach(stacksHandler -> {
                for (int i = 0; i < stacksHandler.getSlots(); i++) {
                    items.add(stacksHandler.getStacks().getStackInSlot(i));
                }
            });
        });

        return items.stream()
                .filter(s -> s.getItem() instanceof ISpellProvider)
                .toList();
    }

    /**
     * 查找第一个匹配的 ISpellProvider 物品
     * <p>
     * Find first matching ISpellProvider item
     *
     * @param player 玩家 / Player
     * @param filter 过滤条件 / Filter
     * @return 物品 / ItemStack (nullable)
     */
    @Nullable
    public static ItemStack findFirst(Player player, Predicate<ItemStack> filter) {
        for (ItemStack stack : findAllSpellProviders(player)) {
            if (filter.test(stack)) return stack;
        }
        return ItemStack.EMPTY;
    }

    /**
     * 在玩家身上查找指定法术类型的来源
     * <p>
     * Find source with specific spell type on player
     *
     * @param player    玩家 / Player
     * @param spellType 法术类型 / Spell type
     * @return 物品 / ItemStack (nullable)
     */
    @Nullable
    public static ItemStack findBySpellType(Player player, String spellType) {
        for (ItemStack stack : findAllSpellProviders(player)) {
            ISpellProvider provider = (ISpellProvider) stack.getItem();
            List<Item> focuses = provider.getProvidedFocusItems(stack);
            for (Item focus : focuses) {
                if (focus instanceof com.Polarice3.Goety.common.items.magic.MagicFocus mf) {
                    if (mf.getSpell() != null &&
                            mf.getSpell().getSpellType().getBaseName().equals(spellType)) {
                        return stack;
                    }
                }
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * 在玩家身上查找提供指定聚晶的来源
     * <p>
     * Find source that provides specific focus on player
     *
     * @param player    玩家 / Player
     * @param focusItem 聚晶物品 / Focus item
     * @return 来源物品 / Source item (nullable)
     */
    @Nullable
    public static ItemStack findByFocus(Player player, Item focusItem) {
        for (ItemStack stack : findAllSpellProviders(player)) {
            ISpellProvider provider = (ISpellProvider) stack.getItem();
            if (provider.getProvidedFocusItems(stack).contains(focusItem)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * 获取玩家当前装备的法术来源
     * <p>
     * Get currently equipped spell source of player
     *
     * @param player 玩家 / Player
     * @return 物品 / ItemStack (nullable)
     */
    @Nullable
    public static ItemStack getEquippedSource(Player player) {
        if (player.getMainHandItem().getItem() instanceof ISpellProvider) {
            return player.getMainHandItem();
        }
        if (player.getOffhandItem().getItem() instanceof ISpellProvider) {
            return player.getOffhandItem();
        }
        return findFirst(player, s -> true);
    }
}
