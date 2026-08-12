package com.mc_xiaoming.GoetySpellSource.render;

import com.Polarice3.Goety.api.magic.ISpell;
import com.Polarice3.Goety.client.gui.radial.GenericRadialMenu;
import com.Polarice3.Goety.common.items.magic.MagicFocus;
import com.mc_xiaoming.GoetySpellSource.api.ISpellSourceRenderer;
import com.mc_xiaoming.GoetySpellSource.api.SpellSourceManager;
import com.mc_xiaoming.GoetySpellSource.config.SpellSourceConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;

import java.util.List;

/**
 * 法术来源渲染辅助类
 * <p>
 * Spell Source Render Helper
 *
 * @author mc_xiaoming
 */
public class SpellSourceHelper {

    /**
     * 向聚晶轮盘添加法术来源选项
     * <p>
     * Add spell source options to the focus wheel
     *
     * @param menu 轮盘菜单 / Radial menu
     */
    public static void addSpellSources(GenericRadialMenu menu) {
        Player player = Minecraft.getInstance().player;
        if (player == null) return;

        if (!SpellSourceConfig.getData().showInWheel) {
            return;
        }

        List<SpellSourceManager.SpellSource> sources = SpellSourceManager.scanSpellSources(player);

        for (SpellSourceManager.SpellSource source : sources) {
            for (Item focusItem : source.focusItems) {
                if (!(focusItem instanceof MagicFocus)) continue;

                ISpellSourceRenderer renderer = source.provider.getCustomRenderer(source.sourceItem);
                if (renderer == null) {
                    renderer = SpellSourceRenderers.getDefault();
                }

                SpellSourceMenuItem item = new SpellSourceMenuItem(
                        menu,
                        source.sourceItem,
                        focusItem,
                        source.sourceIdentifier,
                        renderer,
                        source.provider
                );
                item.setVisible(true);
                menu.add(item);
            }
        }
    }

    /**
     * 获取法术实例
     * <p>
     * Get spell instance
     */
    public static ISpell getSpellFromFocus(Item focusItem) {
        if (focusItem instanceof MagicFocus magicFocus) {
            return magicFocus.getSpell();
        }
        return null;
    }
}
