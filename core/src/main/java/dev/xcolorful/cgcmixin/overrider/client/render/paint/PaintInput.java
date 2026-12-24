package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import dev.xcolorful.cgcmixin.overrider.client.paint.PaintConfig;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintParameters;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintPbr;

/** Prepared composition inputs shared by formal and preview textures. */
@NeedHumanReview
@PureAiGenerated
record PaintInput(PaintConfig.Surface config, PaintResources.Surface surface,
                 PaintResources.Recipe recipe, PaintParameters.Resolved parameters) {
    @NeedHumanReview
    @PureAiGenerated
    int width() {
        return surface.width();
    }

    @NeedHumanReview
    @PureAiGenerated
    int height() {
        return surface.height();
    }

    @NeedHumanReview
    @PureAiGenerated
    int[] compose() {
        return surface.owner().compose(this);
    }

    @NeedHumanReview
    @PureAiGenerated
    int[] composePbr(boolean normal) {
        return surface.owner().composePbr(this, normal);
    }

    @NeedHumanReview
    @PureAiGenerated
    boolean hasPatternPbr() {
        for (int i = 0; i < 3; i++) {
            var channel = recipe.config().channel(i);
            if (parameters.channel(i) != null && channel != null && channel.pbr() != null) return true;
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    PaintResources.Base base() {
        var base = surface.base(recipe.config().base());
        return base == null || base.image().failed ? null : base;
    }

    @NeedHumanReview
    @PureAiGenerated
    PaintPbr.Sources pbr() {
        var base = base();
        return PaintPbr.select(surface.original(), base == null ? null : base.pbr(),
                surface.pbr(), recipe.config().switchPbr());
    }
}
