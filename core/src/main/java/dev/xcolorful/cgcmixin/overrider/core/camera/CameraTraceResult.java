package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * 相机射线追踪结果（供 F13 相机射线条件与调试指令使用）。
 */
@NeedHumanReview
@PureAiGenerated
public record CameraTraceResult(HitResult.Type type, @Nullable Vec3 location,
                                @Nullable BlockPos blockPos, @Nullable Entity entity,
                                double distance) {
}
