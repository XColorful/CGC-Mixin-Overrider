package dev.xcolorful.cgcmixin.overrider.core.extras;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.resource.data.data.gun._BulletData;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Optional;

/**
 * 多弹种在 CGC 默认卸载/发射流程中传递当前弹种与弹丸数据的线程本地作用域。
 * <p>
 * CGC 的 {@code _DefaultGunInventory} / {@code _GunProjectileConstructor} 内部直接读取
 * {@code GunData#getAmmoLocation()} / {@code GunData#getBulletData()}，且没有可注入上下文的扩展点；
 * 这里通过 Mixin 在方法头尾压栈/弹栈，并用 {@code @Redirect} 读取栈顶，避免改动 CGC 源码。
 * <p>
 * 仅作用于服务端主线程；栈深度超过上限时自动清空，防止异常路径泄漏影响后续调用。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunAmmoScopes {

    private static final int MAX_DEPTH = 16;
    private static final ThreadLocal<Deque<ResourceLocation>> AMMO_LOCATION_SCOPE = ThreadLocal.withInitial(ArrayDeque::new);
    private static final ThreadLocal<Deque<Optional<_BulletData>>> BULLET_DATA_SCOPE = ThreadLocal.withInitial(ArrayDeque::new);

    private GunAmmoScopes() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void pushAmmoLocation(ResourceLocation ammoLocation) {
        Deque<ResourceLocation> deque = AMMO_LOCATION_SCOPE.get();
        if (deque.size() >= MAX_DEPTH) {
            deque.clear();
        }
        deque.push(ammoLocation);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void popAmmoLocation() {
        Deque<ResourceLocation> deque = AMMO_LOCATION_SCOPE.get();
        if (!deque.isEmpty()) {
            deque.pop();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ResourceLocation peekAmmoLocation(ResourceLocation fallback) {
        Deque<ResourceLocation> deque = AMMO_LOCATION_SCOPE.get();
        return deque.isEmpty() ? fallback : deque.peek();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void pushBulletData(@Nullable _BulletData bulletData) {
        Deque<Optional<_BulletData>> deque = BULLET_DATA_SCOPE.get();
        if (deque.size() >= MAX_DEPTH) {
            deque.clear();
        }
        deque.push(Optional.ofNullable(bulletData));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void popBulletData() {
        Deque<Optional<_BulletData>> deque = BULLET_DATA_SCOPE.get();
        if (!deque.isEmpty()) {
            deque.pop();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static _BulletData peekBulletData(_BulletData fallback) {
        Deque<Optional<_BulletData>> deque = BULLET_DATA_SCOPE.get();
        if (deque.isEmpty()) {
            return fallback;
        }
        return deque.peek().orElse(fallback);
    }
}
