package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.Vec3;

/**
 * F21 屏幕相机：复用原版 {@link Camera} 的视锥/朝向状态，由 {@code SurfaceRenderer} 离屏驱动。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：屏幕相机解析与配置"})
public final class SurfaceCamera extends Camera {

    @NeedHumanReview
    @PureAiGenerated
    static SurfaceCameraPose resolve(SurfaceDefinition.Camera spec, Integer anchorId, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        float yaw = spec.yaw();
        float pitch = spec.pitch();
        Vec3 pos = new Vec3(spec.x(), spec.y(), spec.z());
        if ("player".equals(spec.space()) || "entity".equals(spec.space())) {
            var anchor = "player".equals(spec.space()) ? mc.player
                    : mc.level == null || anchorId == null ? null : mc.level.getEntity(anchorId);
            if (anchor == null || anchor.isRemoved()) {
                return null;
            }
            float py = anchor.getViewYRot(partialTick);
            float pp = anchor.getViewXRot(partialTick);
            Vec3 forward = Vec3.directionFromRotation(pp, py);
            Vec3 right = Vec3.directionFromRotation(0, py + 90.0f);
            Vec3 up = right.cross(forward);
            pos = anchor.getEyePosition(partialTick)
                    .add(right.scale(pos.x))
                    .add(up.scale(pos.y))
                    .add(forward.scale(pos.z));
            yaw += py;
            pitch += pp;
        }
        return new SurfaceCameraPose(pos, yaw, pitch, spec.roll(), spec.fov(), spec.distance(),
                spec.vision(), spec.shaders());
    }

    @NeedHumanReview
    @PureAiGenerated
    public void configure(SurfaceCameraPose pose, float partialTick, boolean boneCamera) {
        Minecraft mc = Minecraft.getInstance();
        boolean detached = !boneCamera && mc.player != null
                && pose.position().distanceToSqr(mc.player.getEyePosition(partialTick)) > 1e-10;
        setup(mc.level, mc.player, detached, false, partialTick);
        setPosition(pose.position());
        setRotation(pose.yaw(), pose.pitch());
    }
}
