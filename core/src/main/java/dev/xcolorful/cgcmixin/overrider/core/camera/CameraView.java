package dev.xcolorful.cgcmixin.overrider.core.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/**
 * 服务端解析得到的当前观察视角（镜头原点、方向与来源实体）。
 */
@NeedHumanReview
@PureAiGenerated
public record CameraView(Vec3 origin, Vec3 direction, Entity sourceEntity, Entity viewer) {
}
