package top.cnpcysmcompat.api;

import org.jetbrains.annotations.Nullable;

public interface NpcYsmModelData {
    @Nullable String cnpc$getYsmModel();

    @Nullable String cnpc$getYsmTexture();

    void cnpc$setYsmModel(@Nullable String model, @Nullable String texture);
}
