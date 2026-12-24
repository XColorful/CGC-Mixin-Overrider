package dev.xcolorful.cgcmixin.overrider.client.camera;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.phys.Vec3;

/**
 * 由客户端 Mixin 注入到原版 {@code Camera} 的位置设置接口，供镜头路径覆盖相机世界坐标。
 */
@NeedHumanReview
@PureAiGenerated
public interface CameraPositionAccess {

    @NeedHumanReview
    @PureAiGenerated
    void cgcmoverrider$setCameraPosition(Vec3 position);
}
