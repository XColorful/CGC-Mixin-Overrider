package dev.xcolorful.cgcmixin.overrider.client.sound;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtrasNbt;
import dev.xcolorful.cgcmixin.overrider.core.underbarrel.GunUnderBarrelResolver;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.api.sound.gun.GunSoundType;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * F25 声音播放钩子（对应上游 {@code MixinSoundPlayManager} 的自定义声音替换逻辑）。
 * <p>
 * CGC 的所有枪械/动画声音最终都进入 {@code SoundPlayManager#playClientSound}，
 * 这里在该入口统一解析：
 * <ol>
 *     <li>内置规则：主手枪械已安装下挂枪且未切换到下挂枪时，若当前传入的 gun sound
 *     来自下挂/错误 display，则用原始 display 的同类型声音替换（与上游一致）；</li>
 *     <li>外部通过 {@link #registerReplacement(SoundReplacement)} 注册的替换器按注册顺序依次应用。</li>
 * </ol>
 */
@NeedHumanReview
@PureAiGenerated
public final class SoundReplacementHooks {

    /**
     * 自定义声音替换器：返回 {@code null} 表示不替换。
     */
    @NeedHumanReview
    @PureAiGenerated
    public interface SoundReplacement {
        @Nullable ResourceLocation replace(@Nullable ResourceLocation original, @Nullable Entity entity);
    }

    private static final List<SoundReplacement> REPLACEMENTS = new CopyOnWriteArrayList<>();

    private SoundReplacementHooks() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerReplacement(SoundReplacement replacement) {
        if (replacement != null && !REPLACEMENTS.contains(replacement)) {
            REPLACEMENTS.add(replacement);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void unregisterReplacement(SoundReplacement replacement) {
        if (replacement != null) {
            REPLACEMENTS.remove(replacement);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        REPLACEMENTS.clear();
    }

    /**
     * 解析最终用于播放的声音位置；无替换时返回原值。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ResourceLocation resolveSoundLocation(@Nullable ResourceLocation original,
                                                                  @Nullable Entity entity) {
        if (original == null) {
            return null;
        }
        ResourceLocation current = resolveUnderBarrelSound(original, entity);
        for (SoundReplacement replacement : REPLACEMENTS) {
            ResourceLocation replaced = replacement.replace(current, entity);
            if (replaced != null) {
                current = replaced;
            }
        }
        return current;
    }

    /**
     * 上游规则：主手枪械安装下挂枪且未使用下挂枪时，优先取原始 gun display 的同类声音。
     * 在 CGC 中未使用下挂枪时当前 display 即原始 display，因此大多数情况下不会改变结果，
     * 仅在两者不一致时生效。
     */
    @NeedHumanReview
    @PureAiGenerated
    private static ResourceLocation resolveUnderBarrelSound(ResourceLocation original, @Nullable Entity entity) {
        if (!(entity instanceof net.minecraft.world.entity.LivingEntity living)) {
            return original;
        }
        ItemStack item = living.getMainHandItem();
        if (item.isEmpty() || IGunGetter.fromItemStack(item) == null) {
            return original;
        }
        if (GunUnderBarrelResolver.getValidUnderBarrel(item) == null
                || GunExtrasNbt.getUsingUnderBarrel(item)) {
            return original;
        }
        GunDisplayInstance current = ClientResourceApi.getGunDisplayInstance(item);
        if (current == null) {
            return original;
        }
        ResourceLocation originalDisplayLocation = GunUnderBarrelResolver.getOriginalDisplayLocation(item);
        GunDisplayInstance originalDisplay = ClientResourceApi.getGunDisplayInstance(
                originalDisplayLocation, GunUnderBarrelResolver.getBaseGunLocation(item));
        if (originalDisplay == null || originalDisplay == current) {
            return original;
        }
        for (GunSoundType type : GunSoundType.values()) {
            ResourceLocation currentSound = current.getGunSound(type);
            if (original.equals(currentSound)) {
                ResourceLocation replacement = originalDisplay.getGunSound(type);
                return replacement != null ? replacement : original;
            }
        }
        return original;
    }
}
