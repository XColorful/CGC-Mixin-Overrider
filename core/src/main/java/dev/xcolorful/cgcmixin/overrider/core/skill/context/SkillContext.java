package dev.xcolorful.cgcmixin.overrider.core.skill.context;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.CameraTraceEvaluationScope;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionValue;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * 技能触发上下文（对应上游 {@code Context} 及其各子类）。
 * <p>
 * 使用单一可变字段集合承载所有触发来源需要的载荷：技能条件与表达式按字段是否存在判断上下文能力；
 * 缺少对应载荷时相关条件返回 {@code false}，不抛出异常。
 */
@NeedHumanReview
@PureAiGenerated
public class SkillContext {

    private final ServerPlayer self;
    private final int serverTick;
    private @Nullable Entity target;
    private @Nullable Entity bullet;
    private @Nullable DamageSource damageSource;
    private float damageAmount;
    private @Nullable BlockHitResult blockHitResult;
    private @Nullable Vec3 posOverride;
    private @Nullable BlockPos blockPosOverride;
    private @Nullable String signal;
    private @Nullable Integer zoom;
    private @Nullable Integer scrollDelta;
    private boolean attachmentChange;
    private @Nullable String previousAttachmentId;
    private @Nullable String currentAttachmentId;
    private @Nullable ResourceLocation requestedAmmoLocation;
    private @Nullable Boolean blocked;
    private float blockingFactor;
    private int hitPart;
    private @Nullable Object sourceEvent;
    private @Nullable CameraTraceEvaluationScope cameraTraceEvaluationScope;
    private @Nullable ItemStack gun;
    private final Map<String, ExpressionValue> variables = new LinkedHashMap<>();
    private boolean modifyBaseDamageCaptured;
    private float modifyBaseDamageOriginal;
    private float modifyBaseDamageAmount;

    public SkillContext(ServerPlayer self) {
        this.self = self;
        MinecraftServer server = CustomGun.getMinecraftServer();
        this.serverTick = server == null ? 0 : server.getTickCount();
        this.gun = self.getMainHandItem();
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ItemStack getGun() {
        return this.gun == null ? this.self.getMainHandItem() : this.gun;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setGun(@Nullable ItemStack gun) {
        this.gun = gun;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public Map<String, ExpressionValue> getVariables() {
        return Collections.unmodifiableMap(this.variables);
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext putVariable(String name, @Nullable ExpressionValue value) {
        if (name != null) {
            if (value == null) {
                this.variables.remove(name);
            } else {
                this.variables.put(name, value);
            }
        }
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext removeVariable(String name) {
        this.variables.remove(name);
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean hasModifyBaseDamage() {
        return this.modifyBaseDamageCaptured;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getModifyBaseDamage() {
        return this.modifyBaseDamageAmount;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext captureModifyBaseDamage(float damageAmount) {
        if (!this.modifyBaseDamageCaptured) {
            this.modifyBaseDamageCaptured = true;
            this.modifyBaseDamageOriginal = damageAmount;
            this.modifyBaseDamageAmount = damageAmount;
        }
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setModifyBaseDamage(float damageAmount) {
        this.modifyBaseDamageCaptured = true;
        this.modifyBaseDamageAmount = damageAmount;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext resetModifyBaseDamage() {
        this.modifyBaseDamageCaptured = true;
        this.modifyBaseDamageAmount = this.modifyBaseDamageOriginal;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ServerPlayer getSelf() {
        return this.self;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getServerTick() {
        return this.serverTick;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Entity getTarget() {
        return this.target;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setTarget(@Nullable Entity target) {
        this.target = target;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Entity getBullet() {
        return this.bullet;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setBullet(@Nullable Entity bullet) {
        this.bullet = bullet;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable DamageSource getDamageSource() {
        return this.damageSource;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setDamageSource(@Nullable DamageSource damageSource) {
        this.damageSource = damageSource;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getDamageAmount() {
        return this.damageAmount;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setDamageAmount(float damageAmount) {
        this.damageAmount = damageAmount;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable BlockHitResult getBlockHitResult() {
        return this.blockHitResult;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setBlockHitResult(@Nullable BlockHitResult blockHitResult) {
        this.blockHitResult = blockHitResult;
        if (blockHitResult != null) {
            this.blockPosOverride = null;
            this.posOverride = null;
        }
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable BlockPos getBlockPos() {
        if (this.blockPosOverride != null) {
            return this.blockPosOverride;
        }
        if (this.blockHitResult != null) {
            return this.blockHitResult.getBlockPos();
        }
        return this.bullet == null ? null : this.bullet.blockPosition();
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setBlockPosOverride(@Nullable BlockPos blockPos) {
        this.blockPosOverride = blockPos;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Vec3 getPos() {
        if (this.posOverride != null) {
            return this.posOverride;
        }
        if (this.blockHitResult != null) {
            return this.blockHitResult.getLocation();
        }
        return this.bullet == null ? null : this.bullet.position();
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setPosOverride(@Nullable Vec3 pos) {
        this.posOverride = pos;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable String getSignal() {
        return this.signal;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setSignal(@Nullable String signal) {
        this.signal = signal;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Integer getZoom() {
        return this.zoom;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setZoom(@Nullable Integer zoom) {
        this.zoom = zoom;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Integer getScrollDelta() {
        return this.scrollDelta;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setScrollDelta(@Nullable Integer scrollDelta) {
        this.scrollDelta = scrollDelta;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isAttachmentChange() {
        return this.attachmentChange;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable String getPreviousAttachmentId() {
        return this.previousAttachmentId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable String getCurrentAttachmentId() {
        return this.currentAttachmentId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setAttachmentChange(@Nullable String previousAttachmentId, @Nullable String currentAttachmentId) {
        this.attachmentChange = true;
        this.previousAttachmentId = previousAttachmentId;
        this.currentAttachmentId = currentAttachmentId;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable ResourceLocation getRequestedAmmoLocation() {
        return this.requestedAmmoLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setRequestedAmmoLocation(@Nullable ResourceLocation requestedAmmoLocation) {
        this.requestedAmmoLocation = requestedAmmoLocation;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Boolean getBlocked() {
        return this.blocked;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setBlocked(@Nullable Boolean blocked) {
        this.blocked = blocked;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public float getBlockingFactor() {
        return this.blockingFactor;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setBlockingFactor(float blockingFactor) {
        this.blockingFactor = blockingFactor;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getHitPart() {
        return this.hitPart;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setHitPart(int hitPart) {
        this.hitPart = hitPart;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable Object getSourceEvent() {
        return this.sourceEvent;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SkillContext setSourceEvent(@Nullable Object sourceEvent) {
        this.sourceEvent = sourceEvent;
        return this;
    }

    @NeedHumanReview
    @PureAiGenerated
    public @Nullable CameraTraceEvaluationScope getCameraTraceEvaluationScope() {
        return this.cameraTraceEvaluationScope;
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setCameraTraceEvaluationScope(@Nullable CameraTraceEvaluationScope cameraTraceEvaluationScope) {
        this.cameraTraceEvaluationScope = cameraTraceEvaluationScope;
    }
}
