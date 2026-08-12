package com.mc_xiaoming.GoetySpellSource.api;

import com.Polarice3.Goety.common.items.handler.SoulUsingItemHandler;
import com.Polarice3.Goety.utils.WandUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import javax.annotation.Nullable;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 法术来源核心管理器
 * <p>
 * Spell Source Core Manager
 *
 * @author mc_xiaoming
 */
public class SpellSourceManager {


    /** 锁定聚晶的 NBT 标记 / Locked focus NBT tag */
    public static final String LOCKED_TAG = "SpellSourceLocked";

    /** 来源标识的 NBT 标记 / Source identifier NBT tag */
    public static final String SOURCE_ID_TAG = "SpellSourceId";

    /** 来源物品的 NBT 标记 / Source item NBT tag */
    public static final String SOURCE_ITEM_TAG = "SpellSourceItem";


    /** 玩家当前激活的虚拟聚晶映射 / Player active virtual focus map */
    private static final Map<UUID, ActiveVirtualFocus> ACTIVE_SPELLS = new ConcurrentHashMap<>();


    /**
     * 扫描玩家身上所有可用的法术来源
     * <p>
     * Scan all available spell sources on the player
     *
     * @param player 玩家 / Player
     * @return 法术来源列表 / List of spell sources
     */
    public static List<SpellSource> scanSpellSources(Player player) {
        List<SpellSource> sources = new ArrayList<>();
        if (player == null) return sources;

        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            for (Map.Entry<String, ICurioStacksHandler> entry : handler.getCurios().entrySet()) {
                String slotId = entry.getKey();
                ICurioStacksHandler stacksHandler = entry.getValue();
                IItemHandler stacks = stacksHandler.getStacks();
                for (int i = 0; i < stacks.getSlots(); i++) {
                    ItemStack stack = stacks.getStackInSlot(i);
                    if (stack.getItem() instanceof ISpellProvider provider) {
                        if (provider.isSpellSourceAvailable(stack)) {
                            List<Item> focusItems = provider.getProvidedFocusItems(stack);
                            if (!focusItems.isEmpty()) {
                                sources.add(new SpellSource(
                                        SpellSourceType.CURIOS,
                                        stack,
                                        slotId + ":" + i,
                                        focusItems,
                                        provider
                                ));
                            }
                        }
                    }
                }
            }
        });

        scanHand(player, player.getMainHandItem(), SpellSourceType.MAIN_HAND, "mainhand", sources);

        scanHand(player, player.getOffhandItem(), SpellSourceType.OFF_HAND, "offhand", sources);

        for (net.minecraft.world.entity.EquipmentSlot slot : net.minecraft.world.entity.EquipmentSlot.values()) {
            if (slot.getType() == net.minecraft.world.entity.EquipmentSlot.Type.ARMOR) {
                ItemStack stack = player.getItemBySlot(slot);
                scanHand(player, stack, SpellSourceType.ARMOR, slot.getName(), sources);
            }
        }

        return sources;
    }

    private static void scanHand(Player player, ItemStack stack, SpellSourceType type,
                                 String slotId, List<SpellSource> sources) {
        if (stack.getItem() instanceof ISpellProvider provider) {
            if (provider.isSpellSourceAvailable(stack)) {
                List<Item> focusItems = provider.getProvidedFocusItems(stack);
                if (!focusItems.isEmpty()) {
                    sources.add(new SpellSource(
                            type,
                            stack,
                            slotId,
                            focusItems,
                            provider
                    ));
                }
            }
        }
    }


    /**
     * 从法术来源选择一个法术
     * <p>
     * Select a spell from a spell source
     *
     * @param player         玩家 / Player
     * @param sourceIdentifier 来源标识 / Source identifier
     * @param focusItem      聚晶物品 / Focus item
     * @return 是否成功 / Whether successful
     */
    public static boolean selectSpellSource(ServerPlayer player, String sourceIdentifier, Item focusItem) {
        if (player == null || focusItem == null) return false;

        ItemStack wand = WandUtil.findWand(player);
        if (wand.isEmpty()) return false;

        SpellSource source = findSourceByIdentifier(player, sourceIdentifier);
        if (source == null) return false;
        if (!source.focusItems.contains(focusItem)) return false;

        SoulUsingItemHandler wandHandler = SoulUsingItemHandler.get(wand);
        ItemStack currentFocus = wandHandler.getSlot();

        if (!currentFocus.isEmpty()) {
            if (isLockedFocus(currentFocus)) {
                wandHandler.getContents().set(0, ItemStack.EMPTY);
            } else {
                ItemStack extracted = wandHandler.extractItem();
                if (!extracted.isEmpty()) {
                    if (!player.getInventory().add(extracted)) {
                        player.drop(extracted, false);
                    }
                }
            }
        }

        ItemStack focusStack = new ItemStack(focusItem);
        CompoundTag tag = focusStack.getOrCreateTag();
        tag.putBoolean(LOCKED_TAG, true);
        tag.putString(SOURCE_ID_TAG, sourceIdentifier);
        tag.put(SOURCE_ITEM_TAG, source.sourceItem.save(new CompoundTag()));

        wandHandler.insertItem(focusStack);

        ACTIVE_SPELLS.put(player.getUUID(), new ActiveVirtualFocus(
                focusItem,
                source.sourceItem.copy(),
                source.sourceIdentifier
        ));

        return true;
    }


    /**
     * 检查物品是否是被锁定的聚晶
     * <p>
     * Check if the item is a locked focus
     *
     * @param stack 物品堆叠 / ItemStack
     * @return true 是锁定聚晶 / is locked focus
     */
    public static boolean isLockedFocus(ItemStack stack) {
        if (stack.isEmpty()) return false;
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(LOCKED_TAG);
    }

    /**
     * 检查玩家当前是否有激活的锁定聚晶
     * <p>
     * Check if the player has an active locked focus
     *
     * @param player 玩家 / Player
     * @return true 有 / has active
     */
    public static boolean hasActiveVirtualFocus(Player player) {
        return ACTIVE_SPELLS.containsKey(player.getUUID());
    }

    /**
     * 获取玩家当前激活的特殊法术源聚晶信息
     * <p>
     * Get the player's currently active special spell focus info
     *
     * @param player 玩家 / Player
     * @return 虚拟聚晶信息 / Special spell focus info
     */
    public static Optional<ActiveVirtualFocus> getActiveVirtualFocus(Player player) {
        return Optional.ofNullable(ACTIVE_SPELLS.get(player.getUUID()));
    }

    /**
     * 清除玩家的特殊法术源聚晶
     * <p>
     * Clear the player's special spell focus
     *
     * @param player 玩家 / Player
     */
    public static void clearVirtualFocus(Player player) {
        if (player == null) return;

        ItemStack wand = WandUtil.findWand(player);
        if (!wand.isEmpty()) {
            SoulUsingItemHandler handler = SoulUsingItemHandler.get(wand);
            ItemStack current = handler.getSlot();
            if (isLockedFocus(current)) {
                handler.getContents().set(0, ItemStack.EMPTY);
            }
        }

        ACTIVE_SPELLS.remove(player.getUUID());
    }


    @Nullable
    private static SpellSource findSourceByIdentifier(Player player, String identifier) {
        for (SpellSource source : scanSpellSources(player)) {
            if (source.sourceIdentifier.equals(identifier)) {
                return source;
            }
        }
        return null;
    }


    /**
     * 法术来源数据类
     * <p>
     * Spell Source Data Class
     */
    public static class SpellSource {
        public final SpellSourceType sourceType;
        public final ItemStack sourceItem;
        public final String sourceIdentifier;
        public final List<Item> focusItems;
        public final ISpellProvider provider;

        public SpellSource(SpellSourceType sourceType, ItemStack sourceItem,
                           String sourceIdentifier, List<Item> focusItems,
                           ISpellProvider provider) {
            this.sourceType = sourceType;
            this.sourceItem = sourceItem;
            this.sourceIdentifier = sourceIdentifier;
            this.focusItems = focusItems;
            this.provider = provider;
        }

        /**
         * 获取当前激活的聚晶
         * <p>
         * Get the currently active focus
         */
        public Item getActiveFocus() {
            return provider.getActiveFocusItem(sourceItem);
        }
    }

    /**
     * 激活的虚拟聚晶数据
     * <p>
     * Active Virtual Focus Data
     */
    public static class ActiveVirtualFocus {
        public final Item focusItem;
        public final ItemStack sourceItem;
        public final String sourceIdentifier;

        public ActiveVirtualFocus(Item focusItem, ItemStack sourceItem, String sourceIdentifier) {
            this.focusItem = focusItem;
            this.sourceItem = sourceItem;
            this.sourceIdentifier = sourceIdentifier;
        }
    }

    /**
     * 法术来源类型枚举
     * <p>
     * Spell Source Type Enum
     */
    public enum SpellSourceType {
        CURIOS("curios"),
        MAIN_HAND("mainhand"),
        OFF_HAND("offhand"),
        ARMOR("armor");

        public final String name;

        SpellSourceType(String name) {
            this.name = name;
        }

        public static SpellSourceType fromName(String name) {
            for (SpellSourceType type : values()) {
                if (type.name.equals(name)) {
                    return type;
                }
            }
            return null;
        }
    }
}
