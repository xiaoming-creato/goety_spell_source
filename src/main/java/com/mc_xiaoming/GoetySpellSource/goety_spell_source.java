package com.mc_xiaoming.GoetySpellSource;


import com.mc_xiaoming.GoetySpellSource.config.SpellSourceConfig;
import com.mc_xiaoming.GoetySpellSource.network.SpellSourceNetwork;
import com.mc_xiaoming.GoetySpellSource.render.SpellSourceRenderers;
import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(goety_spell_source.MODID)
public class goety_spell_source {
    public static final String MODID = "goety_spell_source";
    public static final Logger LOGGER = LogUtils.getLogger();

    public goety_spell_source() {

        SpellSourceConfig.load(MODID);
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        SpellSourceNetwork.register();

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> {
            LOGGER.info("Spell Source API initialized with {} renderers",
                    SpellSourceRenderers.class.getDeclaredFields().length);
        });

        FMLJavaModLoadingContext.get().getModEventBus().register(this);


    }

    public static ResourceLocation location(String path) {
        return new ResourceLocation(MODID, path);
    }



}
