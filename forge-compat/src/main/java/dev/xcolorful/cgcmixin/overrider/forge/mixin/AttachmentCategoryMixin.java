package dev.xcolorful.cgcmixin.overrider.forge.mixin;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.metadata.IndexMetadata;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Arrays;
import java.util.Map;

/**
 * 向 CGC {@link AttachmentCategory} 枚举追加 {@code MODULE} 分类（对应上游 {@code AttachmentTypeTransformer}
 * 与 {@code MixinAttachmentType} 的加载期枚举注入，在 Forge 1.20.1 下以 Mixin 在枚举静态初始化末尾扩展）。
 * <p>
 * 追加在 {@code NONE} 之后以保持 CGC 既有分类 ordinal（0–6）与网络枚举序列化兼容；同时写入 CGC 的
 * {@code CATEGORIES} 查找表，使 {@code AttachmentCategory.fromString("module")}、索引解析与改装界面可用。
 */
@NeedHumanReview
@PureAiGenerated
@Mixin(value = AttachmentCategory.class, remap = false)
public abstract class AttachmentCategoryMixin {

    @Shadow
    @Final
    @Mutable
    private static AttachmentCategory[] $VALUES;

    @Shadow
    @Final
    private static Map<String, AttachmentCategory> CATEGORIES;

    @NeedHumanReview
    @PureAiGenerated
    @Invoker("<init>")
    public static AttachmentCategory cgcmoverrider$createEnum(String enumName, int ordinal,
                                                              String categoryName, String categoryNameOld,
                                                              MutableComponent categoryLang) {
        throw new AssertionError();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "<clinit>", at = @At("TAIL"), remap = false)
    private static void cgcmoverrider$addModuleCategory(CallbackInfo ci) {
        if (CATEGORIES.containsKey(IndexMetadata.MODULE_CATEGORY_NAME)) {
            return;
        }
        MutableComponent lang = Component.translatable("customgun.attachmentcategory.module");
        AttachmentCategory module = cgcmoverrider$createEnum("MODULE", $VALUES.length,
                IndexMetadata.MODULE_CATEGORY_NAME, null, lang);
        AttachmentCategory[] extendedValues = Arrays.copyOf($VALUES, $VALUES.length + 1);
        extendedValues[$VALUES.length] = module;
        $VALUES = extendedValues;
        CATEGORIES.put(module.tagName, module);
        CATEGORIES.put(module.categoryName, module);
        CATEGORIES.put(module.name(), module);
    }
}
