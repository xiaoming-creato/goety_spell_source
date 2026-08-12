package com.mc_xiaoming.GoetySpellSource.render;

import com.mc_xiaoming.GoetySpellSource.api.ISpellSourceRenderer;
import com.mc_xiaoming.GoetySpellSource.config.SpellSourceConfig;
import com.mc_xiaoming.GoetySpellSource.config.SpellSourceConfigData;
import com.mc_xiaoming.GoetySpellSource.render.render_class.CompactSpellSourceRenderer;
import com.mc_xiaoming.GoetySpellSource.render.render_class.DefaultSpellSourceRenderer;
import com.mc_xiaoming.GoetySpellSource.render.render_class.GlowSpellSourceRenderer;

import java.util.HashMap;
import java.util.Map;

/**
 * 法术来源渲染器注册
 * <p>
 * Spell Source Renderer Registry
 *
 * @author mc_xiaoming
 */
public class SpellSourceRenderers {

    private static final Map<String, ISpellSourceRenderer> RENDERERS = new HashMap<>();
    private static SpellSourceConfigData config;

    public static final String DEFAULT = "default";
    public static final String COMPACT = "compact";
    public static final String GLOW = "glow";

    public static void init(SpellSourceConfigData configData) {
        config = configData;
        register(DEFAULT, new DefaultSpellSourceRenderer(config));
        register(COMPACT, new CompactSpellSourceRenderer(config));
        register(GLOW, new GlowSpellSourceRenderer(config));
    }

    public static void register(String name, ISpellSourceRenderer renderer) {
        RENDERERS.put(name, renderer);
    }

    public static ISpellSourceRenderer get(String name) {
        if (config == null) {
            config = SpellSourceConfig.getData();
            init(config);
        }
        return RENDERERS.getOrDefault(name, RENDERERS.get(DEFAULT));
    }

    public static ISpellSourceRenderer getDefault() {
        return RENDERERS.get(DEFAULT);
    }
}
