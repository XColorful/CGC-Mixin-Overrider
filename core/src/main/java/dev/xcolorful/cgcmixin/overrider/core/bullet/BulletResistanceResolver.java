package dev.xcolorful.cgcmixin.overrider.core.bullet;

import dev.xcolorful.cgcmixin.overrider.CgcmOverrider;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.config.ServerConfig;
import dev.xcolorful.cgcmixin.overrider.core.extras.BlockEntry;
import dev.xcolorful.cgcmixin.overrider.core.extras.BulletExtraHolder;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * 方块抗性表查询：先匹配子弹 {@code extras.block_table.table} 内联条目，再匹配服务端配置
 * {@code blockResistanceTable} 全局条目；键支持方块 ID 与 {@code #} 开头的方块标签。
 * <p>
 * 对应上游 {@code BulletExtraHolder.getBlockResistance} 与 {@code BulletManager.reloadBlockResistanceTable}；
 * 全局配置按配置列表内容缓存，配置重载后自动重建。
 */
@NeedHumanReview
@PureAiGenerated
public final class BulletResistanceResolver {

    private static volatile List<String> cachedConfigSource;
    private static volatile List<ResolvedEntry> cachedGlobalEntries = List.of();

    private BulletResistanceResolver() {
    }

    /**
     * 单条解析结果：恰好持有方块 ID 或方块标签之一。
     */
    @NeedHumanReview
    @PureAiGenerated
    private record ResolvedEntry(@Nullable ResourceLocation blockLocation,
                                 @Nullable TagKey<Block> tag,
                                 BlockResistanceData data) {

        @NeedHumanReview
        @PureAiGenerated
        private boolean matches(BlockState state) {
            if (this.tag != null) {
                return state.is(this.tag);
            }
            if (this.blockLocation != null) {
                return this.blockLocation.equals(CustomGun.getMcRegistry().getBlockRl(state.getBlock()));
            }
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable BlockResistanceData resolve(BulletExtraHolder extras, BlockState state) {
        for (BlockEntry entry : extras.resistanceTable().entries()) {
            ResolvedEntry resolved = resolveEntry(entry.key(), entry.resistance(), entry.destroyable(),
                    entry.showParticle(), entry.accumulateDamage(), entry.deflectable(), entry.bypassGlobalDestroyLimit());
            if (resolved != null && resolved.matches(state)) {
                return resolved.data();
            }
        }
        for (ResolvedEntry entry : getGlobalEntries()) {
            if (entry.matches(state)) {
                return entry.data();
            }
        }
        return null;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<ResolvedEntry> getGlobalEntries() {
        List<String> source = ServerConfig.getBlockResistanceTable();
        List<String> cachedSource = cachedConfigSource;
        List<ResolvedEntry> cached = cachedGlobalEntries;
        if (cachedSource != null && cachedSource.equals(source)) {
            return cached;
        }
        List<ResolvedEntry> entries = new ArrayList<>();
        for (String line : source) {
            if (line == null) {
                continue;
            }
            String cleaned = line.replace(" ", "");
            String[] parts = cleaned.split(",");
            if (parts.length != 6) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Invalid blockResistanceTable entry '{}': expected 6 comma-separated fields", line);
                continue;
            }
            Integer resistance = parseIntOrNull(parts[1]);
            Boolean destroyable = parseStrictBoolean(parts[2]);
            Boolean showParticle = parseStrictBoolean(parts[3]);
            Boolean accumulateDamage = parseStrictBoolean(parts[4]);
            Boolean deflectable = parseStrictBoolean(parts[5]);
            if (resistance == null || destroyable == null || showParticle == null
                    || accumulateDamage == null || deflectable == null) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Invalid blockResistanceTable entry '{}': invalid number or boolean field", line);
                continue;
            }
            ResolvedEntry entry = resolveEntry(parts[0], resistance, destroyable, showParticle,
                    accumulateDamage, deflectable, false);
            if (entry == null) {
                CgcmOverrider.LOGGER.warn("[cgcmoverrider] Invalid blockResistanceTable entry '{}': invalid block key '{}'", line, parts[0]);
                continue;
            }
            entries.add(entry);
        }
        cachedConfigSource = new ArrayList<>(source);
        cachedGlobalEntries = List.copyOf(entries);
        return cachedGlobalEntries;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable ResolvedEntry resolveEntry(@Nullable String key, int resistance,
                                                        boolean destroyable, boolean showParticle,
                                                        boolean accumulateDamage, boolean deflectable,
                                                        boolean bypassGlobalDestroyLimit) {
        if (key == null) {
            return null;
        }
        String trimmed = key.trim();
        if (trimmed.isEmpty()) {
            return null;
        }
        boolean isTag = trimmed.startsWith("#");
        String identifier = isTag ? trimmed.substring(1) : trimmed;
        var location = CustomGun.getMcRegistry().createResourceLocation(identifier);
        if (location == null) {
            return null;
        }
        BlockResistanceData data = new BlockResistanceData(resistance, destroyable, showParticle,
                accumulateDamage, deflectable, bypassGlobalDestroyLimit);
        if (isTag) {
            return new ResolvedEntry(null, TagKey.create(Registries.BLOCK, location), data);
        }
        return new ResolvedEntry(location, null, data);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Integer parseIntOrNull(String value) {
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Boolean parseStrictBoolean(String value) {
        if ("true".equals(value)) {
            return Boolean.TRUE;
        }
        if ("false".equals(value)) {
            return Boolean.FALSE;
        }
        return null;
    }
}
