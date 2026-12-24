package dev.xcolorful.cgcmixin.overrider.client.render.paint;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.xcolorful.cgcmixin.overrider.client.paint.PaintPbr;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.AbstractTexture;

/** The actual GL owner tracked by the optional renderer's texture registry. */
@NeedHumanReview
@PureAiGenerated
public final class PaintResidentTexture extends DynamicTexture {
    private final PaintPbr.Sources pbr;
    private Uploaded normal, specular;
    private Runnable pbrRequest;

    PaintResidentTexture(PaintTexture.Prepared pixels, Runnable pbrRequest) {
        super(pixels.color());
        this.pbr = pixels.pbr();
        this.pbrRequest = pbrRequest;
        // DynamicTexture has uploaded the image; only the GL texture is needed afterward.
        setPixels(null);
        boolean complete = false;
        try {
            if (pixels.normal() != null) normal = new Uploaded(pixels.normal());
            if (pixels.specular() != null) specular = new Uploaded(pixels.specular());
            complete = true;
        } finally {
            if (!complete) close();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public void requestPbr() {
        if (pbrRequest != null) {
            pbrRequest.run();
            pbrRequest = null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public PaintPbr.Sources pbr() {
        return pbr;
    }

    @NeedHumanReview
    @PureAiGenerated
    public AbstractTexture normal() { return normal; }
    @NeedHumanReview
    @PureAiGenerated
    public AbstractTexture specular() { return specular; }

    @NeedHumanReview
    @PureAiGenerated
    @Override public void setFilter(boolean blur, boolean mipmap) {
        super.setFilter(blur, mipmap);
        if (normal != null) normal.setFilter(blur, mipmap);
        if (specular != null) specular.setFilter(blur, mipmap);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override public void close() {
        // DynamicTexture.close skips releaseId when its CPU image is already absent.
        super.close();
        releaseId();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override public void releaseId() {
        if (!RenderSystem.isOnRenderThread()) {
            RenderSystem.recordRenderCall(this::releaseId);
            return;
        }
        super.releaseId();
        if (normal != null) normal.close();
        if (specular != null) specular.close();
    }

    /** Generated maps share the resident's lifetime and release their upload buffers immediately. */
    @NeedHumanReview
    @PureAiGenerated
    private static final class Uploaded extends DynamicTexture {
        Uploaded(NativeImage image) {
            super(image);
            setPixels(null);
        }
        @NeedHumanReview
        @PureAiGenerated
        @Override public void close() {
                releaseId();
        }
    }
}
