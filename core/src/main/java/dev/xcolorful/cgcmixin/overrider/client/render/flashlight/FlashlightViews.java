package dev.xcolorful.cgcmixin.overrider.client.render.flashlight;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/**
 * F22 手电筒视锥裁剪（对应上游 {@code FlashlightViews} 的主视图部分）。
 * <p>
 * 使用当前帧 {@code RenderSystem} 的投影/模型视图矩阵构造六个视锥平面，
 * 判断手电筒光锥是否与主视图相交；上游多 surface feed 视图在降级实现中未接入。
 */
@NeedHumanReview
@PureAiGenerated
public final class FlashlightViews {

    private final Vec3 origin;
    private final Vector4f[] planes;

    private FlashlightViews(Vec3 origin, Vector4f[] planes) {
        this.origin = origin;
        this.planes = planes;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable FlashlightViews captureCurrent() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.gameRenderer == null) {
            return null;
        }
        Matrix4f projection = new Matrix4f(RenderSystem.getProjectionMatrix());
        Matrix4f view = new Matrix4f(RenderSystem.getModelViewMatrix());
        Matrix4f clip = new Matrix4f(projection).mul(view);
        Vector4f[] planes = new Vector4f[6];
        for (int i = 0; i < planes.length; i++) {
            planes[i] = clip.frustumPlane(i, new Vector4f());
        }
        return new FlashlightViews(minecraft.gameRenderer.getMainCamera().getPosition(), planes);
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean affects(Vec3 lightOrigin, Vector3f direction, float range, float angle) {
        Vec3 relative = lightOrigin.subtract(this.origin);
        double cosine = Math.cos(Math.toRadians(angle));
        double sine = Math.sin(Math.toRadians(angle));
        for (Vector4f plane : this.planes) {
            double apex = plane.x * relative.x + plane.y * relative.y + plane.z * relative.z + plane.w;
            double axial = plane.x * direction.x + plane.y * direction.y + plane.z * direction.z;
            double radial = Math.sqrt(Math.max(0.0,
                    plane.x * plane.x + plane.y * plane.y + plane.z * plane.z - axial * axial));
            double normal = Math.sqrt(plane.x * plane.x + plane.y * plane.y + plane.z * plane.z);
            double support = axial >= normal * cosine ? normal : axial * cosine + radial * sine;
            if (apex + range * Math.max(0.0, support) < 0.0) {
                return false;
            }
        }
        return true;
    }
}
