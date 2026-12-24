package dev.xcolorful.cgcmixin.overrider.core.storage;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.Map;

@NeedHumanReview
@PureAiGenerated
public class FloatScoreData extends ScoreData<Float> {

    public FloatScoreData(DataStorage storage, String name, Map<String, Float> data) {
        super(storage, name, data);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected int tagType() {
        return Tag.TAG_FLOAT;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected Float getDefaultValue() {
        return 0.0f;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected Float get(CompoundTag dataTag, String uuid) {
        return dataTag.getFloat(uuid);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void set(CompoundTag dataTag, String uuid, Float value) {
        dataTag.putFloat(uuid, value);
    }
}
