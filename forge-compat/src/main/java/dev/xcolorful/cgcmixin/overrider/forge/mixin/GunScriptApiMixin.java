package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.script.GunScriptApiCommon;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.script.context.GunScriptApi;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * 为 CGC {@link GunScriptApi} 补充 F11 Lua 可调用扩展方法（对应上游
 * {@code MixinModernKineticGunScriptAPI}）：计分板变量、信号、NBT {@code Extras} 读写、
 * 临时弹药/下挂状态、时间与散布/后坐力乘数读取，以及窗口尺寸。
 * <p>
 * {@code parseExpression} / {@code modify} / {@code storeLockingTarget} 保留 F12/F13/F14 接入点。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunScriptApi.class, remap = false)
public abstract class GunScriptApiMixin {

    @Shadow
    protected @Nullable ILivingShooter iLivingShooter;
    @Shadow
    protected @Nullable LivingEntity livingShooter;
    @Shadow
    protected IGun iGun;
    @Shadow
    protected ItemStack gunItem;

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getReloadTimeModifier() {
        return GunExtrasNbt.getReloadTimeModifier(this.livingShooter, this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getBoltTimeModifier() {
        return GunExtrasNbt.getBoltTimeModifier(this.livingShooter, this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int getPlayerScoreInt(String scoreName) {
        return GunScriptApiCommon.getPlayerScoreInt(this.livingShooter, scoreName);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getPlayerScoreFloat(String scoreName) {
        return GunScriptApiCommon.getPlayerScoreFloat(this.livingShooter, scoreName);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public String getPlayerScoreString(String scoreName) {
        return GunScriptApiCommon.getPlayerScoreString(this.livingShooter, scoreName);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public boolean setPlayerScoreInt(String scoreName, int value) {
        return GunScriptApiCommon.setPlayerScoreInt(this.livingShooter, scoreName, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public boolean setPlayerScoreFloat(String scoreName, float value) {
        return GunScriptApiCommon.setPlayerScoreFloat(this.livingShooter, scoreName, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public boolean setPlayerScoreString(String scoreName, String value) {
        return GunScriptApiCommon.setPlayerScoreString(this.livingShooter, scoreName, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public boolean dispatchSignal(String signal, int duration) {
        return GunScriptApiCommon.dispatchSignal(this.livingShooter, signal, duration);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public @Nullable String parseExpression(String expression) {
        return GunScriptApiCommon.parseExpression(this.livingShooter, expression);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void refreshVariable(String variable) {
        GunScriptApiCommon.refreshVariable(this.livingShooter, variable);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void refreshAllVariable() {
        GunScriptApiCommon.refreshAllVariable(this.livingShooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void modify(String name, String action, String expression) {
        GunScriptApiCommon.modify(this.livingShooter, name, action, expression);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void storeLockingTarget() {
        GunScriptApiCommon.storeLockingTarget(this.livingShooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int getWindowWidth() {
        return this.livingShooter != null && this.livingShooter.level().isClientSide
                ? GunScriptApiCommon.getWindowWidth() : 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int getWindowHeight() {
        return this.livingShooter != null && this.livingShooter.level().isClientSide
                ? GunScriptApiCommon.getWindowHeight() : 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int getGuiScaledWidth() {
        return this.livingShooter != null && this.livingShooter.level().isClientSide
                ? GunScriptApiCommon.getGuiScaledWidth() : 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int getGuiScaledHeight() {
        return this.livingShooter != null && this.livingShooter.level().isClientSide
                ? GunScriptApiCommon.getGuiScaledHeight() : 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public double getGuiScale() {
        return this.livingShooter != null && this.livingShooter.level().isClientSide
                ? GunScriptApiCommon.getGuiScale() : 0.0;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getRPMModifier() {
        return GunExtrasNbt.getRpmModifier(this.livingShooter, this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getAimTimeModifier() {
        return GunExtrasNbt.getAimTimeModifier(this.livingShooter, this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getDrawTimeModifier() {
        return GunExtrasNbt.getDrawTimeModifier(this.livingShooter, this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getJumpSpreadModifier() {
        return GunExtrasNbt.getJumpSpreadModifier(this.livingShooter, this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getRecoilModifier() {
        return GunScriptApiCommon.getRecoilModifier(this.livingShooter, this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getSpreadModifier() {
        return GunScriptApiCommon.getSpreadModifier(this.livingShooter, this.gunItem);
    }

    // --------Extras NBT access--------

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public CompoundTag getGunExtrasTag() {
        return GunScriptApiCommon.getGunExtrasTag(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public CompoundTag getPlayerExtrasTag() {
        return GunScriptApiCommon.getPlayerExtrasTag(this.livingShooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getGunExtraFloat(String key, float defaultValue) {
        return GunScriptApiCommon.getGunExtraFloat(this.gunItem, key, defaultValue);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int getGunExtraInt(String key, int defaultValue) {
        return GunScriptApiCommon.getGunExtraInt(this.gunItem, key, defaultValue);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public String getGunExtraString(String key) {
        return GunScriptApiCommon.getGunExtraString(this.gunItem, key);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public boolean getGunExtraBoolean(String key, boolean defaultValue) {
        return GunScriptApiCommon.getGunExtraBoolean(this.gunItem, key, defaultValue);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void setGunExtraFloat(String key, float value) {
        GunScriptApiCommon.setGunExtraFloat(this.livingShooter, this.gunItem, key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void setGunExtraInt(String key, int value) {
        GunScriptApiCommon.setGunExtraInt(this.gunItem, key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void setGunExtraString(String key, @Nullable String value) {
        GunScriptApiCommon.setGunExtraString(this.gunItem, key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void setGunExtraBoolean(String key, boolean value) {
        GunScriptApiCommon.setGunExtraBoolean(this.livingShooter, this.gunItem, key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void removeGunExtra(String key) {
        GunScriptApiCommon.removeGunExtra(this.livingShooter, this.gunItem, key);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public boolean getUsingUnderBarrel() {
        return GunScriptApiCommon.getUsingUnderBarrel(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void setUsingUnderBarrel(boolean value) {
        GunScriptApiCommon.setUsingUnderBarrel(this.livingShooter, this.gunItem, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public String getCurrentExtraAmmoId() {
        return GunScriptApiCommon.getCurrentExtraAmmoId(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void setCurrentExtraAmmoId(@Nullable String ammoId) {
        GunScriptApiCommon.setCurrentExtraAmmoId(this.livingShooter, this.gunItem, ammoId);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public String getCurrentAmmoId() {
        return GunScriptApiCommon.getCurrentAmmoId(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int getCurrentAmmoAmount() {
        return GunScriptApiCommon.getCurrentAmmoAmount(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public @Nullable Object getAvailableAmmoIds() {
        return GunScriptApiCommon.getAvailableAmmoIdsLuaTable(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int getConsumableAmmoCount() {
        return GunScriptApiCommon.getConsumableAmmoCount(this.iLivingShooter, this.livingShooter, this.iGun, this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int consumeAmmoOnce() {
        return GunScriptApiCommon.consumeAmmoOnce(this.iLivingShooter, this.livingShooter, this.iGun, this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public int getOverrideBulletAmount() {
        return GunScriptApiCommon.getOverrideBulletAmount(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void setOverrideBulletAmount(int value) {
        GunScriptApiCommon.setOverrideBulletAmount(this.livingShooter, this.gunItem, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public CompoundTag getUnderBarrelRootTag() {
        return GunScriptApiCommon.getUnderBarrelRootTag(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public CompoundTag getOrCreateUnderBarrelRootTag() {
        return GunScriptApiCommon.getOrCreateUnderBarrelRootTag(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void deleteUnderBarrelRootTag() {
        GunScriptApiCommon.deleteUnderBarrelRootTag(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public boolean hasUnderBarrel() {
        return GunScriptApiCommon.hasUnderBarrel(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public String getUnderBarrelGunId() {
        return GunScriptApiCommon.getUnderBarrelGunId(this.gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public float getPlayerExtraFloat(String key, float defaultValue) {
        return GunScriptApiCommon.getPlayerExtraFloat(this.livingShooter, key, defaultValue);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public String getPlayerExtraString(String key) {
        return GunScriptApiCommon.getPlayerExtraString(this.livingShooter, key);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public boolean getPlayerExtraBoolean(String key, boolean defaultValue) {
        return GunScriptApiCommon.getPlayerExtraBoolean(this.livingShooter, key, defaultValue);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void setPlayerExtraFloat(String key, float value) {
        GunScriptApiCommon.setPlayerExtraFloat(this.livingShooter, key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void setPlayerExtraBoolean(String key, boolean value) {
        GunScriptApiCommon.setPlayerExtraBoolean(this.livingShooter, key, value);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Unique
    public void setPlayerExtraString(String key, @Nullable String value) {
        GunScriptApiCommon.setPlayerExtraString(this.livingShooter, key, value);
    }
}
