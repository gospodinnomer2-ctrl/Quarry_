package quarry.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.PlayerRenderState;
import org.joml.Matrix4f;

/** Новогодняя шляпа Санты на голове игроков (рисуется цветными кубиками, без текстур). */
public class HatLayer extends RenderLayer<PlayerRenderState, PlayerModel> {
    private static final int RED = 0xC8222B, WHITE = 0xF5F5F5;

    public HatLayer(RenderLayerParent<PlayerRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void render(PoseStack ps, MultiBufferSource buffers, int light, PlayerRenderState state, float yRot, float xRot) {
        if (state.isInvisible) return;
        Minecraft mc = Minecraft.getInstance();
        boolean self = mc.player != null && mc.player.distanceToSqr(state.x, state.y, state.z) < 0.3;
        boolean santa = Config.get("christmas") && Config.setting("christmas", self ? "hat_self" : "hat_others") == 1;
        boolean china = !santa && Config.get("chinahat") && Config.setting("chinahat", self ? "self" : "others") == 1;

        // косметика: шляпа, маска и плащ; на других игроках видна только у тех, у кого тоже Quarry
        int hat = 0, mask = 0;
        boolean cape = false;
        if (Config.get("cosmetics") && (self ? Config.setting("cosmetics", "self") == 1
                : Config.setting("cosmetics", "others") == 1 && Presence.isUser(nameAt(mc, state)))) {
            hat = Config.setting("cosmetics", "hat");
            mask = Config.setting("cosmetics", "mask");
            cape = Config.setting("cosmetics", "cape") == 1;
        }
        boolean headStuff = santa || china || hat > 0 || mask > 0;
        if (!headStuff && !cape) return;

        if (headStuff) {
            ps.pushPose();
            this.getParentModel().head.translateAndRotate(ps);
            VertexConsumer vc = buffers.getBuffer(RenderType.leash());
            Matrix4f m = ps.last().pose();
            if (santa) {
                box(m, vc, -4.7f, -9.3f, -4.7f, 4.7f, -7.9f, 4.7f, WHITE, light);      // белая оторочка
                box(m, vc, -3.9f, -12.3f, -3.9f, 3.9f, -9.3f, 3.9f, RED, light);        // основа
                box(m, vc, -2.9f, -14.6f, -3.0f, 2.9f, -12.3f, 3.3f, RED, light);       // загиб назад
                box(m, vc, -2.0f, -16.2f, -1.0f, 2.0f, -14.6f, 4.6f, RED, light);
                box(m, vc, -1.5f, -16.0f, 4.2f, 1.5f, -13.2f, 7.2f, WHITE, light);      // помпон
            } else if (china) {
                cone(m, vc);
            } else if (hat > 0) {
                hat(m, vc, hat, light);
            }
            if (mask > 0) mask(m, vc, mask, light);
            ps.popPose();
        }
        if (cape) {
            ps.pushPose();
            this.getParentModel().body.translateAndRotate(ps);
            ps.translate(0f, 0.3f / 16f, 2.1f / 16f);
            float sway = (float) Math.sin(System.currentTimeMillis() / 600.0) * 2.5f;
            ps.mulPose(Axis.XP.rotationDegrees(6f + sway));
            VertexConsumer vc = buffers.getBuffer(RenderType.leash());
            Matrix4f m = ps.last().pose();
            int acc = Config.accent() & 0xFFFFFF, acc2 = Config.accent2() & 0xFFFFFF;
            for (int i = 0; i < 6; i++) {   // плащ из полос, цвет плавно меняется сверху вниз
                int c = Ui.lerp(0xFF000000 | acc, 0xFF000000 | acc2, i / 5f) & 0xFFFFFF;
                box(m, vc, -4.4f, i * 2.3f, 0f, 4.4f, i * 2.3f + 2.4f, 0.5f, c, light);
            }
            box(m, vc, -0.8f, 3.2f, 0.5f, 0.8f, 4.4f, 0.8f, WHITE, light);     // логотип-ромб
            box(m, vc, -1.8f, 4.4f, 0.5f, 1.8f, 5.8f, 0.8f, WHITE, light);
            box(m, vc, -0.8f, 5.8f, 0.5f, 0.8f, 7.0f, 0.8f, WHITE, light);
            ps.popPose();
        }
    }

    private static String nameAt(Minecraft mc, PlayerRenderState state) {
        if (mc.level == null) return "";
        for (net.minecraft.world.entity.player.Player p : mc.level.players()) {
            if (p.distanceToSqr(state.x, state.y, state.z) < 0.4) return p.getName().getString();
        }
        return "";
    }

    private static void hat(Matrix4f m, VertexConsumer vc, int kind, int light) {
        int acc = Config.accent() & 0xFFFFFF, gold = 0xF2C14E, dark = 0x15151A, pink = 0xFF9AC8;
        switch (kind) {
            case 1 -> {   // корона
                box(m, vc, -4.5f, -10.4f, -4.5f, 4.5f, -8.2f, 4.5f, gold, light);
                for (int i = 0; i < 4; i++) {
                    float x = i < 2 ? -4.5f : 3.3f, z = i % 2 == 0 ? -4.5f : 3.3f;
                    box(m, vc, x, -13f, z, x + 1.2f, -10.4f, z + 1.2f, gold, light);
                }
                box(m, vc, -0.6f, -12.4f, -4.7f, 0.6f, -10.6f, -4.4f, acc, light);
            }
            case 2 -> {   // цилиндр
                box(m, vc, -5.2f, -8.9f, -5.2f, 5.2f, -8.0f, 5.2f, dark, light);
                box(m, vc, -3.4f, -14.6f, -3.4f, 3.4f, -8.9f, 3.4f, dark, light);
                box(m, vc, -3.5f, -10.4f, -3.5f, 3.5f, -9.3f, 3.5f, acc, light);
            }
            case 3 -> {   // нимб
                for (int i = 0; i < 16; i++) {
                    float cx = (float) Math.cos(i * Math.PI / 8) * 4.8f, cz = (float) Math.sin(i * Math.PI / 8) * 4.8f;
                    box(m, vc, cx - 0.7f, -13.6f, cz - 0.7f, cx + 0.7f, -12.8f, cz + 0.7f, gold, light);
                }
            }
            case 4 -> {   // рога
                for (int s = -1; s <= 1; s += 2) {
                    box(m, vc, s * 3.0f - 0.8f, -10.5f, -0.8f, s * 3.0f + 0.8f, -8.0f, 0.8f, RED, light);
                    box(m, vc, s * 3.8f - 0.7f, -12.6f, -0.7f, s * 3.8f + 0.7f, -10.5f, 0.7f, RED, light);
                    box(m, vc, s * 4.6f - 0.6f, -14.2f, -0.6f, s * 4.6f + 0.6f, -12.6f, 0.6f, WHITE, light);
                }
            }
            case 5 -> {   // кошачьи уши
                for (int s = -1; s <= 1; s += 2) {
                    box(m, vc, s * 2.6f - 1.4f, -10.0f, -1.0f, s * 2.6f + 1.4f, -8.0f, 1.0f, acc, light);
                    box(m, vc, s * 2.6f - 0.7f, -11.4f, -0.6f, s * 2.6f + 0.7f, -10.0f, 0.6f, acc, light);
                    box(m, vc, s * 2.6f - 0.7f, -9.8f, -1.1f, s * 2.6f + 0.7f, -8.4f, -0.9f, pink, light);
                }
            }
            default -> {   // заячьи уши
                for (int s = -1; s <= 1; s += 2) {
                    box(m, vc, s * 2.2f - 0.9f, -15.5f, -0.6f, s * 2.2f + 0.9f, -8.0f, 0.6f, WHITE, light);
                    box(m, vc, s * 2.2f - 0.4f, -14.5f, -0.7f, s * 2.2f + 0.4f, -9.0f, -0.5f, pink, light);
                }
            }
        }
    }

    private static void mask(Matrix4f m, VertexConsumer vc, int kind, int light) {
        int acc = Config.accent() & 0xFFFFFF, dark = 0x1B1B22;
        switch (kind) {
            case 1 -> {   // визор
                box(m, vc, -4.4f, -5.6f, -4.7f, 4.4f, -3.4f, -4.1f, 0x101018, light);
                box(m, vc, -4.4f, -4.8f, -4.8f, 4.4f, -4.2f, -4.6f, acc, light);
            }
            case 2 -> {   // ниндзя: повязка и закрытое лицо
                box(m, vc, -4.4f, -7.4f, -4.4f, 4.4f, -5.7f, 4.4f, dark, light);
                box(m, vc, -1.0f, -7.0f, 4.4f, 1.0f, -6.0f, 7.0f, dark, light);
                box(m, vc, -4.3f, -2.6f, -4.3f, 4.3f, 0.0f, 4.3f, dark, light);
            }
            default -> {   // они
                box(m, vc, -3.8f, -7.5f, -4.7f, 3.8f, -0.8f, -4.1f, RED, light);
                box(m, vc, -3.0f, -5.2f, -4.8f, -1.2f, -4.3f, -4.7f, 0x15151A, light);
                box(m, vc, 1.2f, -5.2f, -4.8f, 3.0f, -4.3f, -4.7f, 0x15151A, light);
                box(m, vc, -3.0f, -2.6f, -4.9f, 3.0f, -1.6f, -4.8f, WHITE, light);
                box(m, vc, -3.0f, -9.2f, -4.4f, -2.0f, -7.5f, -3.4f, RED, light);
                box(m, vc, 2.0f, -9.2f, -4.4f, 3.0f, -7.5f, -3.4f, RED, light);
            }
        }
    }

    /** Китайская шляпа: широкий конус, цвета плавно переливаются по кругу. */
    private static void cone(Matrix4f m, VertexConsumer vc) {
        int mode = Config.setting("chinahat", "color");
        float sc = Config.setting("chinahat", "size") / 10f;
        double time = (System.currentTimeMillis() % 1_000_000L) / 1000.0;
        int n = 28;
        float rad = 9.2f / 16f * sc, yb = -8.5f / 16f, ya = yb - 5.8f / 16f * sc;
        int full = 15728880;
        int top = Ui.lerp(Config.accent(), 0xFFFFFFFF, 0.55f);
        for (int k = 0; k < n; k++) {
            double u0 = k / (double) n, u1 = (k + 1) / (double) n;
            int c0 = hat(mode, u0, time), c1 = hat(mode, u1, time);
            float x0 = (float) Math.cos(u0 * 2 * Math.PI) * rad, z0 = (float) Math.sin(u0 * 2 * Math.PI) * rad;
            float x1 = (float) Math.cos(u1 * 2 * Math.PI) * rad, z1 = (float) Math.sin(u1 * 2 * Math.PI) * rad;
            vert(m, vc, 0f, ya, 0f, top, full);
            vert(m, vc, x0, yb, z0, c0, full);
            vert(m, vc, x1, yb, z1, c1, full);
            vert(m, vc, x1, yb, z1, c1, full);
        }
    }

    private static int hat(int mode, double u, double time) {
        if (mode == 1) return Fx.hsv((float) (u + time * 0.15), 0.55f, 1f);
        return Ui.lerp(Config.accent(), Config.accent2(), (float) (0.5 + 0.5 * Math.sin(u * 12.566 + time * 2.0)));
    }

    private static void vert(Matrix4f m, VertexConsumer vc, float x, float y, float z, int rgb, int light) {
        vc.addVertex(m, x, y, z).setColor((rgb >> 16) & 255, (rgb >> 8) & 255, rgb & 255, 255).setLight(light);
    }

    private static void box(Matrix4f m, VertexConsumer vc, float x0, float y0, float z0, float x1, float y1, float z1,
                            int rgb, int light) {
        x0 /= 16f; y0 /= 16f; z0 /= 16f; x1 /= 16f; y1 /= 16f; z1 /= 16f;
        face(m, vc, x0, y0, z0, x1, y0, z0, x1, y0, z1, x0, y0, z1, rgb, 1.0f, light);   // верх (в пространстве модели y вверх отрицательный)
        face(m, vc, x0, y1, z0, x1, y1, z0, x1, y1, z1, x0, y1, z1, rgb, 0.55f, light);
        face(m, vc, x0, y0, z0, x1, y0, z0, x1, y1, z0, x0, y1, z0, rgb, 0.85f, light);
        face(m, vc, x0, y0, z1, x1, y0, z1, x1, y1, z1, x0, y1, z1, rgb, 0.80f, light);
        face(m, vc, x0, y0, z0, x0, y0, z1, x0, y1, z1, x0, y1, z0, rgb, 0.70f, light);
        face(m, vc, x1, y0, z0, x1, y0, z1, x1, y1, z1, x1, y1, z0, rgb, 0.70f, light);
    }

    private static void face(Matrix4f m, VertexConsumer vc, float ax, float ay, float az, float bx, float by, float bz,
                             float cx, float cy, float cz, float dx, float dy, float dz, int rgb, float shade, int light) {
        int r = (int) (((rgb >> 16) & 255) * shade), g = (int) (((rgb >> 8) & 255) * shade), b = (int) ((rgb & 255) * shade);
        vc.addVertex(m, ax, ay, az).setColor(r, g, b, 255).setLight(light);
        vc.addVertex(m, bx, by, bz).setColor(r, g, b, 255).setLight(light);
        vc.addVertex(m, cx, cy, cz).setColor(r, g, b, 255).setLight(light);
        vc.addVertex(m, dx, dy, dz).setColor(r, g, b, 255).setLight(light);
    }
}
