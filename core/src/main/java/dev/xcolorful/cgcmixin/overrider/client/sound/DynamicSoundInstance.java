package dev.xcolorful.cgcmixin.overrider.client.sound;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.sound.ResourceSound;
import dev.xcolorful.customgun.client.sound.ResourceSoundInstance;
import dev.xcolorful.customgun.core.init.registry.ModSounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.client.sounds.WeighedSoundEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * F25 动态音效实例（对应上游 {@code DynamicSoundInstance}）。
 * <p>
 * 复用 CGC 的 {@link ModSounds#GUN} 事件与 {@link ResourceSound} 路径重定向，
 * 声音文件从 CGC 的 {@code cgc_sounds}/{@code tacz_sounds} 目录解析。
 * 距离衰减与 {@link ResourceSoundInstance} 一致：{@code (baseVolume * (1 - dist/distance))^2}。
 */
@NeedHumanReview
@PureAiGenerated
public class DynamicSoundInstance extends AbstractTickableSoundInstance {

    private final SoundSource soundSource;
    private final float baseVolume;
    private final int distance;
    private final ResourceLocation soundName;
    private final boolean mono;
    private final @Nullable Entity entity;
    private boolean stopped;
    private @Nullable ResourceSound redirectedSound;

    public DynamicSoundInstance(SoundSource source, float volume, float pitch, int distance,
                                ResourceLocation soundName, boolean mono, Vec3 pos, @Nullable Entity entity) {
        super(ModSounds.GUN.get(), source, RandomSource.create());
        this.soundSource = source;
        this.baseVolume = Math.max(0.0f, volume);
        this.pitch = pitch;
        this.distance = Math.max(0, distance);
        this.soundName = soundName;
        this.mono = mono;
        this.entity = entity;
        this.x = pos.x;
        this.y = pos.y;
        this.z = pos.z;
        this.attenuation = Attenuation.NONE;
        this.volume = this.computeVolume();
    }

    @NeedHumanReview
    @PureAiGenerated
    public void setStop() {
        this.stopped = true;
        Minecraft.getInstance().getSoundManager().stop(this);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean isStopped() {
        return this.stopped;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public boolean canPlaySound() {
        return !this.stopped && (this.entity == null || !this.entity.isSilent());
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public void tick() {
        Entity tracked = this.entity;
        if (tracked == null) {
            return;
        }
        if (tracked.isRemoved() || tracked instanceof LivingEntity living && living.isDeadOrDying()) {
            this.setStop();
            return;
        }
        this.x = tracked.getX();
        this.y = tracked.getY();
        this.z = tracked.getZ();
        this.volume = this.computeVolume();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public @Nullable WeighedSoundEvents resolve(SoundManager soundManager) {
        WeighedSoundEvents events = super.resolve(soundManager);
        if (events != null) {
            ResourceLocation path = ResourceSoundInstance.getPathLocation(this.soundName);
            if (path != null) {
                Sound template = super.getSound();
                if (template != null) {
                    this.redirectedSound = new ResourceSound(path, path, template);
                    this.sound = this.redirectedSound;
                } else {
                    this.redirectedSound = null;
                }
            } else {
                this.redirectedSound = null;
            }
        } else {
            this.redirectedSound = null;
        }
        return events;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public Sound getSound() {
        return this.redirectedSound == null ? super.getSound() : this.redirectedSound;
    }

    @NeedHumanReview
    @PureAiGenerated
    public ResourceLocation getSoundName() {
        return this.soundName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int getDistance() {
        return this.distance;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean isMono() {
        return this.mono;
    }

    @NeedHumanReview
    @PureAiGenerated
    public SoundSource getSoundSource() {
        return this.soundSource;
    }

    @NeedHumanReview
    @PureAiGenerated
    private float computeVolume() {
        var player = Minecraft.getInstance().player;
        if (player == null) {
            return this.baseVolume;
        }
        float distanceFactor = this.distance > 0
                ? 1.0f - Math.min(1.0f, (float) Math.sqrt(player.distanceToSqr(this.x, this.y, this.z)) / this.distance)
                : 1.0f;
        float mixedVolume = this.baseVolume * distanceFactor;
        return mixedVolume * mixedVolume;
    }
}
