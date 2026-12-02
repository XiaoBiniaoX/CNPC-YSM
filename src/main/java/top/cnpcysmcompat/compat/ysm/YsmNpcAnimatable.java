package top.cnpcysmcompat.compat.ysm;

import com.elfmcys.yesstevemodel.OOoOoooOOooO0o0000o0O0o0;
import com.elfmcys.yesstevemodel.o0O0oOooOo0OoOo0oOo00O00;
import com.elfmcys.yesstevemodel.oOo00OoOO00O000ooO0Oo00o;
import com.elfmcys.yesstevemodel.oOo0oO0OOo0ooOoo0oOo0oOo;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
final class YsmNpcAnimatable extends o0O0oOooOo0OoOo0oOo00O00<LivingEntity> {
    private static final int TEXTURE_RESOLUTION = 600;
    private String boundModel;
    private String boundTexture;
    private boolean controllersInstalled;
    private float lastPartialTick;
    private boolean globalClockRebased;
    private float globalClockOffset;
    final YsmNpcPoseBridge weaponPose = new YsmNpcPoseBridge();
    final YsmNpcAppearance appearance = new YsmNpcAppearance();

    YsmNpcAnimatable(LivingEntity entity) {
        super(entity, false);
    }

    boolean isBoundTo(LivingEntity entity) {
        return this.OO00OOOOo0Ooo0oo0o0Oo0OO() == entity;
    }

    boolean bindModel(String model, String texture) {
        if (!model.equals(this.boundModel) || !java.util.Objects.equals(texture, this.boundTexture)) {
            this.boundModel = model;
            this.weaponPose.restore();
            this.boundTexture = texture;
            this.globalClockRebased = false;
            this.Oo0Oo0o00O00Oo0OOoOOoooo(model, texture == null ? "" : texture);
        }
        // Poll asynchronous model resources before the bridge decides whether it can render.
        this.oOo0o0000OOOO0OooooO00oo();
        boolean ready = this.oOOo0Ooo0oOoo0O0OOOOo0oo();
        if (ready && !this.controllersInstalled) {
            this.controllersInstalled = YsmNpcAnimationControllers.install(this);
        }
        return ready;
    }

    @Override
    protected oOo00OoOO00O000ooO0Oo00o.Oo0Oo0o00O00Oo0OOoOOoooo o0OOooo0o0OO00OoOOOo0o0O(
            oOo0oO0OOo0ooOoo0oOo0oOo assembly, boolean isDefault) {
        return new Oo0Oo0o00O00Oo0OOoOOoooo(assembly, isDefault, true, true, TEXTURE_RESOLUTION);
    }

    @Override
    public OOoOoooOOooO0o0000o0O0o0 o0o0Oooo00OoOoOOOooo0000() {
        return this.O0ooooOO0oOo000O0Oo00OOO()
                .Oo0Oo0o00O00Oo0OOoOOoooo()
                .Oo0Oo0o00O00Oo0OOoOOoooo();
    }

    @Override
    protected void a_() {
        this.appearance.reset();
        this.controllersInstalled = YsmNpcAnimationControllers.install(this);
    }

    @Override
    protected void Oo0Oo0o00O00Oo0OOoOOoooo(float partialTick, boolean update) {
        super.Oo0Oo0o00O00Oo0OOoOOoooo(partialTick, update);
        this.appearance.prepare(this);
    }

    void setPartialTick(float partialTick) {
        this.lastPartialTick = partialTick;
    }

    float partialTick() { return Math.max(0, Math.min(lastPartialTick, 1)); }

    @Override
    protected void a_(boolean update) {
        this.weaponPose.beforeSample(this);
        super.a_(update);
    }

    @Override
    protected void Oo0Oo0o00O00Oo0OOoOOoooo(
            com.elfmcys.yesstevemodel.OO00O0o0OooOOOo00OO00o00<? extends
                    com.elfmcys.yesstevemodel.o0000OoOooO0oo0o0oooo0Oo<LivingEntity>> event,
            boolean update) {
        super.Oo0Oo0o00O00Oo0OOoOOoooo(event, update);
        this.weaponPose.apply(this, this.lastPartialTick);
    }

    @Override
    protected void Oo0Oo0o00O00Oo0OOoOOoooo(
            com.elfmcys.yesstevemodel.O0O00Oo0o0oO0oo0oO00OOoO<?> runtime,
            com.elfmcys.yesstevemodel.OO00O0o0OooOOOo00OO00o00<
                    com.elfmcys.yesstevemodel.o0000OoOooO0oo0o0oooo0Oo<LivingEntity>> event) {
        float globalTick = com.elfmcys.yesstevemodel.o0O0000ooOOO0O0oo0OOOoOo
                .Oo0Oo0o00O00Oo0OOoOOoooo() + Math.max(0.0F, Math.min(this.lastPartialTick, 1.0F));
        if (!this.globalClockRebased) {
            this.globalClockRebased = true;
            this.globalClockOffset = globalTick
                    - (Math.max(this.oooooooOOoOOoO00OooOo00O, 0.0F) + 0.05F);
        }
        event.Oo0Oo0o00O00Oo0OOoOOoooo = globalTick - this.globalClockOffset;
        super.Oo0Oo0o00O00Oo0OOoOOoooo(runtime, event);
    }

    @Override
    protected boolean Oo0Oo0o00O00Oo0OOoOOoooo(
            com.elfmcys.yesstevemodel.OO00O0o0OooOOOo00OO00o00<?> event) {
        return true;
    }
}
