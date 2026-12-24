package dev.xcolorful.cgcmixin.overrider.core.storage;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.nbt.CompoundTag;

import java.util.Map;

/**
 * 计分板数据类型描述符，对应 DataStorage 的顶层分类。
 */
@NeedHumanReview
@PureAiGenerated
public final class DataType<T, S extends ScoreData<T>> {

    public static final DataType<Float, FloatScoreData> FLOAT = new DataType<>("floatScores", FloatScoreData::new);
    public static final DataType<String, StringScoreData> STRING = new DataType<>("stringScores", StringScoreData::new);
    public static final DataType<CompoundTag, CompoundTagScoreData> COMPOUND_TAG =
            new DataType<>("compoundTagScores", CompoundTagScoreData::new);

    private final String typeName;
    private final ScoreData.ScoreDataFactory<T, S> constructor;

    private DataType(String typeName, ScoreData.ScoreDataFactory<T, S> constructor) {
        this.typeName = typeName;
        this.constructor = constructor;
    }

    @NeedHumanReview
    @PureAiGenerated
    public String getTypeName() {
        return typeName;
    }

    @NeedHumanReview
    @PureAiGenerated
    public S create(DataStorage storage, String name, Map<String, T> data) {
        return constructor.create(storage, name, data);
    }
}
