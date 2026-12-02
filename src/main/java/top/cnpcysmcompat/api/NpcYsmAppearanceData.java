package top.cnpcysmcompat.api;

import net.minecraft.nbt.CompoundTag;

/** NPC-owned state. Configuration is saved; animation requests are transient. */
public interface NpcYsmAppearanceData {
    CompoundTag cnpc$getYsmAppearance();
    void cnpc$setYsmAppearance(CompoundTag configuration);
    long cnpc$getYsmAppearanceRevision();
    String cnpc$getYsmAnimation();
    String cnpc$getYsmAnimationModel();
    long cnpc$getYsmAnimationStartedAt();
    long cnpc$getYsmAnimationRevision();
    void cnpc$setYsmAnimation(String model, String animation, long startedAt, long revision);
}
