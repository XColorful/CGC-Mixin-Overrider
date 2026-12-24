package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import dev.xcolorful.cgcmixin.overrider.client.paint.PaintParameters;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

/** Stable formal identities survive GPU eviction; entry limits and reloads remove them. */
@NeedHumanReview
@PureAiGenerated
final class PaintTextureCache {
    private static final Map<Key, PaintEntry> entries = new HashMap<>();
    private static long sequence;

    private PaintTextureCache() {}

    @NeedHumanReview
    @PureAiGenerated
    private record Key(long epoch, String kind, ResourceLocation display, ResourceLocation model,
                       ResourceLocation original, ResourceLocation mask, ResourceLocation recipe,
                       PaintParameters.Resolved parameters) {}

    @NeedHumanReview
    @PureAiGenerated
    static ResourceLocation resolve(String kind, ResourceLocation display, ResourceLocation model,
                                    ResourceLocation original, ResourceLocation mask,
                                    ResourceLocation recipe, PaintInput input) {
        Key key = new Key(PaintResources.epoch(), kind, display, model, original, mask, recipe, input.parameters());
        PaintEntry entry = entries.computeIfAbsent(key, ignored -> PaintEntry.create(
                new ResourceLocation("cgcmoverrider", "paint/generated/" + sequence++), input));
        entry.texture().touch();
        return entry.location();
    }

    @NeedHumanReview
    @PureAiGenerated
    static Collection<PaintEntry> entries() {
        return entries.values();
    }

    @NeedHumanReview
    @PureAiGenerated
    static void remove(Collection<PaintEntry> expired) {
        if (expired.isEmpty()) return;
        PaintExternalOwners.clear();
        entries.values().removeAll(expired);
        expired.forEach(PaintEntry::close);
        PaintMaterialKeys.removeTextures(expired);
    }

    @NeedHumanReview
    @PureAiGenerated
    static void clear() {
        remove(new ArrayList<>(entries.values()));
        sequence = 0;
    }
}

@NeedHumanReview
@PureAiGenerated
record PaintEntry(ResourceLocation location, PaintTexture texture) {
    @NeedHumanReview
    @PureAiGenerated
    static PaintEntry create(ResourceLocation location, PaintInput input) {
        PaintTexture texture = new PaintTexture(input);
        Minecraft.getInstance().getTextureManager().register(location, texture);
        return new PaintEntry(location, texture);
    }

    @NeedHumanReview
    @PureAiGenerated
    void close() {
        texture.close();
        Minecraft.getInstance().getTextureManager().release(location);
    }
}
