package com.denys.watcher;

import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.EntityEntryBuilder;

@Mod(modid = WatcherMod.ID, name = "Watcher", version = "1.0", acceptedMinecraftVersions = "[1.12.2]")
@Mod.EventBusSubscriber
public class WatcherMod {
    public static final String ID = "watcher";

    public static final Item SCALPEL = new Item()
            .setRegistryName(ID, "scalpel")
            .setUnlocalizedName("watcher.scalpel")
            .setMaxStackSize(1)
            .setCreativeTab(CreativeTabs.COMBAT);

    public static final SoundEvent BREATH = sound("breath");
    public static final SoundEvent SCREAM = sound("scream");
    public static final SoundEvent WHEELS = sound("wheels");

    public static final SoundEvent JUMPSCARE = sound("jumpscare");

    private static SoundEvent sound(String name) {
        ResourceLocation id = new ResourceLocation(ID, name);
        return new SoundEvent(id).setRegistryName(id);
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> e) {
        e.getRegistry().register(SCALPEL);
    }

    @SubscribeEvent
    public static void sounds(RegistryEvent.Register<SoundEvent> e) {
        e.getRegistry().registerAll(BREATH, SCREAM, WHEELS, JUMPSCARE);
    }

    @SubscribeEvent
    public static void entities(RegistryEvent.Register<EntityEntry> e) {
        e.getRegistry().register(EntityEntryBuilder.create()
                .entity(EntityWatcher.class)
                .id(new ResourceLocation(ID, "watcher"), 0)
                .name("watcher")
                .tracker(96, 1, true)
                .egg(0x14100f, 0xd8958c)
                .build());
    }
}
