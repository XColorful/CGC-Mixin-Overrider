package dev.xcolorful.cgcmixin.overrider.core.display;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.Entity;

/**
 * F18 粒子联动预留接口（对应上游 {@code CustomDisplay} 的粒子特效路径）。
 * <p>
 * 上游使用 Snowstorm 粒子运行时，强依赖 SimpleBedrockModel；本项目 F19 处于阻塞状态，
 * 因此这里只保留生命周期钩子，由 F19 或外部扩展实现后通过
 * {@link CustomDisplayManager#setParticleHook(CustomDisplayParticleHook)} 挂载。
 */
@NeedHumanReview
@PureAiGenerated
public interface CustomDisplayParticleHook {

    default void onServerSpawn(CustomDisplayEntity entity, CustomDisplaySpec spec) {
    }

    default void onClientSpawn(CustomDisplayEntity entity) {
    }

    default void onServerTick(CustomDisplayEntity entity) {
    }

    default void onClientTick(CustomDisplayEntity entity) {
    }

    default void onRemove(Entity entity) {
    }
}
