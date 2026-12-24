package dev.xcolorful.cgcmixin.overrider.core.storage;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;

import java.util.HashMap;
import java.util.Map;

/**
 * 单个计分板分类（字符串 / 浮点 / CompoundTag）下按玩家 UUID 存储的计分数据。
 */
@NeedHumanReview
@PureAiGenerated
public abstract class ScoreData<T> {

    private final DataStorage storage;
    private final String name;
    private final Map<String, T> data;

    protected ScoreData(DataStorage storage, String name, Map<String, T> data) {
        this.storage = storage;
        this.name = name;
        this.data = data;
    }

    @NeedHumanReview
    @PureAiGenerated
    protected abstract int tagType();

    @NeedHumanReview
    @PureAiGenerated
    protected abstract T getDefaultValue();

    @NeedHumanReview
    @PureAiGenerated
    protected abstract T get(CompoundTag dataTag, String uuid);

    @NeedHumanReview
    @PureAiGenerated
    protected abstract void set(CompoundTag dataTag, String uuid, T value);

    @NeedHumanReview
    @PureAiGenerated
    public String getName() {
        return name;
    }

    @NeedHumanReview
    @PureAiGenerated
    public int size() {
        return data.size();
    }

    @NeedHumanReview
    @PureAiGenerated
    public CompoundTag save() {
        CompoundTag scoreTag = new CompoundTag();
        CompoundTag dataTag = new CompoundTag();
        data.forEach((uuid, value) -> set(dataTag, uuid, value));
        scoreTag.putString("name", name);
        scoreTag.put("data", dataTag);
        return scoreTag;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T, S extends ScoreData<T>> S load(DataStorage storage, CompoundTag scoreTag, ScoreDataFactory<T, S> constructor) {
        String name = scoreTag.getString("name");
        CompoundTag dataTag = scoreTag.getCompound("data");
        Map<String, T> dataMap = new HashMap<>();
        S scoreData = constructor.create(storage, name, dataMap);
        for (String uuid : dataTag.getAllKeys()) {
            if (dataTag.contains(uuid, scoreData.tagType())) {
                dataMap.put(uuid, scoreData.get(dataTag, uuid));
            }
        }
        return scoreData;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean hasValue(Entity entity) {
        return data.containsKey(entity.getStringUUID());
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean removeValue(Entity entity) {
        String uuid = entity.getStringUUID();
        if (data.containsKey(uuid)) {
            data.remove(uuid);
            storage.setDirty();
            return true;
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public T getValue(Entity entity) {
        return data.getOrDefault(entity.getStringUUID(), getDefaultValue());
    }

    /**
     * 读取玩家值；不存在时写入默认值并标记脏数据，供后续脚本/技能系统修改后持久化。
     */
    @NeedHumanReview
    @PureAiGenerated
    public T getOrCreateValue(Entity entity) {
        String uuid = entity.getStringUUID();
        if (data.containsKey(uuid)) {
            return data.get(uuid);
        }
        T created = getDefaultValue();
        data.put(uuid, created);
        storage.setDirty();
        return created;
    }

    @NeedHumanReview
    @PureAiGenerated
    public boolean setValue(Entity entity, T value) {
        data.put(entity.getStringUUID(), value);
        storage.setDirty();
        return true;
    }

    @FunctionalInterface
    public interface ScoreDataFactory<T, S extends ScoreData<T>> {
        S create(DataStorage storage, String name, Map<String, T> data);
    }
}
