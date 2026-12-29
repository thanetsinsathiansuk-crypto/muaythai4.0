package com.muayfight.client;

import com.mojang.blaze3d.vertex.VertexConsumer;
import org.joml.Matrix4f;

/** วาดแผ่นสีขาวเรืองแสงแบบสองด้าน */
final class Glow {
    static void quad(VertexConsumer vc, Matrix4f m, float alpha,
                     float[] a, float[] b, float[] c, float[] d) {
        vertex(vc, m, a, alpha); vertex(vc, m, b, alpha); vertex(vc, m, c, alpha); vertex(vc, m, d, alpha);
        vertex(vc, m, d, alpha); vertex(vc, m, c, alpha); vertex(vc, m, b, alpha); vertex(vc, m, a, alpha);
    }

    private static void vertex(VertexConsumer vc, Matrix4f m, float[] p, float alpha) {
        vc.vertex(m, p[0], p[1], p[2]).color(0.95F, 0.97F, 1.0F, alpha).endVertex();
    }
}
