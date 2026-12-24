package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;

import java.util.List;

/**
 * F21 校验后的不可变运行时屏幕画面定义。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：不可变 Feed 定义"})
public record SurfaceDefinition(int width, int height, int fps, Camera camera, Hud hud) {

    @NeedHumanReview
    @PureAiGenerated
    public record Camera(String space, double x, double y, double z, float yaw, float pitch,
                         float roll, float fov, float distance, String vision, boolean shaders) {
        @NeedHumanReview
        @PureAiGenerated
        static Camera copyOf(SurfaceConfig.Camera source) {
            if (source == null) {
                return null;
            }
            SurfaceConfig.validateCamera(source);
            return new Camera(source.space, source.position[0], source.position[1], source.position[2],
                    source.yaw, source.pitch, source.roll, source.fov, source.distance,
                    source.vision, source.shaders);
        }

        @NeedHumanReview
        @PureAiGenerated
        public Camera withValues(String space, Double x, Double y, Double z, Float yaw, Float pitch,
                                 Float roll, Float fov, Float distance, String vision, Boolean shaders) {
            return new Camera(
                    space == null ? this.space : space,
                    x == null ? this.x : x,
                    y == null ? this.y : y,
                    z == null ? this.z : z,
                    yaw == null ? this.yaw : yaw,
                    pitch == null ? this.pitch : pitch,
                    roll == null ? this.roll : roll,
                    fov == null ? this.fov : fov,
                    distance == null ? this.distance : distance,
                    vision == null ? this.vision : vision,
                    shaders == null ? this.shaders : shaders);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public record Element(String text, String image, String anchor, String pivot,
                          double x, double y, float scale, int width, int height) {
    }

    @NeedHumanReview
    @PureAiGenerated
    public record Hud(int width, int height, String fit, List<Element> elements) {
        public Hud {
            elements = List.copyOf(elements);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SurfaceDefinition fromConfig(String id, SurfaceConfig.Feed source) {
        SurfaceConfig.validateFeed(id, source);
        var hud = source.hud;
        return new SurfaceDefinition(source.width, source.height, source.fps, Camera.copyOf(source.camera),
                new Hud(hud.width, hud.height, hud.fit, hud.elements.stream().map(e ->
                        new Element(e.text, e.image, SurfaceConfig.anchor(e.anchor),
                                SurfaceConfig.anchor(e.pivot), e.x, e.y, e.scale, e.width, e.height)).toList()));
    }
}
