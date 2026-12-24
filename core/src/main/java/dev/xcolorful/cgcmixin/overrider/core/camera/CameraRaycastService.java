package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * F17 相机射线追踪服务（对应上游 {@code CameraRaycastService}）。
 * <p>
 * 使用 {@link CameraViewStateManager#resolve(ServerPlayer)} 得到的当前相机原点与方向（远程相机/镜头路径/
 * 默认玩家视角）在 {@code rayTraceDistance} 距离内做方块与实体射线检测，供 F13 相机射线条件与调试指令使用。
 */
@NeedHumanReview
@PureAiGenerated
public final class CameraRaycastService {

    private CameraRaycastService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static CameraTraceResult trace(ServerPlayer viewer) {
        return traceInternal(CameraViewStateManager.resolve(viewer), viewer);
    }

    /**
     * 对任意实体视角射线追踪；服务端玩家复用 F17 相机状态，其他实体（子弹/生物）回退到自身眼位与视线方向。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static CameraTraceResult trace(net.minecraft.world.entity.Entity viewer) {
        if (viewer instanceof ServerPlayer player) {
            return trace(player);
        }
        return traceInternal(new CameraView(viewer.getEyePosition(), viewer.getLookAngle(), viewer, viewer), viewer);
    }

    private static CameraTraceResult traceInternal(CameraView view, Entity viewer) {
        double maxDistance = ServerConfig.getRayTraceDistance();
        if (!(maxDistance > 0.0) || !Double.isFinite(maxDistance)) {
            return new CameraTraceResult(HitResult.Type.MISS, null, null, null, 0.0);
        }
        Vec3 direction = view.direction().normalize();
        if (direction.lengthSqr() < 1.0e-12) {
            return new CameraTraceResult(HitResult.Type.MISS, null, null, null, 0.0);
        }
        Vec3 origin = view.origin();
        Vec3 end = origin.add(direction.scale(maxDistance));
        BlockHitResult blockHit = viewer.level().clip(new ClipContext(
                origin, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, view.sourceEntity()));
        Vec3 entityEnd = blockHit.getType() == HitResult.Type.BLOCK ? blockHit.getLocation() : end;
        EntityHitResult entityHit = ProjectileUtil.getEntityHitResult(
                view.sourceEntity(),
                origin,
                entityEnd,
                new AABB(origin, entityEnd).inflate(1.0),
                entity -> entity != view.viewer() && entity != view.sourceEntity()
                        && !entity.isSpectator() && entity.isPickable(),
                origin.distanceToSqr(entityEnd));
        if (entityHit != null) {
            return new CameraTraceResult(
                    HitResult.Type.ENTITY,
                    entityHit.getLocation(),
                    null,
                    entityHit.getEntity(),
                    origin.distanceTo(entityHit.getLocation()));
        }
        if (blockHit.getType() == HitResult.Type.BLOCK) {
            return new CameraTraceResult(
                    HitResult.Type.BLOCK,
                    blockHit.getLocation(),
                    blockHit.getBlockPos(),
                    null,
                    origin.distanceTo(blockHit.getLocation()));
        }
        return new CameraTraceResult(HitResult.Type.MISS, null, null, null, 0.0);
    }
}
