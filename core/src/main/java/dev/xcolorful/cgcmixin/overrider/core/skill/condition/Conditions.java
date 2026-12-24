package dev.xcolorful.cgcmixin.overrider.core.skill.condition;

import com.mojang.brigadier.StringReader;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.overrider.core.compat.ModInfoProvider;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitForge;
import dev.xcolorful.cgcmixin.overrider.core.compat.bukkit.BukkitHelper;
import dev.xcolorful.cgcmixin.overrider.core.extras.GunExtraAmmoResolver;
import dev.xcolorful.cgcmixin.overrider.core.signal.SignalManager;
import dev.xcolorful.cgcmixin.overrider.core.skill.DefinitionScope;
import dev.xcolorful.cgcmixin.overrider.core.skill.context.SkillContext;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionHelper;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionInstance;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.ExpressionValue;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorData;
import dev.xcolorful.cgcmixin.overrider.core.skill.expression.SelectorInstance;
import dev.xcolorful.cgcmixin.overrider.core.skill.util.ModVersionRange;
import dev.xcolorful.cgcmixin.overrider.core.skill.util.ValueRange;
import dev.xcolorful.cgcmixin.overrider.core.skill.yaml.YamlNode;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.resource.data.data.GunData;
import net.minecraft.commands.arguments.NbtPathArgument;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.TagParser;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.TagKey;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.regex.Pattern;
import java.util.regex.PatternSyntaxException;

/**
 * F13 内置技能条件集合与 YAML 解析入口（对应上游 {@code config/condition} 下全部条件与 {@code ConsumeItem}）。
 * <p>
 * 条件 YAML 采用上游多态写法，例如：
 * <pre>
 * Conditions:
 *   - AmmoCount:
 *       range: "0.."
 *   - HasEffect:
 *       effects:
 *         - effect: minecraft:speed
 *           timeRange: "0.."
 * </pre>
 * 依赖不可用上下文的载荷时条件返回 {@code false}，不抛出异常。
 */
@NeedHumanReview
@PureAiGenerated
public final class Conditions {

    private Conditions() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<SkillCondition> parseList(@Nullable List<YamlNode> nodes) {
        if (nodes == null || nodes.isEmpty()) {
            return Collections.emptyList();
        }
        List<SkillCondition> result = new ArrayList<>(nodes.size());
        for (YamlNode node : nodes) {
            result.add(parseNode(node));
        }
        return result;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SkillCondition parseNode(YamlNode node) {
        if (node == null || !node.isMap()) {
            throw new IllegalArgumentException("Condition entry must be a map");
        }
        Map<String, YamlNode> map = node.asMap();
        String typeName;
        YamlNode config;
        if (map.containsKey("type") || map.containsKey("Type")) {
            YamlNode typeNode = map.containsKey("type") ? map.get("type") : map.get("Type");
            typeName = typeNode.asString();
            config = node;
        } else if (map.size() == 1) {
            Map.Entry<String, YamlNode> entry = map.entrySet().iterator().next();
            typeName = entry.getKey();
            config = entry.getValue();
        } else {
            throw new IllegalArgumentException("Condition entry must contain exactly one condition type");
        }
        String normalized = typeName.trim().toLowerCase(Locale.ROOT);
        switch (normalized) {
            case "ammocount" -> {
                return new AmmoCount(ValueRange.parse(requireText(config, "range")));
            }
            case "ammotype" -> {
                return new AmmoType(textList(config, "types"), boolField(config, "useRegex", false));
            }
            case "armortype" -> {
                return new ArmorType(intField(config, "slot", 0), textList(config, "types"),
                        boolField(config, "useRegex", false));
            }
            case "biome" -> {
                return new Biome(textList(config, "biomes"), boolField(config, "useRegex", false));
            }
            case "bulletflyingtime" -> {
                return new BulletFlyingTime(ValueRange.parse(requireText(config, "range")));
            }
            case "chain", "chaincondition" -> {
                List<SkillCondition> inline = new ArrayList<>();
                if (config != null && config.isMap()) {
                    YamlNode conditionsNode = config.has("conditions") ? config.get("conditions") : config.get("Conditions");
                    if (conditionsNode != null && conditionsNode.isList()) {
                        inline.addAll(parseList(conditionsNode.asList()));
                    }
                }
                String from = config != null && config.isMap()
                        ? (config.has("from") ? config.getString("from", "") : config.getString("From", "")) : null;
                return new ChainCondition(inline, from == null || from.isEmpty() ? null : from, DefinitionScope.getCurrent());
            }
            case "damagetype" -> {
                return new DamageType(textList(config, "types"), boolField(config, "useRegex", false));
            }
            case "entityinrange" -> {
                List<String> types = config != null && config.isMap() && config.has("types") ? textList(config, "types") : null;
                List<String> tags = config != null && config.isMap() && config.has("tags") ? textList(config, "tags") : null;
                return new EntityInRange(types, (float) doubleField(config, "range", 16.0),
                        tags, boolField(config, "useRegex", false));
            }
            case "hasattachment" -> {
                return new HasAttachment(textList(config, "attachments"), boolField(config, "useRegex", false));
            }
            case "haseffect" -> {
                return HasEffect.parse(config);
            }
            case "hasitem" -> {
                return new HasItem(ItemData.parseList(config), false);
            }
            case "consumeitem" -> {
                return new HasItem(ItemData.parseList(config), true);
            }
            case "hasmod" -> {
                return HasMod.parse(config);
            }
            case "hasnbt" -> {
                return HasNBT.parse(config, "{}");
            }
            case "haspermission" -> {
                return new HasPermission(requireText(config, "node"));
            }
            case "hitblocktype" -> {
                return new HitBlockType(textList(config, "blocks"));
            }
            case "isbraced" -> {
                return new IsBraced(boolField(config, "is", boolField(config, "value", false)));
            }
            case "ischangeattachment" -> {
                String prev;
                String now;
                if (config != null && config.isScalar()) {
                    prev = config.asString();
                    now = null;
                } else {
                    prev = optionalText(config, "prev");
                    now = optionalText(config, "now");
                }
                return new IsChangeAttachment(prev, now, boolField(config, "useRegex", false));
            }
            case "selfstandson" -> {
                return new SelfStandsOn(textList(config, "blocks"));
            }
            case "signalstate" -> {
                return new SignalState(requireText(config, "signal"), ValueRange.parse(requireText(config, "range")));
            }
            case "targetisentities" -> {
                return new TargetIsEntities(textList(config, "entities"));
            }
            case "targetisplayer" -> {
                return new TargetIsPlayer(boolField(config, "is", boolField(config, "value", false)));
            }
            case "time" -> {
                return new Time(ValueRange.parse(requireText(config, "range")));
            }
            case "variables" -> {
                return VariablesCondition.parse(config);
            }
            case "weather" -> {
                return new Weather(textList(config, "weathers"));
            }
            case "worldtype" -> {
                return new WorldType(textList(config, "names"), textList(config, "types"),
                        boolField(config, "useRegex", false));
            }
            default -> throw new IllegalArgumentException("Unknown condition type: " + typeName);
        }
    }

    // --------Parsing helpers--------

    @NeedHumanReview
    @PureAiGenerated
    private static String requireText(@Nullable YamlNode config, String key) {
        String value = optionalText(config, key);
        if (value == null) {
            throw new IllegalArgumentException("Missing condition field: " + key);
        }
        return value;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable String optionalText(@Nullable YamlNode config, String key) {
        if (config == null || config.isNull()) {
            return null;
        }
        if (config.isScalar()) {
            return config.asString();
        }
        if (!config.isMap()) {
            return null;
        }
        YamlNode node = config.has(key) ? config.get(key)
                : (config.has(key.substring(0, 1).toUpperCase(Locale.ROOT) + key.substring(1))
                ? config.get(key.substring(0, 1).toUpperCase(Locale.ROOT) + key.substring(1)) : null);
        return node == null || node.isNull() ? null : node.asString();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<String> textList(@Nullable YamlNode config, String key) {
        if (config == null || config.isNull()) {
            return List.of();
        }
        if (config.isScalar()) {
            return List.of(config.asString());
        }
        if (!config.isMap()) {
            return List.of();
        }
        YamlNode node = config.has(key) ? config.get(key)
                : (config.has(key.substring(0, 1).toUpperCase(Locale.ROOT) + key.substring(1))
                ? config.get(key.substring(0, 1).toUpperCase(Locale.ROOT) + key.substring(1)) : null);
        if (node == null || node.isNull()) {
            return List.of();
        }
        if (node.isScalar()) {
            return List.of(node.asString());
        }
        if (node.isList()) {
            List<String> result = new ArrayList<>();
            for (YamlNode element : node.asList()) {
                result.add(element.asString());
            }
            return result;
        }
        return List.of();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean boolField(@Nullable YamlNode config, String key, boolean fallback) {
        if (config == null || config.isNull()) {
            return fallback;
        }
        if (config.isScalar()) {
            return config.asBoolean(fallback);
        }
        if (!config.isMap()) {
            return fallback;
        }
        YamlNode node = config.get(key);
        return node == null || node.isNull() ? fallback : node.asBoolean(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int intField(@Nullable YamlNode config, String key, int fallback) {
        if (config == null || config.isNull()) {
            return fallback;
        }
        if (config.isScalar()) {
            return config.asInt(fallback);
        }
        if (!config.isMap()) {
            return fallback;
        }
        YamlNode node = config.get(key);
        return node == null || node.isNull() ? fallback : node.asInt(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static double doubleField(@Nullable YamlNode config, String key, double fallback) {
        if (config == null || config.isNull()) {
            return fallback;
        }
        if (config.isScalar()) {
            return config.asDouble(fallback);
        }
        if (!config.isMap()) {
            return fallback;
        }
        YamlNode node = config.get(key);
        return node == null || node.isNull() ? fallback : node.asDouble(fallback);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static List<YamlNode> objectList(@Nullable YamlNode config, String key) {
        if (config == null || !config.isMap()) {
            return List.of();
        }
        YamlNode node = config.get(key);
        if (node == null || node.isNull()) {
            return List.of();
        }
        return node.isList() ? node.asList() : List.of(node);
    }

    // --------Common matching helpers--------

    @NeedHumanReview
    @PureAiGenerated
    private static boolean matchesPatterns(String value, List<String> patterns, boolean useRegex) {
        if (value == null) {
            return false;
        }
        if (patterns == null || patterns.isEmpty()) {
            return false;
        }
        if (!useRegex) {
            return patterns.contains(value);
        }
        for (String pattern : patterns) {
            try {
                if (Pattern.compile(pattern).matcher(value).matches()) {
                    return true;
                }
            } catch (PatternSyntaxException ignored) {
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable ResourceLocation parseRl(@Nullable String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        return CustomGun.getMcRegistry().createResourceLocation(text.trim());
    }

    // --------Ammo conditions--------

    @NeedHumanReview
    @PureAiGenerated
    public static final class AmmoCount implements SkillCondition {
        private final ValueRange range;

        public AmmoCount(ValueRange range) {
            this.range = range;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            ItemStack gunItem = context.getSelf().getMainHandItem();
            IGun iGun = IGunGetter.fromItemStack(gunItem);
            if (iGun == null) {
                return false;
            }
            GunData gunData = GunExtraAmmoResolver.getGunData(gunItem);
            BoltType boltType = gunData == null ? BoltType.CLOSED_BOLT : gunData.getBoltType();
            int count = iGun.getMagAmmoCount(gunItem);
            if (boltType != BoltType.OPEN_BOLT && iGun.hasBarrelAmmo(gunItem)) {
                count++;
            }
            return this.range.matches(count);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class AmmoType implements SkillCondition {
        private final List<String> types;
        private final boolean useRegex;

        public AmmoType(List<String> types, boolean useRegex) {
            this.types = types;
            this.useRegex = useRegex;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            ItemStack gunItem = context.getSelf().getMainHandItem();
            if (IGunGetter.fromItemStack(gunItem) == null) {
                return false;
            }
            ResourceLocation ammoId = GunExtraAmmoResolver.getCurrentAmmoId(gunItem);
            return ammoId != null && matchesPatterns(ammoId.toString(), this.types, this.useRegex);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class ArmorType implements SkillCondition {
        private final int slot;
        private final List<String> types;
        private final boolean useRegex;

        public ArmorType(int slot, List<String> types, boolean useRegex) {
            this.slot = slot;
            this.types = types;
            this.useRegex = useRegex;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            List<ItemStack> armor = context.getSelf().getInventory().armor;
            if (this.slot < 0 || this.slot >= armor.size()) {
                return false;
            }
            ItemStack stack = armor.get(this.slot);
            if (stack.isEmpty()) {
                return false;
            }
            ResourceLocation key = CustomGun.getMcRegistry().getItemRl(stack.getItem());
            return key != null && matchesPatterns(key.toString(), this.types, this.useRegex);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Biome implements SkillCondition {
        private final List<String> biomes;
        private final boolean useRegex;

        public Biome(List<String> biomes, boolean useRegex) {
            this.biomes = biomes;
            this.useRegex = useRegex;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            ResourceLocation key = context.getSelf().level().getBiome(context.getSelf().blockPosition().below())
                    .unwrapKey().map(ResourceKey::location).orElse(null);
            return key != null && matchesPatterns(key.toString(), this.biomes, this.useRegex);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class BulletFlyingTime implements SkillCondition {
        private final ValueRange range;

        public BulletFlyingTime(ValueRange range) {
            this.range = range;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            Entity bullet = context.getBullet();
            return bullet != null && this.range.matches(bullet.tickCount);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class ChainCondition implements SkillCondition {
        private final List<SkillCondition> conditions;
        private final @Nullable String from;
        private final @Nullable String definitionScope;

        public ChainCondition(List<SkillCondition> conditions, @Nullable String from, @Nullable String definitionScope) {
            this.conditions = conditions;
            this.from = from;
            this.definitionScope = definitionScope;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            for (SkillCondition condition : this.conditions) {
                if (!condition.check(context)) {
                    return false;
                }
            }
            if (this.from != null) {
                ConditionConfig config = NamedConditionStore.resolve(this.from, this.definitionScope);
                if (config != null) {
                    for (SkillCondition condition : config.getConditions()) {
                        if (!condition.check(context)) {
                            return false;
                        }
                    }
                }
            }
            return true;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class DamageType implements SkillCondition {
        private final List<String> types;
        private final boolean useRegex;

        public DamageType(List<String> types, boolean useRegex) {
            this.types = types;
            this.useRegex = useRegex;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            if (context.getDamageSource() == null) {
                return false;
            }
            ResourceLocation key = context.getDamageSource().typeHolder().unwrapKey()
                    .map(ResourceKey::location).orElse(null);
            return key != null && matchesPatterns(key.toString(), this.types, this.useRegex);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class EntityInRange implements SkillCondition {
        private final @Nullable List<String> types;
        private final float range;
        private final @Nullable List<String> tags;
        private final boolean useRegex;

        public EntityInRange(@Nullable List<String> types, float range, @Nullable List<String> tags, boolean useRegex) {
            this.types = types;
            this.range = range;
            this.tags = tags;
            this.useRegex = useRegex;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            ServerPlayer self = context.getSelf();
            double x = self.getX();
            double y = self.getY();
            double z = self.getZ();
            double r = this.range;
            AABB box = new AABB(x - r, y - r, z - r, x + r, y + r, z + r);
            List<Entity> entities = self.level().getEntities(self, box,
                    entity -> self.distanceToSqr(entity) <= r * r);
            for (Entity entity : entities) {
                boolean typeMatch = this.types == null;
                if (!typeMatch) {
                    ResourceLocation key = CustomGun.getMcRegistry().getEntityTypeRl(entity.getType());
                    typeMatch = key != null && matchesPatterns(key.toString(), this.types, this.useRegex);
                }
                if (!typeMatch) {
                    continue;
                }
                if (this.tags != null) {
                    boolean tagMatch = false;
                    for (String tag : entity.getTags()) {
                        if (this.tags.contains(tag)) {
                            tagMatch = true;
                            break;
                        }
                    }
                    if (!tagMatch) {
                        continue;
                    }
                }
                return true;
            }
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class HasAttachment implements SkillCondition {
        private final List<String> attachments;
        private final boolean useRegex;

        public HasAttachment(List<String> attachments, boolean useRegex) {
            this.attachments = attachments;
            this.useRegex = useRegex;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            ItemStack gunItem = context.getSelf().getMainHandItem();
            IGun iGun = IGunGetter.fromItemStack(gunItem);
            if (iGun == null) {
                return false;
            }
            if (this.attachments.isEmpty()) {
                return true;
            }
            for (AttachmentCategory category : AttachmentCategory.values()) {
                if (category == AttachmentCategory.NONE) {
                    continue;
                }
                ResourceLocation installed = iGun.getAttachmentLocation(gunItem, category);
                if (installed != null && !installed.equals(ResourceTag.NULL_LOCATION)
                        && matchesPatterns(installed.toString(), this.attachments, this.useRegex)) {
                    return true;
                }
                ResourceLocation builtin = iGun.getBuiltinAttachmentLocation(gunItem, category);
                if (builtin != null && !builtin.equals(ResourceTag.NULL_LOCATION)
                        && matchesPatterns(builtin.toString(), this.attachments, this.useRegex)) {
                    return true;
                }
            }
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class HasEffect implements SkillCondition {
        private final List<EffectEntry> effects;

        private record EffectEntry(String effect, ValueRange range) {
        }

        public HasEffect(List<EffectEntry> effects) {
            this.effects = effects;
        }

        @NeedHumanReview
        @PureAiGenerated
        public static HasEffect parse(@Nullable YamlNode config) {
            List<EffectEntry> entries = new ArrayList<>();
            for (YamlNode entryNode : objectList(config, "effects")) {
                if (!entryNode.isMap()) {
                    throw new IllegalArgumentException("HasEffect entry must be a map");
                }
                String effect = requireText(entryNode, "effect");
                String rangeText = entryNode.has("timeRange") ? entryNode.getString("timeRange", "0..")
                        : entryNode.getString("range", "0..");
                entries.add(new EffectEntry(effect, ValueRange.parse(rangeText)));
            }
            return new HasEffect(entries);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            for (EffectEntry entry : this.effects) {
                ResourceLocation key = parseRl(entry.effect());
                MobEffect effect = key == null ? null : CustomGun.getMcRegistry().getMobEffect(key);
                if (effect == null || !context.getSelf().hasEffect(effect)) {
                    return false;
                }
                MobEffectInstance instance = context.getSelf().getEffect(effect);
                if (instance == null || !entry.range().matches(instance.getDuration())) {
                    return false;
                }
            }
            return true;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class HasNBT implements SkillCondition {
        private final String path;
        private final String data;
        private final boolean pathIsExpression;
        private final boolean dataIsExpression;

        public HasNBT(String path, String data, boolean pathIsExpression, boolean dataIsExpression) {
            this.path = path;
            this.data = data;
            this.pathIsExpression = pathIsExpression;
            this.dataIsExpression = dataIsExpression;
        }

        @NeedHumanReview
        @PureAiGenerated
        public static HasNBT parse(@Nullable YamlNode config, String defaultPath) {
            if (config == null || config.isNull()) {
                throw new IllegalArgumentException("HasNBT requires configuration");
            }
            if (config.isScalar()) {
                return new HasNBT(defaultPath, config.asString(), false, false);
            }
            if (!config.isMap()) {
                throw new IllegalArgumentException("HasNBT must be a map");
            }
            String path = config.has("path") ? config.getString("path", defaultPath) : defaultPath;
            String data = requireText(config, "data");
            boolean pathExpr = boolField(config, "pathIsExpression", false);
            boolean dataExpr = boolField(config, "dataIsExpression", false);
            return new HasNBT(path, data, pathExpr, dataExpr);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            return this.checkItemStack(context, context.getSelf().getMainHandItem());
        }

        @NeedHumanReview
        @PureAiGenerated
        public boolean checkItemStack(SkillContext context, ItemStack stack) {
            if (stack == null || stack.isEmpty()) {
                return false;
            }
            try {
                String realPath = this.pathIsExpression
                        ? ExpressionHelper.evaluate(this.path, context, context.getSelf()).asString()
                        : this.path;
                String realData = this.dataIsExpression
                        ? ExpressionHelper.evaluate(this.data, context, context.getSelf()).asString()
                        : this.data;
                Tag targetTag = new TagParser(new StringReader(realData)).readValue();
                if (stack.getTag() == null) {
                    return false;
                }
                if (realPath == null || realPath.isBlank() || "{}".equals(realPath.trim())) {
                    return stack.getTag().equals(targetTag);
                }
                NbtPathArgument.NbtPath nbtPath = NbtPathArgument.nbtPath().parse(new StringReader(realPath));
                List<Tag> sources = nbtPath.get(stack.getTag());
                if (sources.isEmpty()) {
                    return false;
                }
                for (Tag source : sources) {
                    if (!source.equals(targetTag)) {
                        return false;
                    }
                }
                return true;
            } catch (Exception exception) {
                return false;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class HasItem implements SkillCondition {
        private final List<ItemData> items;
        private final boolean consume;

        public HasItem(List<ItemData> items, boolean consume) {
            this.items = items;
            this.consume = consume;
        }

        private static final class Requirement {
            private final ItemStack template;
            private final int count;
            private final List<HasNBT> nbt;

            private Requirement(ItemStack template, int count, List<HasNBT> nbt) {
                this.template = template;
                this.count = count;
                this.nbt = nbt;
            }
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            Map<String, Requirement> requirements = new LinkedHashMap<>();
            for (ItemData data : this.items) {
                ResourceLocation key = parseRl(data.item);
                Item item = key == null ? null : CustomGun.getMcRegistry().getItem(key);
                if (item == null || data.count <= 0) {
                    return false;
                }
                Requirement existing = requirements.get(data.item);
                if (existing == null) {
                    requirements.put(data.item, new Requirement(new ItemStack(item, data.count), data.count, new ArrayList<>(data.nbt)));
                } else {
                    requirements.put(data.item, new Requirement(existing.template, existing.count + data.count,
                            mergeNbt(existing.nbt, data.nbt)));
                }
            }
            ServerPlayer player = context.getSelf();
            for (Requirement requirement : requirements.values()) {
                int matched = this.countMatching(context, player, requirement);
                if (matched < requirement.count) {
                    return false;
                }
            }
            if (!this.consume) {
                return true;
            }
            for (Requirement requirement : requirements.values()) {
                int remaining = requirement.count;
                for (int slot = 0; slot < player.getInventory().getContainerSize() && remaining > 0; slot++) {
                    ItemStack stack = player.getInventory().getItem(slot);
                    if (!this.matchesRequirement(context, stack, requirement)) {
                        continue;
                    }
                    int removed = Math.min(remaining, stack.getCount());
                    stack.shrink(removed);
                    remaining -= removed;
                }
                if (remaining > 0) {
                    return false;
                }
            }
            player.inventoryMenu.broadcastChanges();
            player.inventoryMenu.slotsChanged(player.getInventory());
            return true;
        }

        @NeedHumanReview
        @PureAiGenerated
        private static List<HasNBT> mergeNbt(List<HasNBT> first, List<HasNBT> second) {
            List<HasNBT> merged = new ArrayList<>(first);
            merged.addAll(second);
            return merged;
        }

        @NeedHumanReview
        @PureAiGenerated
        private int countMatching(SkillContext context, ServerPlayer player, Requirement requirement) {
            int count = 0;
            for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
                ItemStack stack = player.getInventory().getItem(slot);
                if (this.matchesRequirement(context, stack, requirement)) {
                    count += stack.getCount();
                }
            }
            return count;
        }

        @NeedHumanReview
        @PureAiGenerated
        private boolean matchesRequirement(SkillContext context, ItemStack stack, Requirement requirement) {
            if (stack.isEmpty() || !stack.is(requirement.template.getItem())) {
                return false;
            }
            for (HasNBT nbt : requirement.nbt) {
                if (!nbt.checkItemStack(context, stack)) {
                    return false;
                }
            }
            return true;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class ItemData {
        private final String item;
        private final int count;
        private final List<HasNBT> nbt;

        public ItemData(String item, int count, List<HasNBT> nbt) {
            this.item = item;
            this.count = count;
            this.nbt = nbt;
        }

        @NeedHumanReview
        @PureAiGenerated
        public static List<ItemData> parseList(@Nullable YamlNode config) {
            List<ItemData> result = new ArrayList<>();
            for (YamlNode node : objectList(config, "items")) {
                if (!node.isMap()) {
                    throw new IllegalArgumentException("HasItem item entry must be a map");
                }
                String item = requireText(node, "item");
                int count = intField(node, "count", 1);
                List<HasNBT> nbtList = new ArrayList<>();
                YamlNode nbtNode = node.get("nbt");
                if (nbtNode != null && nbtNode.isList()) {
                    for (YamlNode nbtEntry : nbtNode.asList()) {
                        nbtList.add(HasNBT.parse(nbtEntry, "{}"));
                    }
                }
                result.add(new ItemData(item, count, nbtList));
            }
            return result;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class HasMod implements SkillCondition {
        private final String modId;
        private final @Nullable ModVersionRange versionRange;
        private final boolean useRegex;

        public HasMod(String modId, @Nullable ModVersionRange versionRange, boolean useRegex) {
            this.modId = modId;
            this.versionRange = versionRange;
            this.useRegex = useRegex;
        }

        @NeedHumanReview
        @PureAiGenerated
        public static HasMod parse(@Nullable YamlNode config) {
            if (config != null && config.isScalar()) {
                return new HasMod(config.asString(), null, false);
            }
            String modId = requireText(config, "modId");
            String rangeText = optionalText(config, "range");
            boolean useRegex = boolField(config, "useRegex", false);
            return new HasMod(modId, rangeText == null || rangeText.isBlank() ? null : ModVersionRange.parse(rangeText), useRegex);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            if (this.useRegex) {
                for (String loaded : ModInfoProvider.getLoadedModIds()) {
                    if (!matchesPatterns(loaded, List.of(this.modId), true)) {
                        continue;
                    }
                    if (this.versionRange == null || this.versionRange.contains(ModInfoProvider.getModVersion(loaded))) {
                        return true;
                    }
                }
                return false;
            }
            if (!ModInfoProvider.isModLoaded(this.modId)) {
                return false;
            }
            return this.versionRange == null || this.versionRange.contains(ModInfoProvider.getModVersion(this.modId));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class HasPermission implements SkillCondition {
        private final String node;

        public HasPermission(String node) {
            this.node = node;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            return BukkitHelper.hasBukkit() && BukkitForge.hasPermission(context.getSelf(), this.node);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class HitBlockType implements SkillCondition {
        private final List<String> blocks;

        public HitBlockType(List<String> blocks) {
            this.blocks = blocks;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            if (context.getBlockPos() == null) {
                return false;
            }
            BlockState state = context.getSelf().level().getBlockState(context.getBlockPos());
            return matchesBlockState(state, this.blocks);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class IsBraced implements SkillCondition {
        private final boolean is;

        public IsBraced(boolean is) {
            this.is = is;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            ServerPlayer self = context.getSelf();
            var pos = self.blockPosition().relative(self.getDirection());
            boolean braced = self.level().getBlockState(pos).isFaceSturdy(self.level(), pos, Direction.UP);
            return braced == this.is;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class IsChangeAttachment implements SkillCondition {
        private final @Nullable String prev;
        private final @Nullable String now;
        private final boolean useRegex;

        public IsChangeAttachment(@Nullable String prev, @Nullable String now, boolean useRegex) {
            this.prev = prev;
            this.now = now;
            this.useRegex = useRegex;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            if (!context.isAttachmentChange()) {
                return false;
            }
            String prevId = context.getPreviousAttachmentId() != null ? context.getPreviousAttachmentId() : "tacz:empty";
            String nowId = context.getCurrentAttachmentId() != null ? context.getCurrentAttachmentId() : "tacz:empty";
            return (this.prev == null || matchesPatterns(prevId, List.of(this.prev), this.useRegex))
                    && (this.now == null || matchesPatterns(nowId, List.of(this.now), this.useRegex));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SelfStandsOn implements SkillCondition {
        private final List<String> blocks;

        public SelfStandsOn(List<String> blocks) {
            this.blocks = blocks;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            BlockState state = context.getSelf().level().getBlockState(context.getSelf().blockPosition().below());
            return matchesBlockState(state, this.blocks);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean matchesBlockState(BlockState state, List<String> blocks) {
        for (String entry : blocks) {
            if (entry == null || entry.isEmpty()) {
                continue;
            }
            if (entry.startsWith("#")) {
                ResourceLocation tagRl = parseRl(entry.substring(1));
                if (tagRl != null && state.is(TagKey.create(Registries.BLOCK, tagRl))) {
                    return true;
                }
            } else {
                ResourceLocation blockRl = parseRl(entry);
                Block block = blockRl == null ? null : CustomGun.getMcRegistry().getBlock(blockRl);
                if (block != null && state.getBlock() == block) {
                    return true;
                }
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class SignalState implements SkillCondition {
        private final String signal;
        private final ValueRange range;

        public SignalState(String signal, ValueRange range) {
            this.signal = signal;
            this.range = range;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            return this.range.matches(SignalManager.getSignalLife(this.signal));
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class TargetIsEntities implements SkillCondition {
        private final List<String> entities;

        public TargetIsEntities(List<String> entities) {
            this.entities = entities;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            Entity target = context.getTarget();
            if (target == null) {
                return false;
            }
            ResourceLocation targetKey = CustomGun.getMcRegistry().getEntityTypeRl(target.getType());
            String targetKeyText = targetKey == null ? "" : targetKey.toString();
            for (String entry : this.entities) {
                if (entry == null || entry.isEmpty()) {
                    continue;
                }
                if (entry.startsWith("#")) {
                    ResourceLocation tagRl = parseRl(entry.substring(1));
                    if (tagRl != null && target.getType().is(TagKey.create(Registries.ENTITY_TYPE, tagRl))) {
                        return true;
                    }
                } else {
                    ResourceLocation entityRl = parseRl(entry);
                    EntityType<?> type = entityRl == null ? null : CustomGun.getMcRegistry().getEntityType(entityRl);
                    if ((type != null && target.getType() == type)
                            || targetKeyText.equals(entry)) {
                        return true;
                    }
                }
            }
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class TargetIsPlayer implements SkillCondition {
        private final boolean is;

        public TargetIsPlayer(boolean is) {
            this.is = is;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            Entity target = context.getTarget();
            if (target == null) {
                return false;
            }
            return (target instanceof Player) == this.is;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Time implements SkillCondition {
        private final ValueRange range;

        public Time(ValueRange range) {
            this.range = range;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            return this.range.matches(context.getSelf().level().getDayTime());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class VariablesCondition implements SkillCondition {
        private final List<VariableSpec> variables;
        private final @Nullable SelectorData selector;

        private record VariableSpec(@Nullable String name, @Nullable ValueRange range,
                                    @Nullable ExpressionData expression) {
        }

        public VariablesCondition(List<VariableSpec> variables, @Nullable SelectorData selector) {
            this.variables = variables;
            this.selector = selector;
        }

        @NeedHumanReview
        @PureAiGenerated
        public static VariablesCondition parse(@Nullable YamlNode config) {
            if (config == null || !config.isMap()) {
                throw new IllegalArgumentException("Variables condition must be a map");
            }
            List<VariableSpec> specs = new ArrayList<>();
            for (YamlNode node : objectList(config, "variables")) {
                if (!node.isMap()) {
                    throw new IllegalArgumentException("Variables condition entry must be a map");
                }
                String name = node.has("name") ? node.getString("name", null) : null;
                String rangeText = node.has("range") ? node.getString("range", null) : null;
                ValueRange range = rangeText == null || rangeText.isBlank() ? null : ValueRange.parse(rangeText);
                YamlNode exprNode = node.has("expression") ? node.get("expression") : null;
                ExpressionData expression = ExpressionData.fromYamlNullable(exprNode);
                specs.add(new VariableSpec(name, range, expression));
            }
            SelectorData selector = SelectorData.fromYaml(config.get("selector"));
            return new VariablesCondition(specs, selector);
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            Entity target = context.getSelf();
            if (this.selector != null) {
                SelectorInstance instance = new SelectorInstance(this.selector);
                instance.prepare(context);
                Entity selected = instance.getTarget(context);
                if (selected != null) {
                    target = selected;
                }
            }
            for (VariableSpec spec : this.variables) {
                if (spec.expression() != null) {
                    ExpressionInstance instance = spec.expression().create(context);
                    if (!instance.get(context, target).asBoolean()) {
                        return false;
                    }
                } else if (spec.name() != null && spec.range() != null) {
                    ExpressionValue value = ExpressionHelper.evaluate(spec.name(), context, target, null, Map.of());
                    if (!spec.range().matches(value.asDouble())) {
                        return false;
                    }
                } else {
                    return false;
                }
            }
            return true;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class Weather implements SkillCondition {
        private final List<String> weathers;

        public Weather(List<String> weathers) {
            List<String> normalized = new ArrayList<>();
            for (String weather : weathers) {
                normalized.add(weather.toLowerCase(Locale.ROOT));
            }
            this.weathers = normalized;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            var level = context.getSelf().level();
            if (level.isRaining() && !level.isThundering() && this.weathers.contains("rain")) {
                return true;
            }
            if (level.isThundering() && this.weathers.contains("thunder")) {
                return true;
            }
            return this.weathers.contains("none");
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static final class WorldType implements SkillCondition {
        private final List<String> names;
        private final List<String> types;
        private final boolean useRegex;

        public WorldType(List<String> names, List<String> types, boolean useRegex) {
            this.names = names;
            this.types = types;
            this.useRegex = useRegex;
        }

        @Override
        @NeedHumanReview
        @PureAiGenerated
        public boolean check(SkillContext context) {
            var level = context.getSelf().level();
            return matchesPatterns(level.dimension().location().toString(), this.names, this.useRegex)
                    || matchesPatterns(level.dimensionTypeId().location().toString(), this.types, this.useRegex);
        }
    }
}
