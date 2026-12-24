package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import net.minecraft.resources.ResourceLocation;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Opaque equality identities for composite external-mesh materials. */
@NeedHumanReview
@PureAiGenerated
final class PaintMaterialKeys {
    private static final int MAX_ENTRIES = 1024;
    private static final Map<List<ResourceLocation>, ResourceLocation> keys = new LinkedHashMap<>(16, .75f, true);
    private static long sequence;

    private PaintMaterialKeys() {}

    @NeedHumanReview
    @PureAiGenerated
    static ResourceLocation resolve(List<ResourceLocation> materials) {
        return keys.computeIfAbsent(List.copyOf(materials), ignored ->
                new ResourceLocation("cgcmoverrider", "paint/material/" + sequence++));
    }

    @NeedHumanReview
    @PureAiGenerated
    static void trim() {
        if (keys.size() <= MAX_ENTRIES) return;
        PaintExternalOwners.clear();
        var iterator = keys.keySet().iterator();
        while (keys.size() > MAX_ENTRIES) {
            iterator.next();
            iterator.remove();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    static void removeTextures(Collection<PaintEntry> entries) {
        Set<ResourceLocation> removed = new HashSet<>();
        entries.forEach(entry -> removed.add(entry.location()));
        keys.keySet().removeIf(materials -> materials.stream().anyMatch(removed::contains));
    }

    @NeedHumanReview
    @PureAiGenerated
    static void clear() {
        if (!keys.isEmpty()) PaintExternalOwners.clear();
        keys.clear();
        sequence = 0;
    }
}
