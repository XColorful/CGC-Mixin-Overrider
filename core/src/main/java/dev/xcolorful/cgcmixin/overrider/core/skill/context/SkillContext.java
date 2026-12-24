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

    public @Nullable ItemStack getGun() {
        return this.gun == null ? this.self.getMainHandItem() : this.gun;
    }

    public SkillContext setGun(@Nullable ItemStack gun) {
        this.gun = gun;
        return this;
    }

    public Map<String, ExpressionValue> getVariables() {
        return Collections.unmodifiableMap(this.variables);
    }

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

    public SkillContext removeVariable(String name) {
        this.variables.remove(name);
        return this;
    }

    public boolean hasModifyBaseDamage() {
        return this.modifyBaseDamageCaptured;
    }

    public float getModifyBaseDamage() {
        return this.modifyBaseDamageAmount;
    }

    public SkillContext captureModifyBaseDamage(float damageAmount) {
        if (!this.modifyBaseDamageCaptured) {
            this.modifyBaseDamageCaptured = true;
            this.modifyBaseDamageOriginal = damageAmount;
            this.modifyBaseDamageAmount = damageAmount;
        }
        return this;
    }

    public SkillContext setModifyBaseDamage(float damageAmount) {
        this.modifyBaseDamageCaptured = true;
        this.modifyBaseDamageAmount = damageAmount;
        return this;
    }

    public SkillContext resetModifyBaseDamage() {
        this.modifyBaseDamageCaptured = true;
        this.modifyBaseDamageAmount = this.modifyBaseDamageOriginal;
        return this;
    }

    public ServerPlayer getSelf() {
        return this.self;
    }

    public int getServerTick() {
        return this.serverTick;
    }

    public @Nullable Entity getTarget() {
        return this.target;
    }

    public SkillContext setTarget(@Nullable Entity target) {
        this.target = target;
        return this;
    }

    public @Nullable Entity getBullet() {
        return this.bullet;
    }

    public SkillContext setBullet(@Nullable Entity bullet) {
        this.bullet = bullet;
        return this;
    }

    public @Nullable DamageSource getDamageSource() {
        return this.damageSource;
    }

    public SkillContext setDamageSource(@Nullable DamageSource damageSource) {
        this.damageSource = damageSource;
        return this;
    }

    public float getDamageAmount() {
        return this.damageAmount;
    }

    public SkillContext setDamageAmount(float damageAmount) {
        this.damageAmount = damageAmount;
        return this;
    }

    public @Nullable BlockHitResult getBlockHitResult() {
        return this.blockHitResult;
    }

    public SkillContext setBlockHitResult(@Nullable BlockHitResult blockHitResult) {
        this.blockHitResult = blockHitResult;
        if (blockHitResult != null) {
            this.blockPosOverride = null;
            this.posOverride = null;
        }
        return this;
    }

    public @Nullable BlockPos getBlockPos() {
        if (this.blockPosOverride != null) {
            return this.blockPosOverride;
        }
        if (this.blockHitResult != null) {
            return this.blockHitResult.getBlockPos();
        }
        return this.bullet == null ? null : this.bullet.blockPosition();
    }

    public SkillContext setBlockPosOverride(@Nullable BlockPos blockPos) {
        this.blockPosOverride = blockPos;
        return this;
    }

    public @Nullable Vec3 getPos() {
        if (this.posOverride != null) {
            return this.posOverride;
        }
        if (this.blockHitResult != null) {
            return this.blockHitResult.getLocation();
        }
        return this.bullet == null ? null : this.bullet.position();
    }

    public SkillContext setPosOverride(@Nullable Vec3 pos) {
        this.posOverride = pos;
        return this;
    }

    public @Nullable String getSignal() {
        return this.signal;
    }

    public SkillContext setSignal(@Nullable String signal) {
        this.signal = signal;
        return this;
    }

    public @Nullable Integer getZoom() {
        return this.zoom;
    }

    public SkillContext setZoom(@Nullable Integer zoom) {
        this.zoom = zoom;
        return this;
    }

    public @Nullable Integer getScrollDelta() {
        return this.scrollDelta;
    }

    public SkillContext setScrollDelta(@Nullable Integer scrollDelta) {
        this.scrollDelta = scrollDelta;
        return this;
    }

    public boolean isAttachmentChange() {
        return this.attachmentChange;
    }

    public @Nullable String getPreviousAttachmentId() {
        return this.previousAttachmentId;
    }

    public @Nullable String getCurrentAttachmentId() {
        return this.currentAttachmentId;
    }

    public SkillContext setAttachmentChange(@Nullable String previousAttachmentId, @Nullable String currentAttachmentId) {
        this.attachmentChange = true;
        this.previousAttachmentId = previousAttachmentId;
        this.currentAttachmentId = currentAttachmentId;
        return this;
    }

    public @Nullable ResourceLocation getRequestedAmmoLocation() {
        return this.requestedAmmoLocation;
    }

    public SkillContext setRequestedAmmoLocation(@Nullable ResourceLocation requestedAmmoLocation) {
        this.requestedAmmoLocation = requestedAmmoLocation;
        return this;
    }

    public @Nullable Boolean getBlocked() {
        return this.blocked;
    }

    public SkillContext setBlocked(@Nullable Boolean blocked) {
        this.blocked = blocked;
        return this;
    }

    public float getBlockingFactor() {
        return this.blockingFactor;
    }

    public SkillContext setBlockingFactor(float blockingFactor) {
        this.blockingFactor = blockingFactor;
        return this;
    }

    public int getHitPart() {
        return this.hitPart;
    }

    public SkillContext setHitPart(int hitPart) {
        this.hitPart = hitPart;
        return this;
    }

    public @Nullable Object getSourceEvent() {
        return this.sourceEvent;
    }

    public SkillContext setSourceEvent(@Nullable Object sourceEvent) {
        this.sourceEvent = sourceEvent;
        return this;
    }

    public @Nullable CameraTraceEvaluationScope getCameraTraceEvaluationScope() {
        return this.cameraTraceEvaluationScope;
    }

    public void setCameraTraceEvaluationScope(@Nullable CameraTraceEvaluationScope cameraTraceEvaluationScope) {
        this.cameraTraceEvaluationScope = cameraTraceEvaluationScope;
    }
}
