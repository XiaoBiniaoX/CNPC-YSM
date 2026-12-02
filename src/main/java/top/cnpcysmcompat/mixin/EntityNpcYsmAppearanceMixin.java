package top.cnpcysmcompat.mixin;

import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.EntityNPCInterface;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcysmcompat.api.NpcYsmAppearanceData;
import top.cnpcysmcompat.editor.NpcAppearance;

@Mixin(value = EntityNPCInterface.class, remap = false)
public abstract class EntityNpcYsmAppearanceMixin implements NpcYsmAppearanceData {
    @Unique private CompoundTag cnpc$ysmAppearance = new CompoundTag();
    @Unique private long cnpc$ysmAppearanceRevision;
    @Unique private String cnpc$ysmAnimation = "";
    @Unique private String cnpc$ysmAnimationModel = "";
    @Unique private long cnpc$ysmAnimationStartedAt;
    @Unique private long cnpc$ysmAnimationRevision;

    @Override public CompoundTag cnpc$getYsmAppearance() { return cnpc$ysmAppearance.copy(); }
    @Override public void cnpc$setYsmAppearance(CompoundTag tag) {
        cnpc$ysmAppearance = tag.copy();
        cnpc$ysmAppearanceRevision++;
    }
    @Override public long cnpc$getYsmAppearanceRevision() { return cnpc$ysmAppearanceRevision; }
    @Override public String cnpc$getYsmAnimation() { return cnpc$ysmAnimation; }
    @Override public String cnpc$getYsmAnimationModel() { return cnpc$ysmAnimationModel; }
    @Override public long cnpc$getYsmAnimationStartedAt() { return cnpc$ysmAnimationStartedAt; }
    @Override public long cnpc$getYsmAnimationRevision() { return cnpc$ysmAnimationRevision; }
    @Override public void cnpc$setYsmAnimation(String model, String animation, long startedAt, long revision) {
        cnpc$ysmAnimationModel = model;
        cnpc$ysmAnimation = animation;
        cnpc$ysmAnimationStartedAt = startedAt;
        cnpc$ysmAnimationRevision = revision;
    }

    @Inject(method = "m_7378_", at = @At(value = "INVOKE",
            target = "Lnoppes/npcs/entity/data/DataDisplay;readToNBT(Lnet/minecraft/nbt/CompoundTag;)V"), remap = false)
    private void cnpc$readAppearance(CompoundTag tag, CallbackInfo ci) {
        EntityNPCInterface npc = (EntityNPCInterface) (Object) this;
        NpcAppearance.STORE.prepareLoad(npc, tag);
        // Ordinary CNPC client updates omit our independently synchronized configuration.
        if (tag.contains(NpcAppearance.ROOT_KEY) || !npc.level().isClientSide) {
            cnpc$setYsmAppearance(tag.getCompound(NpcAppearance.ROOT_KEY));
        }
    }

    @Inject(method = "m_7380_", at = @At("RETURN"), remap = false)
    private void cnpc$saveAppearance(CompoundTag tag, CallbackInfo ci) {
        tag.put(NpcAppearance.ROOT_KEY, cnpc$ysmAppearance.copy());
        NpcAppearance.STORE.saveNpc((EntityNPCInterface) (Object) this, tag);
    }
}
