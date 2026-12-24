package dev.xcolorful.cgcmixin.overrider.core.storage;

import dev.xcolorful.cgcmixin.overrider.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.overrider.core.api.annotation.PureAiGenerated;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import java.util.Map;

@NeedHumanReview
@PureAiGenerated
public class CompoundTagScoreData extends ScoreData<CompoundTag> {

    public CompoundTagScoreData(DataStorage storage, String name, Map<String, CompoundTag> data) {
        super(storage, name, data);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected int tagType() {
        return Tag.TAG_COMPOUND;
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected CompoundTag getDefaultValue() {
        return new CompoundTag();
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected CompoundTag get(CompoundTag dataTag, String uuid) {
        return dataTag.getCompound(uuid);
    }

    @Override
    @NeedHumanReview
    @PureAiGenerated
    protected void set(CompoundTag dataTag, String uuid, CompoundTag value) {
        dataTag.put(uuid, value);
    }
}
