package dev.xcolorful.cgcmixin.overrider.core.display;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.init.registry.IRegistrar;
import dev.xcolorful.customgun.core.api.init.registry.IRegistryObject;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

/**
 * F18 自定义展示实体注册（对应上游 {@code TACZExpandsCommon.ENTITYTYPE_CUSTOM_DISPLAY}）。
 * <p>
 * 通过 CGC 的 {@link dev.xcolorful.customgun.core.api.init.registry.IRegistrarFactory#createEntityTypes}
 * 注册 {@code cgcmoverrider:custom_display}；平台事件总线由 forge-compat 在模组构造阶段传入
 * {@link #registerAll(Object)}。属性注册由 forge-compat 订阅 Forge 属性事件完成。
 */
@NeedHumanReview
@PureAiGenerated
public final class CustomDisplayEntities {

    public static final String CUSTOM_DISPLAY_NAME = "custom_display";

    public static final IRegistrar<EntityType<?>> ENTITY_TYPES =
            CustomGun.getRegistrarFactory().createEntityTypes(CgcmOverrider.MOD_ID);

    public static final IRegistryObject<EntityType<CustomDisplayEntity>> CUSTOM_DISPLAY =
            ENTITY_TYPES.register(CUSTOM_DISPLAY_NAME, () -> EntityType.Builder
                    .<CustomDisplayEntity>of(CustomDisplayEntity::new, MobCategory.MISC)
                    .sized(1.0f, 1.0f)
                    .noSummon()
                    .noSave()
                    .updateInterval(1)
                    .clientTrackingRange(10)
                    .build(CUSTOM_DISPLAY_NAME));

    private CustomDisplayEntities() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(Object registrarHook) {
        ENTITY_TYPES.registerAll(registrarHook);
    }
}
