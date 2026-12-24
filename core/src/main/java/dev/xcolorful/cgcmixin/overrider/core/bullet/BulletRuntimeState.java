package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Set;

/**
 * 单个枪射物的扩展弹道运行时状态（对应上游 {@code BulletExtraData} 中与 F08 相关的字段）：
 * 剩余穿透层数、伤害衰减系数、偏转次数、命中标记、近炸引信起爆参数与已穿透方块集合。
 */
@NeedHumanReview
@PureAiGenerated
public final class BulletRuntimeState {

    final int maxPenetration;
    int penetration;
    float damageFactor = 1.0f;
    int deflectionCount = 0;
    boolean impacted = false;
    boolean spawnEventFired = false;
    boolean discardEventFired = false;
    @Nullable Vec3 launchPosition;
    int launchTick = -1;
    boolean proximityFuzeArmed = false;
    final Set<Long> walkedBlocks = new HashSet<>();

    BulletRuntimeState(int penetration) {
        int clamped = Math.max(0, penetration);
        this.maxPenetration = clamped;
        this.penetration = clamped;
    }
}
