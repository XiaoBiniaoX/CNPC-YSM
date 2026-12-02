package top.cnpcysmcompat.compat.ysm;

import com.elfmcys.yesstevemodel.OOOO0O0O000O000000oOOO0o;
import com.elfmcys.yesstevemodel.Oo0o00oOOo0OO000000O0oO0;
import com.elfmcys.yesstevemodel.OOOO0o0oo0o000oOOooOoOo0;
import com.elfmcys.yesstevemodel.Oo0OOo00Oo00oO00Ooo0O00O;
import com.elfmcys.yesstevemodel.o0OooO00ooo0OO000O0OoOoO;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.InteractionHand;
import top.cnpcysmcompat.compat.bettercombat.NpcCombatPose;
import top.cnpcysmcompat.compat.animation.NpcPoseSource;
import top.cnpcysmcompat.compat.animation.NpcPoseSource.Action;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.IdentityHashMap;
import java.util.Map;

/** Per-animatable pose bracket. Only verified humanoid semantics are touched. */
final class YsmNpcPoseBridge {
    private final NpcPoseSource source = new NpcPoseSource();
    private final List<SavedBone> saved = new ArrayList<>();
    private final EnumMap<Action, String> nativeClips = new EnumMap<>(Action.class);
    private Action action = Action.NONE;
    private Action recording = Action.NONE;
    private boolean fallbackRoot;
    private OOOO0O0O000O000000oOOO0o currentModel;
    private ItemStack currentWeapon = ItemStack.EMPTY;
    private ResourceLocation currentGun;
    private Object combatAttack;
    private InteractionHand combatSwing;
    private String samplingController;
    private boolean combatQuery;
    private final Map<OOOO0o0oo0o000oOOooOoOo0, Playback> observed = new IdentityHashMap<>();
    private final Map<OOOO0o0oo0o000oOOooOoOo0, Oo0OOo00Oo00oO00Ooo0O00O> nativeCombat = new IdentityHashMap<>();

    void beforeSample(YsmNpcAnimatable animatable) {
        restore();
        Action next = this.source.action(animatable.OO00OOOOo0Ooo0oo0o0Oo0OO());
        var model = animatable.OOOoOO000000o0o0oOooo0o0();
        var weapon = animatable.OO00OOOOo0Ooo0oo0o0Oo0OO().getMainHandItem();
        var gun = com.elfmcys.yesstevemodel.OOO0O0O0oo0ooooo00oOOOO0.o0OOooo0o0OO00OoOOOo0o0O(weapon);
        // Equipment sync replaces ItemStack objects even while the same gun keeps firing.
        if (model != this.currentModel || weapon.getItem() != this.currentWeapon.getItem()
                || !java.util.Objects.equals(gun, this.currentGun)) {
            this.nativeClips.clear();
            this.observed.clear();
            this.nativeCombat.clear();
            this.combatAttack = null;
            this.combatSwing = null;
        }
        this.currentModel = model;
        this.currentWeapon = weapon;
        this.currentGun = gun;
        this.action = next;
        Object attack = next == Action.COMBAT
                ? NpcCombatPose.attack(animatable.OO00OOOOo0Ooo0oo0o0Oo0OO()) : null;
        if (attack != this.combatAttack) {
            this.combatAttack = attack;
            this.nativeCombat.clear();
            // Native sampling can be rate-limited; retain the start until swingState consumes it.
            this.combatSwing = attack == null ? null
                    : NpcCombatPose.hand(animatable.OO00OOOOo0Ooo0oo0o0Oo0OO());
        }
        if (next != Action.BLADE) this.nativeClips.remove(Action.BLADE);
        this.fallbackRoot = false;
    }

    void restore() {
        this.saved.forEach(SavedBone::restore);
        this.saved.clear();
    }

    void recordAs(Action action) {
        this.recording = action;
    }

    void bladePlaybackFinished() {
        this.nativeClips.remove(Action.BLADE);
    }

    Action action() {
        return this.action;
    }

    InteractionHand consumeCombatSwing() {
        InteractionHand hand = this.combatSwing;
        this.combatSwing = null;
        return hand;
    }

    void controllerSample(String controller) {
        this.samplingController = controller;
        this.combatQuery = false;
    }

    String combatAnimation(YsmNpcAnimatable animatable) {
        this.combatQuery = true;
        return NpcCombatPose.animationName(animatable.OO00OOOOo0Ooo0oo0o0Oo0OO());
    }

    void playback(YsmNpcAnimatable animatable, OOOO0o0oo0o000oOOooOoOo0 engine, float time) {
        if (this.samplingController == null || !(this.combatQuery
                || this.samplingController.equals("player.swing")
                || this.samplingController.startsWith("player.pre_swing")
                || this.samplingController.startsWith("player.post_swing"))) return;
        var clip = engine.O00OOOooOoooOoo0o0o0oO0O();
        float age = engine.Oo0Oo0o00O00Oo0OOoOOoooo(time);
        Playback previous = this.observed.put(engine, new Playback(clip, age));
        if (this.combatAttack == null || clip == null || engine.oo0OoO00oOoo000O0000o0oo()) return;
        if (!this.combatQuery && previous != null && previous.clip == clip && age + 0.5F >= previous.age) return;
        var defaults = o0OooO00ooo0OO000O0OoOoO.oOOOo0OOO0ooooo0O00OO0o0()
                .Oo0Oo0o00O00Oo0OOoOOoooo().O00OOOooOoooOoo0o0o0oO0O();
        if (clip == defaults.get(clip.Oo0Oo0o00O00Oo0OOoOOoooo)) return;
        var model = animatable.OOOoOO000000o0o0oOooo0o0();
        for (var track : clip.oooooooOOoOOoO00OooOo00O) {
            var bone = model.O00OOOooOoooOoo0o0o0oO0O().get(track.o0OOooo0o0OO00OoOOOo0o0O);
            if (bone != null && (!track.O00OOOooOoooOoo0o0o0oO0O.isEmpty()
                    || !track.oOOOo0OOO0ooooo0O00OO0o0.isEmpty())
                    && (model.OOOOo0O0oO0OOo0O0O0Oo0O0().contains(bone)
                    || model.oo0OoO00oOoo000O0000o0oo().contains(bone)
                    || "LeftLeg".equals(bone.oOOo0Ooo0oOoo0O0OOOOo0oo())
                    || "RightLeg".equals(bone.oOOo0Ooo0oOoo0O0OOOOo0oo()))) {
                this.nativeCombat.put(engine, clip);
                return;
            }
        }
    }

    void requested(YsmNpcAnimatable animatable, String clip) {
        if (this.recording == Action.NONE || "empty".equals(clip)) return;
        if (this.recording == Action.BLADE && "slashblade:none".equals(clip)) {
            this.nativeClips.remove(Action.BLADE);
            return;
        }
        if (animatable.OOOOo0O0oO0OOo0O0O0Oo0O0(clip) != null) {
            this.nativeClips.put(this.recording, clip);
        } else {
            this.nativeClips.remove(this.recording);
        }
    }

    void apply(YsmNpcAnimatable animatable, float partialTick) {
        OOOO0O0O000O000000oOOO0o model = animatable.OOOoOO000000o0o0oOooo0o0();
        // Once an actual authored attack owns this start, let its recovery/idle remain native.
        if (this.action == Action.COMBAT && !this.nativeCombat.isEmpty()) return;
        if (this.action == Action.NONE || model == null || this.nativeClips.containsKey(this.action)) return;
        var scratch = this.source.model();
        ModelPart[] parts = {scratch.head, scratch.body, scratch.leftArm, scratch.rightArm,
                scratch.leftLeg, scratch.rightLeg};
        List<Oo0o00oOOo0OO000000O0oO0> left = model.OOOOo0O0oO0OOo0O0O0Oo0O0();
        List<Oo0o00oOOo0OO000000O0oO0> right = model.oo0OoO00oOoo000O0000o0oo();
        List<Oo0o00oOOo0OO000000O0oO0> head = model.oOOOooO00oo0oOooooOO0Oo0();
        Oo0o00oOOo0OO000000O0oO0 body = null;
        for (var bone : left) {
            if (!right.contains(bone) || !head.contains(bone)) break;
            body = bone;
        }
        Oo0o00oOOo0OO000000O0oO0[] bones = {head.isEmpty() ? null : head.get(head.size() - 1), body,
                named(left, "LeftArm"), named(right, "RightArm"),
                named(model.O00OOOooOoooOoo0o0o0oO0O().values(), "LeftLeg"),
                named(model.O00OOOooOoooOoo0o0o0oO0O().values(), "RightLeg")};
        if (bones[2] == null || bones[3] == null) return;
        float[][] positions = new float[parts.length][3];
        for (int i = 0; i < parts.length; i++) {
            ModelPart part = parts[i];
            part.resetPose();
            positions[i] = new float[]{part.x, part.y, part.z};
            if (bones[i] != null) {
                part.xRot = -bones[i].Oo0Oo0o00O00Oo0OOoOOoooo();
                part.yRot = -bones[i].o0OOooo0o0OO00OoOOOo0o0O();
                part.zRot = bones[i].O00OOOooOoooOoo0o0o0oO0O();
            }
        }
        this.source.sample(animatable.OO00OOOOo0Ooo0oo0o0Oo0OO(), partialTick, sampled -> {
            for (int i = 0; i < parts.length; i++) {
                if (bones[i] == null) continue;
                var bone = bones[i];
                var part = parts[i];
                this.saved.add(new SavedBone(bone));
                bone.Oo0Oo0o00O00Oo0OOoOOoooo(-part.xRot);
                bone.o0OOooo0o0OO00OoOOOo0o0O(-part.yRot);
                bone.O00OOOooOoooOoo0o0o0oO0O(part.zRot);
                bone.oOOOo0OOO0ooooo0O00OO0o0(bone.oOOOo0OOO0ooooo0O00OO0o0() + part.x - positions[i][0]);
                bone.OOOOo0O0oO0OOo0O0O0Oo0O0(bone.OOOOo0O0oO0OOo0O0O0Oo0O0() - part.y + positions[i][1]);
                bone.Ooooo0oooO0oooOOOoO0000O(bone.Ooooo0oooO0oooOOOoO0000O() + part.z - positions[i][2]);
            }
        });
        this.fallbackRoot = this.action == Action.BLADE || this.action == Action.COMBAT;
    }

    void root(YsmNpcAnimatable animatable, PoseStack pose, float partialTick) {
        if (!this.fallbackRoot) return;
        // Conjugate the producer's vanilla Y-down/model-origin transform into YSM's Y-up space.
        pose.translate(0, 1.501, 0);
        pose.scale(-1, -1, 1);
        this.source.root(animatable.OO00OOOOo0Ooo0oo0o0Oo0OO(), pose, partialTick);
        pose.scale(-1, -1, 1);
        pose.translate(0, -1.501, 0);
    }

    private static Oo0o00oOOo0OO000000O0oO0 named(Iterable<Oo0o00oOOo0OO000000O0oO0> bones, String name) {
        for (var bone : bones) if (name.equals(bone.oOOo0Ooo0oOoo0O0OOOOo0oo())) return bone;
        return null;
    }

    private record SavedBone(Oo0o00oOOo0OO000000O0oO0 bone, float rx, float ry, float rz,
                             float x, float y, float z) {
        SavedBone(Oo0o00oOOo0OO000000O0oO0 bone) {
            this(bone, bone.Oo0Oo0o00O00Oo0OOoOOoooo(), bone.o0OOooo0o0OO00OoOOOo0o0O(),
                    bone.O00OOOooOoooOoo0o0o0oO0O(), bone.oOOOo0OOO0ooooo0O00OO0o0(),
                    bone.OOOOo0O0oO0OOo0O0O0Oo0O0(), bone.Ooooo0oooO0oooOOOoO0000O());
        }

        void restore() {
            bone.Oo0Oo0o00O00Oo0OOoOOoooo(rx);
            bone.o0OOooo0o0OO00OoOOOo0o0O(ry);
            bone.O00OOOooOoooOoo0o0o0oO0O(rz);
            bone.oOOOo0OOO0ooooo0O00OO0o0(x);
            bone.OOOOo0O0oO0OOo0O0O0Oo0O0(y);
            bone.Ooooo0oooO0oooOOOoO0000O(z);
        }
    }

    private record Playback(Oo0OOo00Oo00oO00Ooo0O00O clip, float age) { }
}
