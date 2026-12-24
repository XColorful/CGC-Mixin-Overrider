package dev.xcolorful.cgcmixin.overrider.client.render.surface;

import dev.xcolorful.customgun.core.util.InventoryUtils;
import com.mojang.blaze3d.vertex.PoseStack;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.model.GunModelObject;
import dev.xcolorful.customgun.client.model.ModelObject;
import dev.xcolorful.customgun.client.model.bedrock.BedrockPart;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.client.resource.instance.data.ClientAttachmentIndexInstance;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * F21 骨骼相机锚点：使用第一人称枪模动画完成后的骨骼矩阵快照，计算与手部表现无关的
 * 眼睛空间相对位姿（对应上游 {@code SurfaceBoneAnchor}）。
 * <p>
 * 与上游差异：CGC 无配件变体与槽位适配器，仅遍历枪械模型与基础附件模型。
 */
@NeedHumanReview
@PureAiGenerated(comments = {"F21 屏幕画面系统：第一人称枪模骨骼相机锚点捕获、解析与位姿计算"})
public final class SurfaceBoneAnchor {

    private static final Map<String, Snapshot> SNAPSHOTS = new HashMap<>();
    private static final Map<String, Optional<Path>> PATHS = new HashMap<>();
    private static Equipment equipment;
    private static Equipment frameEquipment;
    private static long equipmentFrame = -1;
    private static boolean firstPersonDraw;

    private record Layer(ModelObject model, @Nullable String mount, float x, float y, float z) {
    }

    private record Equipment(LocalPlayer player, Object level, int slot,
                             GunModelObject model, List<Layer> layers) {
    }

    private record Path(List<BedrockPart> mount, Layer layer, List<BedrockPart> bone,
                        Matrix4f inverseRoot) {
    }

    private record Snapshot(long frame, Equipment equipment, String bone, Vec3 eye, Matrix4f relative) {
    }

    private SurfaceBoneAnchor() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void clear() {
        SNAPSHOTS.clear();
        PATHS.clear();
        equipment = null;
        frameEquipment = null;
        equipmentFrame = -1;
    }

    @NeedHumanReview
    @PureAiGenerated
    static void forget(@Nullable String id) {
        if (id == null) {
            SNAPSHOTS.clear();
        } else {
            SNAPSHOTS.remove(id);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean mainFirstPerson(ItemStack stack, ItemDisplayContext context) {
        Minecraft mc = Minecraft.getInstance();
        return mc.player != null && mc.level != null && context == mainHandContext(mc.player)
                && mc.options.getCameraType().isFirstPerson() && mc.getCameraEntity() == mc.player
                && IGunGetter.fromItemStack(stack) != null && !SurfaceRenderer.secondaryPass();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static ItemDisplayContext mainHandContext(LocalPlayer player) {
        return player.getMainArm() == HumanoidArm.RIGHT
                ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean beginDraw(ItemStack stack, ItemDisplayContext context, boolean firstPersonCall) {
        boolean previous = firstPersonDraw;
        firstPersonDraw = firstPersonCall && mainFirstPerson(stack, context);
        return previous;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void endDraw(boolean previous) {
        firstPersonDraw = previous;
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean firstPersonDraw() {
        return firstPersonDraw;
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean displays(SurfaceFeed feed) {
        return !feed.boneCamera() || firstPersonDraw && feed.cameraPose() != null;
    }

    /**
     * 在完整原生动画更新之后、根节点摇摆/ADS 变换之前调用一次。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void capture(ItemStack stack, LocalPlayer player, float partialTick,
                               ItemDisplayContext context, GunModelObject model) {
        if (!mainFirstPerson(stack, context) || player != Minecraft.getInstance().player) {
            return;
        }
        Set<String> requested = new HashSet<>();
        for (SurfaceFeed feed : SurfaceEngine.feeds()) {
            if (feed.boneCamera()) {
                requested.add(feed.id());
            }
        }
        SNAPSHOTS.keySet().retainAll(requested);
        if (requested.isEmpty()) {
            return;
        }
        Equipment current = equipment();
        if (current == null || current.model() != model) {
            clear();
            return;
        }
        if (!current.equals(equipment)) {
            SNAPSHOTS.clear();
            PATHS.clear();
            equipment = current;
        }
        Matrix4f eyeRotation = new Matrix4f()
                .rotateY((float) Math.toRadians(-player.getViewYRot(partialTick) - 180.0f))
                .rotateX((float) Math.toRadians(-player.getViewXRot(partialTick)));
        Vec3 eye = player.getEyePosition(partialTick);
        for (String id : requested) {
            SurfaceFeed feed = SurfaceEngine.feed(id);
            if (feed == null) {
                continue;
            }
            String name = feed.boneName();
            if (name == null) {
                SNAPSHOTS.remove(id);
                continue;
            }
            Path path = PATHS.computeIfAbsent(name, key -> Optional.ofNullable(resolve(current, key))).orElse(null);
            if (path == null) {
                SNAPSHOTS.remove(id);
                continue;
            }
            Matrix4f relative = new Matrix4f(eyeRotation).rotateZ((float) Math.PI).mul(path.inverseRoot());
            if (path.layer().mount() != null) {
                relative.mul(animated(path.mount())).translate(path.layer().x(), path.layer().y(), path.layer().z());
            }
            relative.mul(animated(path.bone())).rotateZ(-(float) Math.PI);
            if (!relative.isFinite() || Math.abs(relative.determinant3x3()) < 1e-8f) {
                SNAPSHOTS.remove(id);
                continue;
            }
            SNAPSHOTS.put(id, new Snapshot(SurfaceEngine.frame(), current, name, eye, relative));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    static @Nullable SurfaceCameraPose pose(String id, @Nullable String bone, SurfaceDefinition.Camera spec) {
        Minecraft mc = Minecraft.getInstance();
        Snapshot snapshot = SNAPSHOTS.get(id);
        if (mc.player == null || bone == null
                || !mainFirstPerson(mc.player.getMainHandItem(), mainHandContext(mc.player))
                || snapshot == null || snapshot.frame() != SurfaceEngine.frame() - 1
                || !snapshot.bone().equals(bone)
                || !snapshot.equipment().equals(equipment())) {
            SNAPSHOTS.remove(id);
            return null;
        }
        Matrix4f m = snapshot.relative();
        // Gram-Schmidt 去除模型缩放/剪切，保持镜头轴与局部相机偏移正交。
        Vector3f right = m.getColumn(0, new Vector3f());
        Vector3f up = m.getColumn(1, new Vector3f());
        Vector3f back = m.getColumn(2, new Vector3f());
        if (right.lengthSquared() < 1e-10f) {
            return null;
        }
        right.normalize();
        up.sub(new Vector3f(right).mul(up.dot(right)));
        if (up.lengthSquared() < 1e-10f) {
            return null;
        }
        up.normalize();
        Vector3f orthogonalBack = right.cross(up, new Vector3f());
        if (orthogonalBack.dot(back) <= 1e-8f) {
            return null;
        }
        Quaternionf rotation = new Quaternionf().setFromNormalized(new Matrix3f(right, up, orthogonalBack));
        if (!rotation.isFinite()) {
            return null;
        }
        Vec3 position = snapshot.eye().add(
                m.m30() + right.x * spec.x() + up.x * spec.y() + orthogonalBack.x * spec.z(),
                m.m31() + right.y * spec.x() + up.y * spec.y() + orthogonalBack.y * spec.z(),
                m.m32() + right.z * spec.x() + up.z * spec.y() + orthogonalBack.z * spec.z());
        if (!Double.isFinite(position.x) || !Double.isFinite(position.y) || !Double.isFinite(position.z)) {
            return null;
        }
        rotation.rotateY((float) Math.toRadians(-spec.yaw()))
                .rotateX((float) Math.toRadians(-spec.pitch()))
                .rotateZ((float) Math.toRadians(-spec.roll()));
        Vector3f forward = rotation.transform(new Vector3f(0, 0, -1));
        float yaw = (float) Math.toDegrees(Math.atan2(-forward.x, forward.z));
        float pitch = (float) Math.toDegrees(Math.asin(Math.max(-1.0, Math.min(1.0, -forward.y))));
        Vector3f lensUp = rotation.transform(new Vector3f(0, 1, 0));
        new Matrix4f().rotateX((float) Math.toRadians(pitch))
                .rotateY((float) Math.toRadians(yaw + 180.0f))
                .transformDirection(lensUp);
        float roll = (float) Math.toDegrees(Math.atan2(lensUp.x, lensUp.y));
        return new SurfaceCameraPose(position, yaw, pitch, roll, spec.fov(), spec.distance(),
                spec.vision(), spec.shaders());
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Equipment equipment() {
        if (equipmentFrame != SurfaceEngine.frame()) {
            equipmentFrame = SurfaceEngine.frame();
            frameEquipment = readEquipment();
        }
        return frameEquipment;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Equipment readEquipment() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) {
            return null;
        }
        ItemStack stack = mc.player.getMainHandItem();
        var gun = IGunGetter.fromItemStack(stack);
        GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(stack);
        if (gun == null || display == null || display.getGunModel() == null) {
            return null;
        }
        GunModelObject model = display.getGunModel();
        List<Layer> layers = new ArrayList<>();
        layers.add(new Layer(model, null, 0.0f, 0.0f, 0.0f));
        for (AttachmentCategory type : AttachmentCategory.values()) {
            if (type == AttachmentCategory.NONE) {
                continue;
            }
            ItemStack item = gun.getAttachment(stack, type);
            if (item.isEmpty()) {
                item = gun.getBuiltinAttachment(stack, type);
            }
            @Nullable IAttachment api = IAttachmentGetter.fromItemStack(item);
            if (api == null) {
                continue;
            }
            var attachmentLocation = api.getAttachmentLocation(item);
            ClientAttachmentIndexInstance index = ClientResourceApi.getClientAttachmentIndexInstance(attachmentLocation);
            if (index == null || index.getAttachmentModel() == null) {
                continue;
            }
            String mount = type.getConstantName().toLowerCase(Locale.ROOT) + "_pos";
            if (model.getNode(mount) == null) {
                continue;
            }
            layers.add(new Layer(index.getAttachmentModel(), mount, 0.0f, -1.5f, 0.0f));
        }
        return new Equipment(mc.player, mc.level, InventoryUtils.getSelectedSlot(mc.player.getInventory()), model, List.copyOf(layers));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable Path resolve(Equipment source, String name) {
        Layer match = null;
        BedrockPart bone = null;
        for (Layer layer : source.layers()) {
            BedrockPart candidate = layer.model().getNode(name);
            if (candidate == null) {
                continue;
            }
            if (match != null) {
                return null;
            }
            match = layer;
            bone = candidate;
        }
        if (match == null || bone == null) {
            return null;
        }
        BedrockPart root = source.model().getRootNode();
        if (root == null) {
            return null;
        }
        Matrix4f inverse = new Matrix4f()
                .translation(root.x / 16.0f, root.y / 16.0f, root.z / 16.0f)
                .rotateZ(root.getInitRotateAngleZ())
                .rotateY(root.getInitRotateAngleY())
                .rotateX(root.getInitRotateAngleX())
                .invert();
        return new Path(match.mount() == null ? List.of() : chain(source.model().getNode(match.mount())),
                match, chain(bone), inverse);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<BedrockPart> chain(@Nullable BedrockPart leaf) {
        List<BedrockPart> chain = new ArrayList<>();
        for (BedrockPart part = leaf; part != null; part = part.getParent()) {
            chain.add(part);
        }
        Collections.reverse(chain);
        return List.copyOf(chain);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static Matrix4f animated(List<BedrockPart> chain) {
        PoseStack pose = new PoseStack();
        for (BedrockPart part : chain) {
            part.translate_rotate_scale(pose);
        }
        return new Matrix4f(pose.last().pose());
    }
}
