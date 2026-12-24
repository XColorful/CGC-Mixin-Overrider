package dev.xcolorful.cgcmixin.overrider.core.hook;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.HookData;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/**
 * 钩爪事件（通过 {@link dev.xcolorful.cgcmixin.overrider.core.event.OverriderEventBus} 分发）。
 * <p>
 * 各触发器载荷：
 * <ul>
 *     <li>{@code ON_HOOK_ATTACH_ENTITY} / {@code ON_HOOK_DETACH_ENTITY}：{@link #getFrom()}、
 *     {@link #getToEntity()}、{@link #getHookData()}，附着时 {@link #getBullet()} 为命中子弹；</li>
 *     <li>{@code ON_HOOK_ATTACH_BLOCK} / {@code ON_HOOK_DETACH_BLOCK}：{@link #getFrom()}、
 *     {@link #getBlockHitResult()}、{@link #getHookData()}，附着时 {@link #getBullet()} 为命中子弹。</li>
 * </ul>
 */
@NeedHumanReview
@PureAiGenerated
public final class HookEvent {

    private final HookTriggerType triggerType;
    private final LivingEntity from;
    private final @Nullable LivingEntity toEntity;
    private final @Nullable BlockHitResult blockHitResult;
    private final @Nullable Entity bullet;
    private final HookData hookData;

    public HookEvent(HookTriggerType triggerType, LivingEntity from,
                     @Nullable LivingEntity toEntity, @Nullable BlockHitResult blockHitResult,
                     @Nullable Entity bullet, HookData hookData) {
        this.triggerType = triggerType;
        this.from = from;
        this.toEntity = toEntity;
        this.blockHitResult = blockHitResult;
        this.bullet = bullet;
        this.hookData = hookData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public HookTriggerType getTriggerType() {
        return this.triggerType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean matches(HookTriggerType listened) {
        return listened == this.triggerType;
    }

    @NeedHumanReview
    @PureAiGenerated
    public LivingEntity getFrom() {
        return this.from;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable LivingEntity getToEntity() {
        return this.toEntity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable BlockHitResult getBlockHitResult() {
        return this.blockHitResult;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Entity getBullet() {
        return this.bullet;
    }

    @NeedHumanReview
    @PureAiGenerated
    public HookData getHookData() {
        return this.hookData;
    }
}
