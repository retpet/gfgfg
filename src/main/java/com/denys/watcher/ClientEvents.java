package com.denys.watcher;

import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = WatcherMod.ID, value = Side.CLIENT)
public class ClientEvents {
    @SubscribeEvent
    public static void models(ModelRegistryEvent e) {
        ModelLoader.setCustomModelResourceLocation(WatcherMod.SCALPEL, 0,
                new ModelResourceLocation(WatcherMod.SCALPEL.getRegistryName(), "inventory"));
        RenderingRegistry.registerEntityRenderingHandler(EntityWatcher.class, RenderWatcher::new);
    }

    public static class RenderWatcher extends RenderLiving<EntityWatcher> {
        private static final ResourceLocation TEX =
                new ResourceLocation(WatcherMod.ID, "textures/entity/watcher.png");

        public RenderWatcher(RenderManager manager) {
            super(manager, new ModelWatcher(), 0.9F);
        }

        @Override
        protected void preRenderCallback(EntityWatcher w, float partial) {
            if (w.isSqueezed()) GlStateManager.scale(0.55F, 0.6F, 0.55F);
        }

        @Override
        protected ResourceLocation getEntityTexture(EntityWatcher w) {
            return TEX;
        }
    }
}
