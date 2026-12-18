package com.megaclient;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

import java.util.Iterator;
import java.util.LinkedList;

public class TrailRenderer {
    private static class Point {
        final Vec3 pos;
        final long time;
        final int color;

        Point(Vec3 pos, long time, int color) {
            this.pos = pos;
            this.time = time;
            this.color = color;
        }
    }

    private static final LinkedList<Point> POINTS = new LinkedList<>();
    private static final long MAX_AGE_MS = 1200L;

    public static void tick(Minecraft mc) {
        if (!ClientConfig.enableTrail || mc.player == null || mc.level == null) {
            POINTS.clear();
            return;
        }
        long now = System.currentTimeMillis();
        POINTS.removeIf(p -> now - p.time > MAX_AGE_MS);

        Vec3 current = mc.player.position();
        if (POINTS.isEmpty() || POINTS.getLast().pos.distanceToSqr(current) > 0.002) {
            POINTS.add(new Point(current, now, ClientConfig.getTrailColor()));
        }
    }

    public static void render(PoseStack poseStack, Vec3 cameraPos) {
        if (!ClientConfig.enableTrail || POINTS.size() < 2) return;

        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.debugFilledBox());

        poseStack.pushPose();
        poseStack.translate(-cameraPos.x, -cameraPos.y, -cameraPos.z);
        Matrix4f matrix = poseStack.last().pose();

        long now = System.currentTimeMillis();
        Point prev = null;
        for (Point curr : POINTS) {
            if (prev != null) {
                float ageRatio = 1.0f - ((float) (now - curr.time) / MAX_AGE_MS);
                int alpha = Math.max(0, Math.min(200, (int) (ageRatio * 200)));
                int r = (curr.color >> 16) & 0xFF;
                int g = (curr.color >> 8) & 0xFF;
                int b = curr.color & 0xFF;

                float y1 = 0.05f;
                float y2 = 1.35f;

                consumer.addVertex(matrix, (float) prev.pos.x, (float) prev.pos.y + y1, (float) prev.pos.z).setColor(r, g, b, alpha);
                consumer.addVertex(matrix, (float) prev.pos.x, (float) prev.pos.y + y2, (float) prev.pos.z).setColor(r, g, b, alpha);
                consumer.addVertex(matrix, (float) curr.pos.x, (float) curr.pos.y + y2, (float) curr.pos.z).setColor(r, g, b, alpha);
                consumer.addVertex(matrix, (float) curr.pos.x, (float) curr.pos.y + y1, (float) curr.pos.z).setColor(r, g, b, alpha);
            }
            prev = curr;
        }

        poseStack.popPose();
        bufferSource.endBatch();
    }
}
