package dev.xcolorful.cgcmixin.overrider.core.display;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.Nullable;

import java.util.function.Consumer;
import java.util.function.Predicate;

/**
 * F18 服务端展示实体实例（对应上游 {@code server/skill/CustomDisplayInstance} 的纯逻辑部分）。
 * <p>
 * 负责生命周期存活判定、死亡委托一次性触发、可见玩家判定。上游的表达式求值、音效与技能上下文
 * 依赖 F12/F13/F14，当前不包含；外部可通过 {@link CustomDisplaySpec} 的回调扩展。
 */
@NeedHumanReview
@PureAiGenerated
public final class CustomDisplayInstance {

    private final CustomDisplayEntity entity;
    private final @Nullable Entity target;
    private final CustomDisplaySpec spec;
    private final @Nullable Predicate<ServerPlayer> viewers;
    private final @Nullable Consumer<CustomDisplayEntity> onDeath;
    private boolean triggeredOnDeath;

    public CustomDisplayInstance(CustomDisplayEntity entity, @Nullable Entity target, CustomDisplaySpec spec) {
        this.entity = entity;
        this.target = target;
        this.spec = spec;
        this.viewers = spec.viewers();
        this.onDeath = spec.onDeath();
    }

    @NeedHumanReview
    @PureAiGenerated
    public CustomDisplayEntity getEntity() {
        return this.entity;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Entity getTarget() {
        return this.target;
    }

    @NeedHumanReview
    @PureAiGenerated
    public CustomDisplaySpec getSpec() {
        return this.spec;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void tick() {
        int life = this.spec.life();
        if (life >= 0 && this.entity.tickCount > life) {
            this.entity.discard();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public void onDeath() {
        if (this.triggeredOnDeath) {
            return;
        }
        this.triggeredOnDeath = true;
        Consumer<CustomDisplayEntity> callback = this.onDeath;
        if (callback != null) {
            callback.accept(this.entity);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Boolean isBroadcastTo(ServerPlayer player) {
        if (this.viewers == null) {
            return null;
        }
        return this.viewers.test(player);
    }
}
