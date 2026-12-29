package com.denys.watcher;

import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.EntityViewRenderEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.relauncher.Side;

@Mod.EventBusSubscriber(modid = WatcherMod.ID, value = Side.CLIENT)
public class ScareOverlay {
    private static final ResourceLocation FACE =
            new ResourceLocation(WatcherMod.ID, "textures/gui/scare.png");
    private static final Random RAND = new Random();

    private static boolean caught() {
        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) return false;
        int id = mc.player.getEntityId();
        return !mc.world.getEntities(EntityWatcher.class, w -> w.getVictim() == id).isEmpty();
    }

    @SubscribeEvent
    public static void overlay(RenderGameOverlayEvent.Post e) {
        if (e.getType() != RenderGameOverlayEvent.ElementType.ALL || !caught()) return;
        ScaledResolution r = e.getResolution();
        int w = r.getScaledWidth(), h = r.getScaledHeight();
        int size = (int) (h * 1.25F) + RAND.nextInt(16);
        int x = (w - size) / 2 + RAND.nextInt(17) - 8;
        int y = (h - size) / 2 + RAND.nextInt(17) - 8;
        Gui.drawRect(0, 0, w, h, 0xF0080000);
        GlStateManager.color(1, 1, 1, 1);
        GlStateManager.enableBlend();
        Minecraft.getMinecraft().getTextureManager().bindTexture(FACE);
        Gui.drawModalRectWithCustomSizedTexture(x, y, 0, 0, size, size, size, size);
    }

    @SubscribeEvent
    public static void shake(EntityViewRenderEvent.CameraSetup e) {
        if (!caught()) return;
        e.setRoll(e.getRoll() + (RAND.nextFloat() - 0.5F) * 10);
        e.setYaw(e.getYaw() + (RAND.nextFloat() - 0.5F) * 6);
        e.setPitch(e.getPitch() + (RAND.nextFloat() - 0.5F) * 6);
    }
}
