package dev.xcolorful.cgcmixin.overrider.forgeclient.mixin;

import dev.xcolorful.cgcmixin.overrider.client.camera.CameraPositionAccess;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.client.Camera;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * F17 客户端相机位置访问：通过 {@link Invoker} 实现 {@link CameraPositionAccess}，供镜头路径在
 * ComputeCameraAngles 事件中覆盖原版相机世界坐标（对应上游 {@code IAccessorCamera}）。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(Camera.class)
public interface CameraAccessMixin extends CameraPositionAccess {

    @Override
    @Invoker("setPosition")
    void cgcmoverrider$setCameraPosition(Vec3 position);
}
