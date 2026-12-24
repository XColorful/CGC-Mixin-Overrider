package dev.xcolorful.cgcmixin.overrider.core.missile;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.cgcmixin.overrider.core.extras.Extras;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraHolder;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.entity.IGunProjectile;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.function.Predicate;

/**
 * F09 导弹干扰规则解析（对应上游 {@code MissileJammingRules}）：
 * 解析全局 {@code ServerConfig.jammingEntities} 与枪械 {@code extras.jamming_entities}，
 * 全局规则优先匹配（即使效率为 0），局部规则仅对未被全局规则匹配的实体生效。
 * <p>
 * 规则行格式：{@code entity_type_or_#tag,efficiency,radius}。
 */
@NeedHumanReview
@PureAiGenerated
public final class MissileJammingRules {

    /**
     * 单条干扰规则。
     */
    @NeedHumanReview
    @PureAiGenerated
    public record Rule(String key, Predicate<Entity> matches, double efficiency, double radius) {
    }

    private static final Map<GunData, List<Rule>> LOCAL_CACHE = Collections.synchronizedMap(new WeakHashMap<>());
    private static volatile List<String> lastGlobalLines = Collections.emptyList();
    private static volatile List<Rule> globalRules = Collections.emptyList();

    private MissileJammingRules() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static synchronized void clearCaches() {
        LOCAL_CACHE.clear();
        lastGlobalLines = Collections.emptyList();
        globalRules = Collections.emptyList();
    }

    /**
     * 获取当前全局规则（配置列表变化时重新解析）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static List<Rule> getGlobalRules() {
        List<String> lines = ServerConfig.getJammingEntities();
        if (!lines.equals(lastGlobalLines)) {
            synchronized (MissileJammingRules.class) {
                lines = ServerConfig.getJammingEntities();
                if (!lines.equals(lastGlobalLines)) {
                    lastGlobalLines = List.copyOf(lines);
                    globalRules = Collections.unmodifiableList(parseRules(lines));
                }
            }
        }
        return globalRules;
    }

    /**
     * 解析导弹当前使用的干扰规则：先应用全局规则，再合并枪械局部规则。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static List<Rule> resolve(IGunProjectile iGunProjectile, Entity gunProjectile) {
        List<Rule> global = getGlobalRules();
        GunData gunData = resolveGunData(iGunProjectile, gunProjectile);
        if (gunData == null) {
            return global;
        }
        List<Rule> local = LOCAL_CACHE.computeIfAbsent(gunData, MissileJammingRules::getLocalRules);
        if (local.isEmpty()) {
            return global;
        }
        List<Rule> merged = new ArrayList<>(global);
        for (Rule localRule : local) {
            Predicate<Entity> localMatches = localRule.matches();
            merged.add(new Rule(localRule.key(), entity -> {
                if (!localMatches.test(entity)) {
                    return false;
                }
                for (Rule globalRule : global) {
                    if (globalRule.matches().test(entity)) {
                        return false;
                    }
                }
                return true;
            }, localRule.efficiency(), localRule.radius()));
        }
        return Collections.unmodifiableList(merged);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable GunData resolveGunData(IGunProjectile iGunProjectile, Entity gunProjectile) {
        GunIndexInstance index = iGunProjectile.getGunIndexInstanceCache();
        if (index == null) {
            index = ResourceApi.getGunIndexInstance(iGunProjectile.getGunLocation(gunProjectile));
        }
        return index == null ? null : index.getGunData();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<Rule> getLocalRules(GunData gunData) {
        GunExtraHolder holder = Extras.getGunExtras(gunData);
        List<String> lines = holder.jammingEntities();
        if (lines == null || lines.isEmpty()) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(parseRules(lines));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<Rule> parseRules(List<String> lines) {
        Map<String, Rule> parsed = new LinkedHashMap<>();
        for (String line : lines) {
            Rule rule = parseRule(line);
            if (rule != null) {
                parsed.put(rule.key(), rule);
            }
        }
        return new ArrayList<>(parsed.values());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Rule parseRule(@Nullable String line) {
        if (line == null) {
            return null;
        }
        String[] parts = line.replace(" ", "").split(",", -1);
        if (parts.length != 3) {
            return null;
        }
        double efficiency;
        double radius;
        try {
            efficiency = Double.parseDouble(parts[1]);
            radius = Double.parseDouble(parts[2]);
        } catch (NumberFormatException ignored) {
            return null;
        }
        if (!Double.isFinite(efficiency) || !Double.isFinite(radius) || efficiency < 0.0 || radius < 0.0) {
            return null;
        }
        boolean tag = parts[0].startsWith("#");
        ResourceLocation id = ResourceLocation.tryParse(tag ? parts[0].substring(1) : parts[0]);
        if (id == null) {
            return null;
        }
        String key = (tag ? "#" : "") + id;
        if (tag) {
            TagKey<EntityType<?>> tagKey = TagKey.create(Registries.ENTITY_TYPE, id);
            return new Rule(key, entity -> entity.getType().is(tagKey), efficiency, radius);
        }
        EntityType<?> type = CustomGun.getMcRegistry().getEntityType(id);
        if (type == null) {
            return null;
        }
        return new Rule(key, entity -> entity.getType() == type, efficiency, radius);
    }
}
