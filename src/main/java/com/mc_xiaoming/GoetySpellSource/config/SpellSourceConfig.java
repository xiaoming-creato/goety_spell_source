package com.mc_xiaoming.GoetySpellSource.config;

import com.electronwill.nightconfig.core.file.CommentedFileConfig;
import com.electronwill.nightconfig.core.io.WritingMode;
import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.File;
import java.nio.file.Path;

/**
 * 法术来源配置系统
 * <p>
 * Spell Source Configuration System
 *
 * @author mc_xiaoming
 */
public class SpellSourceConfig {

    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    private static final ForgeConfigSpec SPEC;

    // ==================== 配置项 ====================

    public static final ForgeConfigSpec.BooleanValue ENABLED;
    public static final ForgeConfigSpec.BooleanValue SHOW_IN_WHEEL;
    public static final ForgeConfigSpec.BooleanValue ALLOW_REMOVE_LOCKED_FOCUS;
    public static final ForgeConfigSpec.BooleanValue AUTO_DESTROY_ON_SWITCH;
    public static final ForgeConfigSpec.IntValue ICON_SIZE;
    public static final ForgeConfigSpec.BooleanValue SHOW_SOURCE_NAME;
    public static final ForgeConfigSpec.BooleanValue SHOW_SPELL_TYPE;
    public static final ForgeConfigSpec.IntValue ACTIVE_COLOR;
    public static final ForgeConfigSpec.IntValue HOVER_COLOR;
    public static final ForgeConfigSpec.IntValue TEXT_COLOR;
    public static final ForgeConfigSpec.IntValue SUBTITLE_COLOR;

    static {
        BUILDER.comment(
                "============================================================",
                "  Spell Source API",
                "  法术来源扩展 API 配置文件",
                "============================================================"
        );

        BUILDER.push("general");

        ENABLED = BUILDER
                .comment(
                        " Enable Spell Source feature",
                        " 启用法术来源功能",
                        " Default: true"
                )
                .define("enabled", true);

        SHOW_IN_WHEEL = BUILDER
                .comment(
                        " Show spell sources in the focus wheel",
                        " 在聚晶轮盘中显示法术来源",
                        " Default: true"
                )
                .define("showInWheel", true);

        ALLOW_REMOVE_LOCKED_FOCUS = BUILDER
                .comment(
                        " Allow players to remove locked focus from wand",
                        " 允许玩家从法杖中取出锁定聚晶",
                        " WARNING: Setting to true may allow players to obtain locked focus",
                        " 警告: 设置为 true 可能允许玩家获得锁定聚晶",
                        " Default: false"
                )
                .define("allowRemoveLockedFocus", false);

        AUTO_DESTROY_ON_SWITCH = BUILDER
                .comment(
                        " Auto destroy locked focus when switching spells",
                        " 切换法术时自动销毁锁定聚晶",
                        " Default: true"
                )
                .define("autoDestroyOnSwitch", true);

        BUILDER.pop();

        BUILDER.push("rendering");

        ICON_SIZE = BUILDER
                .comment(
                        " Icon size of spell sources in the wheel",
                        " 聚晶轮盘中法术来源的图标大小",
                        " Default: 16"
                )
                .defineInRange("iconSize", 16, 8, 32);

        SHOW_SOURCE_NAME = BUILDER
                .comment(
                        " Show source item name under the spell name",
                        " 在法术名称下方显示来源物品名称",
                        " Default: true"
                )
                .define("showSourceName", true);

        SHOW_SPELL_TYPE = BUILDER
                .comment(
                        " Show spell type in tooltip",
                        " 在提示框中显示法术类型",
                        " Default: true"
                )
                .define("showSpellType", true);

        ACTIVE_COLOR = BUILDER
                .comment(
                        " Active state color (hex: 0xRRGGBB)",
                        " 激活状态颜色 (十六进制: 0xRRGGBB)",
                        " Default: 0xFFD700 (Gold)"
                )
                .defineInRange("activeColor", 0xFFD700, 0x000000, 0xFFFFFF);

        HOVER_COLOR = BUILDER
                .comment(
                        " Hover state color (hex: 0xRRGGBB)",
                        " 悬浮状态颜色 (十六进制: 0xRRGGBB)",
                        " Default: 0x66AAFF"
                )
                .defineInRange("hoverColor", 0x66AAFF, 0x000000, 0xFFFFFF);

        TEXT_COLOR = BUILDER
                .comment(
                        " Default text color (hex: 0xRRGGBB)",
                        " 默认文字颜色 (十六进制: 0xRRGGBB)",
                        " Default: 0xFFFFFF (White)"
                )
                .defineInRange("textColor", 0xFFFFFF, 0x000000, 0xFFFFFF);

        SUBTITLE_COLOR = BUILDER
                .comment(
                        " Subtitle text color (hex: 0xRRGGBB)",
                        " 副标题文字颜色 (十六进制: 0xRRGGBB)",
                        " Default: 0x888888 (Gray)"
                )
                .defineInRange("subtitleColor", 0x888888, 0x000000, 0xFFFFFF);

        BUILDER.pop();

        SPEC = BUILDER.build();
    }


    private static void loadConfig(ForgeConfigSpec config, String path) {
        final CommentedFileConfig file = CommentedFileConfig.builder(new File(path))
                .sync()
                .autosave()
                .writingMode(WritingMode.REPLACE)
                .build();
        file.load();
        config.setConfig(file);
    }

    public static void load(String modId) {
        ModLoadingContext.get().registerConfig(
                ModConfig.Type.COMMON,
                SpellSourceConfig.SPEC,
                modId + "/" + modId + "-spellsource.toml"
        );

        SpellSourceConfig.loadConfig(
                SpellSourceConfig.SPEC,
                FMLPaths.CONFIGDIR.get().resolve(modId + "/" + modId + "-spellsource.toml").toString()
        );
    }

    /**
     * 获取配置数据
     * <p>
     * Get configuration data
     */
    public static SpellSourceConfigData getData() {
        SpellSourceConfigData data = new SpellSourceConfigData();
        data.enabled = ENABLED.get();
        data.showInWheel = SHOW_IN_WHEEL.get();
        data.allowRemoveLockedFocus = ALLOW_REMOVE_LOCKED_FOCUS.get();
        data.autoDestroyOnSwitch = AUTO_DESTROY_ON_SWITCH.get();
        data.iconSize = ICON_SIZE.get();
        data.showSourceName = SHOW_SOURCE_NAME.get();
        data.showSpellType = SHOW_SPELL_TYPE.get();
        data.activeColor = ACTIVE_COLOR.get();
        data.hoverColor = HOVER_COLOR.get();
        data.textColor = TEXT_COLOR.get();
        data.subtitleColor = SUBTITLE_COLOR.get();
        return data;
    }
}

