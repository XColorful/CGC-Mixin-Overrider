package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.model.GunModelObject;
import dev.xcolorful.customgun.client.model.ModelObject;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.client.resource.instance.data.ClientAttachmentIndexInstance;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

/**
 * F21 模型面目标解析：在客户端资源重载后把显示 JSON 的 {@code faces} 绑定到
 * 枪械/附件模型的立方体面，并决定哪些模型需要禁用 CGC 静态烘焙以走动态面渲染。
 * <p>
 * 与上游差异：CGC 没有配件变体与槽位适配器索引，仅支持基础枪械/附件模型与 LOD。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：模型面绑定、动态判定与静态烘焙禁用查询"})
public final class ModelTargets {

    private static volatile boolean anyFaces;
    private static final Map<ModelObject, List<SurfaceConfig.Face>> BOUND_MODELS = new IdentityHashMap<>();
    private static volatile Map<ResourceLocation, List<SurfaceConfig.Face>> gunFaces = Map.of();
    private static volatile Map<ResourceLocation, List<SurfaceConfig.Face>> attachmentFaces = Map.of();

    private ModelTargets() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        anyFaces = false;
        BOUND_MODELS.clear();
        gunFaces = Map.of();
        attachmentFaces = Map.of();
        SurfaceBoneAnchor.clear();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void setFaces(Map<ResourceLocation, List<SurfaceConfig.Face>> guns,
                                Map<ResourceLocation, List<SurfaceConfig.Face>> attachments) {
        gunFaces = Map.copyOf(guns);
        attachmentFaces = Map.copyOf(attachments);
    }

    /**
     * 资源重载完成后，将已解析的面定义绑定到当前显示实例的模型对象上。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void refresh() {
        BOUND_MODELS.clear();
        boolean any = false;
        for (Map.Entry<ResourceLocation, GunDisplayInstance> entry
                : ClientResourceApi.getAllGunDisplayInstance()) {
            List<SurfaceConfig.Face> faces = gunFaces.getOrDefault(entry.getKey(), List.of());
            if (!faces.isEmpty()) {
                any = true;
            }
            GunModelObject model = entry.getValue().getGunModel();
            bind(model, faces);
            bind(entry.getValue().getGunModelLod(), faces);
        }
        for (Map.Entry<ResourceLocation, ClientAttachmentIndexInstance> entry
                : ClientResourceApi.getAllClientAttachmentIndexInstance()) {
            ClientAttachmentIndexInstance instance = entry.getValue();
            var displayLocation = instance.getPojo().getDisplayIndexLocation();
            List<SurfaceConfig.Face> faces = displayLocation == null
                    ? List.of() : attachmentFaces.getOrDefault(displayLocation, List.of());
            if (!faces.isEmpty()) {
                any = true;
            }
            bind(instance.getAttachmentModel(), faces);
            bind(instance.getAttachmentModelLod(), faces);
        }
        anyFaces = any;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void bind(@Nullable ModelObject model, List<SurfaceConfig.Face> faces) {
        if (model == null) {
            return;
        }
        if (faces.isEmpty()) {
            BOUND_MODELS.remove(model);
            return;
        }
        List<SurfaceConfig.Face> immutable = List.copyOf(faces);
        BOUND_MODELS.put(model, immutable);
        Map<String, Map<Integer, List<SurfaceConfig.Face>>> bindings = new HashMap<>();
        for (SurfaceConfig.Face face : immutable) {
            bindings.computeIfAbsent(face.bone, key -> new HashMap<>())
                    .computeIfAbsent(face.cube, key -> new ArrayList<>())
                    .add(face);
        }
        for (String bone : model.getIndexBones().keySet()) {
            BedrockPart part = model.getNode(bone);
            if (part == null) {
                continue;
            }
            Map<Integer, List<SurfaceConfig.Face>> cubes = bindings.getOrDefault(bone, Map.of());
            for (int index = 0; index < part.cubes.size(); index++) {
                if (part.cubes.get(index) instanceof SurfaceCubeAccess cube) {
                    cube.cgcmoverrider$bindSurfaceFaces(cubes.getOrDefault(index, List.of()));
                }
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean dynamic(ItemStack stack) {
        return dynamic(stack, ItemDisplayContext.NONE);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean dynamic(ItemStack stack, ItemDisplayContext context) {
        if (!anyFaces || SurfaceRenderer.secondaryPass()) {
            return false;
        }
        boolean boneFaces = SurfaceBoneAnchor.mainFirstPerson(stack, context);
        @Nullable IGun gun = IGunGetter.fromItemStack(stack);
        if (gun == null) {
            return attachmentDynamic(stack, boneFaces);
        }
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(stack);
        if (display != null && activeFaces(display.getGunModel(), boneFaces)) {
            return true;
        }
        for (var type : dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory.values()) {
            if (type == dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory.NONE) {
                continue;
            }
            ItemStack attachment = gun.getAttachment(stack, type);
            if (attachment.isEmpty()) {
                attachment = gun.getBuiltinAttachment(stack, type);
            }
            if (attachmentDynamic(attachment, boneFaces)) {
                return true;
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean attachmentDynamic(ItemStack stack, boolean boneFaces) {
        @Nullable IAttachment attachment = IAttachmentGetter.fromItemStack(stack);
        if (attachment == null) {
            return false;
        }
        var location = attachment.getAttachmentLocation(stack);
        ClientAttachmentIndexInstance index = ClientResourceApi.getClientAttachmentIndexInstance(location);
        if (index == null) {
            return false;
        }
        return activeFaces(index.getAttachmentModel(), boneFaces)
                || activeFaces(index.getAttachmentModelLod(), boneFaces);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean activeFaces(@Nullable ModelObject model, boolean boneFaces) {
        if (model == null) {
            return false;
        }
        List<SurfaceConfig.Face> faces = BOUND_MODELS.get(model);
        if (faces == null) {
            return false;
        }
        for (SurfaceConfig.Face face : faces) {
            SurfaceFeed feed = SurfaceEngine.feed(face.feed);
            if (feed != null && (boneFaces || !feed.boneCamera())) {
                return true;
            }
        }
        return false;
    }

    /**
     * 模型含活跃屏幕面时禁用 CGC 整模/分块静态烘焙，改走即时顶点管线以每帧采样动态纹理。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean shouldDisableBake(@Nullable ModelObject model) {
        if (!anyFaces || SurfaceRenderer.secondaryPass()) {
            return false;
        }
        return activeFaces(model, SurfaceBoneAnchor.firstPersonDraw());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean anyFaces() {
        return anyFaces;
    }
}
