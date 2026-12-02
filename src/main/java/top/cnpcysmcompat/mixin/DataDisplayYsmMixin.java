package top.cnpcysmcompat.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import noppes.npcs.entity.data.DataDisplay;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.cnpcysmcompat.api.NpcYsmModelData;

@Mixin(DataDisplay.class)
public abstract class DataDisplayYsmMixin implements NpcYsmModelData {
    @Unique private static final String CNPC$MODEL_KEY = "CnpcYsmModel";
    @Unique private static final String CNPC$TEXTURE_KEY = "CnpcYsmTexture";
    @Unique private static final int CNPC$MAX_LENGTH = 256;

    @Unique @Nullable private String cnpc$ysmModel;
    @Unique @Nullable private String cnpc$ysmTexture;

    @Override
    @Nullable
    public String cnpc$getYsmModel() {
        return this.cnpc$ysmModel;
    }

    @Override
    @Nullable
    public String cnpc$getYsmTexture() {
        return this.cnpc$ysmTexture;
    }

    @Override
    public void cnpc$setYsmModel(@Nullable String model, @Nullable String texture) {
        this.cnpc$ysmModel = valid(model) ? model : null;
        this.cnpc$ysmTexture = this.cnpc$ysmModel != null && valid(texture) ? texture : null;
    }

    @Inject(method = "readToNBT", at = @At("TAIL"), remap = false)
    private void cnpc$readYsmData(CompoundTag tag, CallbackInfo ci) {
        String model = tag != null && tag.contains(CNPC$MODEL_KEY, Tag.TAG_STRING)
                ? tag.getString(CNPC$MODEL_KEY) : null;
        String texture = tag != null && tag.contains(CNPC$TEXTURE_KEY, Tag.TAG_STRING)
                ? tag.getString(CNPC$TEXTURE_KEY) : null;
        this.cnpc$setYsmModel(model, texture);
    }

    @Inject(method = "save", at = @At("TAIL"), remap = false)
    private void cnpc$saveYsmData(CompoundTag tag, CallbackInfoReturnable<CompoundTag> cir) {
        if (tag == null) {
            return;
        }
        if (this.cnpc$ysmModel == null) {
            tag.remove(CNPC$MODEL_KEY);
            tag.remove(CNPC$TEXTURE_KEY);
            return;
        }
        tag.putString(CNPC$MODEL_KEY, this.cnpc$ysmModel);
        if (this.cnpc$ysmTexture == null) {
            tag.remove(CNPC$TEXTURE_KEY);
        } else {
            tag.putString(CNPC$TEXTURE_KEY, this.cnpc$ysmTexture);
        }
    }

    @Unique
    private static boolean valid(@Nullable String value) {
        return value != null && !value.isBlank() && value.length() <= CNPC$MAX_LENGTH;
    }
}
