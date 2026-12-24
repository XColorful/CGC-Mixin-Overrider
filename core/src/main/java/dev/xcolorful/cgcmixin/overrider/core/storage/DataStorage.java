package dev.xcolorful.cgcmixin.overrider.core.storage;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiFunction;

/**
 * 世界级计分板数据存储（对应上游 DataStorage，主世界 SavedData）。
 * <p>
 * 数据按世界持久化，玩家 UUID 为键；玩家扩展数据（PlayerExtrasServer）也保存在这里的
 * 内置 CompoundTag 计分板中。上游使用 Forge ServerLifecycleHooks，这里改为 MinecraftServer 参数
 * 或 CGC 的 {@link CustomGun#getMinecraftServer()} 以保持 core 不依赖平台类。
 */
@NeedHumanReview
@PureAiGenerated
public class DataStorage extends SavedData {

    private static final String STORAGE_ID = "cgcmoverrider";

    private static final Map<DataType<?, ?>, BiFunction<DataStorage, CompoundTag, ScoreData<?>>> DATA_TYPE_REGISTRY = Map.of(
            DataType.FLOAT, (storage, scoreTag) -> ScoreData.load(storage, scoreTag, FloatScoreData::new),
            DataType.STRING, (storage, scoreTag) -> ScoreData.load(storage, scoreTag, StringScoreData::new),
            DataType.COMPOUND_TAG, (storage, scoreTag) -> ScoreData.load(storage, scoreTag, CompoundTagScoreData::new)
    );

    private final Map<DataType<?, ?>, Map<String, ScoreData<?>>> allScores = new HashMap<>();

    public DataStorage() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static DataStorage get(MinecraftServer server) {
        Objects.requireNonNull(server, "server");
        return server.overworld().getDataStorage().computeIfAbsent(DataStorage::load, DataStorage::create, STORAGE_ID);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static DataStorage get() {
        MinecraftServer server = CustomGun.getMinecraftServer();
        if (server == null) {
            throw new IllegalStateException("Minecraft server is not running");
        }
        return get(server);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static DataStorage create() {
        return new DataStorage();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static DataStorage load(CompoundTag tag) {
        DataStorage dataStorage = new DataStorage();
        DATA_TYPE_REGISTRY.forEach((type, loadFunction) -> {
            if (tag.contains(type.getTypeName(), Tag.TAG_LIST)) {
                ListTag listTag = tag.getList(type.getTypeName(), Tag.TAG_COMPOUND);
                Map<String, ScoreData<?>> categoryMap = new HashMap<>();
                for (int i = 0; i < listTag.size(); i++) {
                    ScoreData<?> scoreData = loadFunction.apply(dataStorage, listTag.getCompound(i));
                    categoryMap.put(scoreData.getName(), scoreData);
                }
                dataStorage.allScores.put(type, categoryMap);
            }
        });
        return dataStorage;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    public CompoundTag save(CompoundTag tag) {
        allScores.forEach((type, categoryMap) -> {
            ListTag listTag = new ListTag();
            categoryMap.values().forEach(scoreData -> listTag.add(scoreData.save()));
            tag.put(type.getTypeName(), listTag);
        });
        return tag;
    }

    @SuppressWarnings("unchecked")
    @NeedHumanReview
    @PureAiGenerated
    public <T, S extends ScoreData<T>> Map<String, S> getCategory(DataType<T, S> type) {
        return (Map<String, S>) (Map<?, ?>) allScores.computeIfAbsent(type, k -> new HashMap<>());
    }

    @NeedHumanReview
    @PureAiGenerated
    public <T, S extends ScoreData<T>> boolean hasScore(DataType<T, S> type, String name) {
        return getCategory(type).containsKey(name);
    }

    @NeedHumanReview
    @PureAiGenerated
    public <T, S extends ScoreData<T>> S getOrCreateScore(DataType<T, S> type, String name) {
        S score = getScore(type, name);
        if (score != null) {
            return score;
        }
        return addScore(type, name);
    }

    @NeedHumanReview
    @PureAiGenerated
    public <T, S extends ScoreData<T>> S getScore(DataType<T, S> type, String name) {
        return getCategory(type).get(name);
    }

    @NeedHumanReview
    @PureAiGenerated
    public <T, S extends ScoreData<T>> S addScore(DataType<T, S> type, String name) {
        if (hasScore(type, name)) {
            return null;
        }
        S scoreData = type.create(this, name, new HashMap<>());
        getCategory(type).put(name, scoreData);
        setDirty();
        return scoreData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public <T, S extends ScoreData<T>> boolean removeScore(DataType<T, S> type, String name) {
        if (!hasScore(type, name)) {
            return false;
        }
        getCategory(type).remove(name);
        setDirty();
        return true;
    }
}
