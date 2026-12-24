package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.block.IBulletVictimBlock;
import dev.xcolorful.customgun.core.api.block.victim.IBulletVictimBlockGetter;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.particle.BulletHoleOption;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * 子弹弹孔与穿透出口计算：复用 CGC 的 {@link BulletHoleOption} 与客户端 {@code BulletHoleParticle}，
 * 受子弹 {@code extras.render_*_bullet_hole} 开关控制。
 */
@NeedHumanReview
@PureAiGenerated
public final class BulletVisuals {

    private BulletVisuals() {
    }

    /**
     * 在命中位置发送 CGC 弹孔粒子；目标方块声明不显示受弹视觉效果时跳过（与 CGC 默认弹孔逻辑一致）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void sendBulletHole(ServerLevel level, BlockHitResult hitResult,
                                      IGunProjectile iGunProjectile, Entity gunProjectile) {
        BlockPos blockPos = hitResult.getBlockPos();
        BlockState blockState = level.getBlockState(blockPos);
        IBulletVictimBlock victimBlock = IBulletVictimBlockGetter.fromBlock(blockState.getBlock());
        if (victimBlock != null && !victimBlock.cgc$hasProjectileHitVisual()) {
            return;
        }
        Vec3 hitPos = hitResult.getLocation();
        BulletHoleOption bulletHole = new BulletHoleOption(hitResult.getDirection(), blockPos.immutable(),
                iGunProjectile.getAmmoLocation(gunProjectile).toString(),
                iGunProjectile.getGunDisplayLocation(gunProjectile).toString(),
                iGunProjectile.getGunLocation(gunProjectile).toString());
        level.sendParticles(bulletHole, hitPos.x, hitPos.y, hitPos.z, 1, 0.0, 0.0, 0.0, 0.0);
    }

    /**
     * 计算已穿透方块背面的出口命中点（对应上游射线反向 {@code getBlockHitResult}）；方块已消失或无碰撞形状时返回 null。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable BlockHitResult findExitHit(ServerLevel level, BlockHitResult entryHit,
                                                       Vec3 segmentStart, Vec3 segmentEnd, Entity gunProjectile) {
        BlockPos blockPos = entryHit.getBlockPos();
        BlockState blockState = level.getBlockState(blockPos);
        ClipContext backContext = new ClipContext(segmentEnd, segmentStart,
                ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, gunProjectile);
        VoxelShape shape = backContext.getBlockShape(blockState, level, blockPos);
        if (shape.isEmpty()) {
            return null;
        }
        BlockHitResult backHit = level.clipWithInteractionOverride(segmentEnd, segmentStart, blockPos, shape, blockState);
        if (backHit == null || backHit.getType() == net.minecraft.world.phys.HitResult.Type.MISS) {
            return null;
        }
        return new BlockHitResult(backHit.getLocation(), backHit.getDirection(), blockPos.immutable(), backHit.isInside());
    }
}
