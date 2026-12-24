package dev.xcolorful.cgcmixin.overrider.core.storage;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.Map;

@NeedHumanReview
@PureAiGenerated
public class StringScoreData extends ScoreData<String> {

    public StringScoreData(DataStorage storage, String name, Map<String, String> data) {
        super(storage, name, data);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected int tagType() {
        return Tag.TAG_STRING;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected String getDefaultValue() {
        return "";
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected String get(CompoundTag dataTag, String uuid) {
        return dataTag.getString(uuid);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void set(CompoundTag dataTag, String uuid, String value) {
        dataTag.putString(uuid, value);
    }
}
