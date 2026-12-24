package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonWriter;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.AttachmentExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.ExtrasCapture;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.IndexExtraHolder;
import dev.xcolorful.cgcmixin.overrider.core.extras.PojoExtrasHolder;
import dev.xcolorful.customgun.core.resource.ResourcePojo;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.io.IOException;

/**
 * 在所有 CGC {@code ResourcePojo} 上挂载扩展数据字段，并接管 {@code extras} 与索引元数据
 * 自定义键的读取与回写，保证 CGC 资源同步可原样传输这些字段。
 * <p>
 * 注意：CGC 的各具体 Pojo 在流式反序列化中对静态 {@code PARSER} 调用 {@code readCustomKey}，
 * 因此这里只负责把读到的自定义键暂存到 {@link ExtrasCapture} 的解析帧，由各类型 Mixin
 * 在 {@code fromJsonReader} 返回时挂载到真正的新 Pojo 上。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = ResourcePojo.class, remap = false)
public abstract class ResourcePojoMixin implements PojoExtrasHolder {

    @Unique
    private @Nullable GunExtraHolder cgcmoverrider$gunExtras;
    @Unique
    private @Nullable AttachmentExtraHolder cgcmoverrider$attachmentExtras;
    @Unique
    private @Nullable BulletExtraHolder cgcmoverrider$bulletExtras;
    @Unique
    private @Nullable IndexExtraHolder cgcmoverrider$indexExtras;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "readCustomKey", at = @At("HEAD"), cancellable = true, remap = false)
    private void cgcmoverrider$readCustomKey(JsonReader reader, String key, CallbackInfoReturnable<Boolean> cir) throws IOException {
        if (ExtrasCapture.captureCustomKey(this, key, reader)) {
            cir.setReturnValue(true);
            cir.cancel();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "writeCustomValue", at = @At("TAIL"), remap = false)
    private void cgcmoverrider$writeCustomValue(JsonWriter writer, CallbackInfo ci) {
        ExtrasCapture.writeCustomValue(this, writer);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable GunExtraHolder getOverriderGunExtras() {
        return this.cgcmoverrider$gunExtras;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void setOverriderGunExtras(@Nullable GunExtraHolder extras) {
        this.cgcmoverrider$gunExtras = extras;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable AttachmentExtraHolder getOverriderAttachmentExtras() {
        return this.cgcmoverrider$attachmentExtras;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void setOverriderAttachmentExtras(@Nullable AttachmentExtraHolder extras) {
        this.cgcmoverrider$attachmentExtras = extras;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable BulletExtraHolder getOverriderBulletExtras() {
        return this.cgcmoverrider$bulletExtras;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void setOverriderBulletExtras(@Nullable BulletExtraHolder extras) {
        this.cgcmoverrider$bulletExtras = extras;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable IndexExtraHolder getOverriderIndexExtras() {
        return this.cgcmoverrider$indexExtras;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void setOverriderIndexExtras(@Nullable IndexExtraHolder extras) {
        this.cgcmoverrider$indexExtras = extras;
    }
}
