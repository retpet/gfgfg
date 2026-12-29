package com.denys.watcher;

import net.minecraft.client.model.ModelBase;
import net.minecraft.client.model.ModelRenderer;
import net.minecraft.entity.Entity;

/** Згенеровано: 16 одиниць = 1 блок. 0 голова, 1-2 руки, 3 тулуб, 4-7 колеса. */
public class ModelWatcher extends ModelBase {
    private final ModelRenderer[] p = new ModelRenderer[8];

    public ModelWatcher() {
        textureWidth = 256;
        textureHeight = 256;
        pivot(0, 0, -12, 0);
        pivot(1, -9, 0, 0);
        pivot(2, 9, 0, 0);
        pivot(3, 0, 0, 0);
        pivot(4, -8, 21, -5);
        pivot(5, 8, 21, -5);
        pivot(6, -8, 21, 5);
        pivot(7, 8, 21, 5);
        box(0, 0, 0, -7, -17, -9, 14, 19, 13);
        box(0, 54, 0, -6, -13, -10, 5, 2, 1);
        box(0, 66, 0, 1, -13, -10, 5, 2, 1);
        box(0, 78, 0, -1, -11, -11, 3, 6, 2);
        box(0, 88, 0, -6, -5, -11, 12, 3, 3);
        box(0, 118, 0, -7, -2, -11, 14, 8, 4);
        box(0, 154, 0, -5, 6, -10, 10, 4, 3);
        box(0, 180, 0, -3, 10, -10, 6, 3, 2);
        box(0, 0, 32, -8, -19, -9, 16, 3, 15);
        box(0, 62, 32, -6, -20, -7, 12, 1, 11);
        box(0, 108, 32, -9, -17, -8, 2, 24, 12);
        box(0, 136, 32, -10, -13, -6, 1, 26, 9);
        box(0, 156, 32, -8, -17, -10, 2, 9, 2);
        box(0, 164, 32, -10, 2, -9, 2, 15, 3);
        box(0, 174, 32, 7, -17, -8, 2, 24, 12);
        box(0, 202, 32, 9, -13, -6, 1, 26, 9);
        box(0, 222, 32, 6, -17, -10, 2, 9, 2);
        box(0, 230, 32, 8, 2, -9, 2, 15, 3);
        box(0, 0, 68, -9, -17, 4, 18, 26, 4);
        box(0, 44, 68, -7, 9, 5, 14, 9, 3);
        box(3, 78, 68, -11, -14, -5, 22, 7, 10);
        box(3, 142, 68, -10, -7, -6, 20, 9, 11);
        box(3, 0, 98, -9, 2, -5, 18, 6, 10);
        box(3, 56, 98, -10, 8, -6, 20, 7, 12);
        box(3, 120, 98, -11, 15, -7, 22, 5, 14);
        box(3, 192, 98, -4, 0, -7, 8, 3, 1);
        box(1, 210, 98, -3, -2, -3, 6, 8, 6);
        box(1, 0, 117, -4, 5, -4, 8, 7, 7);
        box(1, 30, 117, -5, 11, -4, 10, 4, 8);
        box(1, 66, 117, -3, 14, -2, 6, 1, 4);
        box(1, 86, 117, -6, 15, -2, 11, 8, 4);
        box(1, 116, 117, 3, 23, -2, 2, 7, 3);
        box(1, 126, 117, 3, 28, -3, 2, 2, 1);
        box(1, 132, 117, 0, 23, -2, 2, 9, 3);
        box(1, 142, 117, 0, 30, -3, 2, 2, 1);
        box(1, 148, 117, -3, 23, -2, 2, 10, 3);
        box(1, 158, 117, -3, 31, -3, 2, 2, 1);
        box(1, 164, 117, -6, 23, -2, 2, 8, 3);
        box(1, 174, 117, -6, 29, -3, 2, 2, 1);
        box(1, 180, 117, -8, 16, -2, 2, 3, 3);
        box(1, 190, 117, -9, 18, -2, 2, 3, 3);
        box(1, 200, 117, -10, 20, -2, 2, 4, 3);
        box(1, 210, 117, 2, 16, -3, 2, 2, 1);
        box(1, 216, 117, -2, 17, -3, 2, 2, 1);
        box(1, 222, 117, -5, 16, -3, 2, 2, 1);
        box(1, 228, 117, 0, 20, -3, 2, 2, 1);
        box(1, 234, 117, -4, 20, -3, 2, 2, 1);
        box(2, 0, 131, -3, -2, -3, 6, 8, 6);
        box(2, 24, 131, -4, 5, -4, 8, 7, 7);
        box(2, 54, 131, -5, 11, -4, 10, 4, 8);
        box(2, 90, 131, -3, 14, -2, 6, 1, 4);
        box(2, 110, 131, -5, 15, -2, 11, 8, 4);
        box(2, 140, 131, -5, 23, -2, 2, 7, 3);
        box(2, 150, 131, -5, 28, -3, 2, 2, 1);
        box(2, 156, 131, -2, 23, -2, 2, 9, 3);
        box(2, 166, 131, -2, 30, -3, 2, 2, 1);
        box(2, 172, 131, 1, 23, -2, 2, 10, 3);
        box(2, 182, 131, 1, 31, -3, 2, 2, 1);
        box(2, 188, 131, 4, 23, -2, 2, 8, 3);
        box(2, 198, 131, 4, 29, -3, 2, 2, 1);
        box(2, 204, 131, 6, 16, -2, 2, 3, 3);
        box(2, 214, 131, 7, 18, -2, 2, 3, 3);
        box(2, 224, 131, 8, 20, -2, 2, 4, 3);
        box(2, 234, 131, -4, 16, -3, 2, 2, 1);
        box(2, 240, 131, 0, 17, -3, 2, 2, 1);
        box(2, 246, 131, 3, 16, -3, 2, 2, 1);
        box(2, 0, 145, -2, 20, -3, 2, 2, 1);
        box(2, 6, 145, 2, 20, -3, 2, 2, 1);
        box(4, 12, 145, -2, -3, -2, 4, 6, 4);
        box(4, 28, 145, -2, -2, -3, 4, 4, 6);
        box(5, 48, 145, -2, -3, -2, 4, 6, 4);
        box(5, 64, 145, -2, -2, -3, 4, 4, 6);
        box(6, 84, 145, -2, -3, -2, 4, 6, 4);
        box(6, 100, 145, -2, -2, -3, 4, 4, 6);
        box(7, 120, 145, -2, -3, -2, 4, 6, 4);
        box(7, 136, 145, -2, -2, -3, 4, 4, 6);
    }

    private void pivot(int i, float x, float y, float z) {
        p[i] = new ModelRenderer(this);
        p[i].setRotationPoint(x, y, z);
    }

    private void box(int i, int u, int v, float x, float y, float z, int w, int h, int d) {
        p[i].setTextureOffset(u, v).addBox(x, y, z, w, h, d);
    }

    @Override
    public void render(Entity e, float swing, float amount, float age, float yaw, float pitch, float scale) {
        EntityWatcher w = (EntityWatcher) e;
        float rad = (float) Math.PI / 180F;
        p[0].rotateAngleY = yaw * rad;
        p[0].rotateAngleX = pitch * rad * 0.6F;
        p[0].rotateAngleZ = w.isPeeking() ? 0.3F : (float) Math.sin(age * 0.03F) * 0.04F;
        float sway = 2.356F + (float) Math.sin(age * 0.05F) * 0.02F;
        float reach = w.swingProgress > 0 ? -0.8F * (float) Math.sin(w.swingProgress * Math.PI) : 0;
        p[1].rotateAngleZ = sway;
        p[2].rotateAngleZ = -sway;
        p[1].rotateAngleX = reach;
        p[2].rotateAngleX = reach;
        for (int i = 4; i < 8; i++) p[i].rotateAngleX = swing * 1.5F;
        for (ModelRenderer part : p) part.render(scale);
    }
}
