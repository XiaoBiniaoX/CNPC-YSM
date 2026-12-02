package top.cnpcysmcompat.compat.ysm;

import com.elfmcys.yesstevemodel.O0oOo0OoO0O0o0000o0O00o0;
import com.elfmcys.yesstevemodel.O0O00Oo0o0oO0oo0oO00OOoO;
import com.elfmcys.yesstevemodel.O0Oooo00oOo00O00OoOOOooO;
import com.elfmcys.yesstevemodel.OO00O0o0OooOOOo00OO00o00;
import com.elfmcys.yesstevemodel.OooOO0OOOoO0oOO0OOOO0Ooo;
import com.elfmcys.yesstevemodel.oOO0OO0oO0oooo00OooooO0O;
import com.elfmcys.yesstevemodel.oOOoOOOoooOO000o00o0oooo;
import com.elfmcys.yesstevemodel.o0Oo0OooOoo0o0000o0oo0oo;
import com.elfmcys.yesstevemodel.oo000oooo0OOoo00O0o0OOOO;
import net.minecraft.nbt.CompoundTag;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcysmcompat.api.NpcYsmAppearanceData;
import top.cnpcysmcompat.editor.NpcAppearance;
import top.cnpcysmcompat.editor.client.NpcModelManifest;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.LinkedHashMap;

/** One runtime per bound NPC animatable; no player capabilities, packets, or global variables. */
final class YsmNpcAppearance {
    private static final O0oOo0OoO0O0o0000o0O00o0 CONTINUE = O0oOo0OoO0O0o0000o0O00o0.valueOf("CONTINUE");
    private static final O0oOo0OoO0O0o0000o0O00o0 STOP = O0oOo0OoO0O0o0000o0O00o0.valueOf("STOP");
    private final Roaming roaming = new Roaming();
    private final Map<int[], Float> configured = new LinkedHashMap<>();
    private String model = "";
    private NpcModelManifest manifest;
    private long configurationRevision = -1;
    private long animationRevision = -1;
    private boolean playing;

    void reset() {
        model = "";
        manifest = null;
        configurationRevision = -1;
        animationRevision = -1;
        roaming.values.clear();
        configured.clear();
        playing = false;
    }

    void prepare(YsmNpcAnimatable animatable) {
        if (!(animatable.OO00OOOOo0Ooo0oo0o0Oo0OO() instanceof EntityNPCInterface npc)) return;
        String currentModel = NpcAppearance.model(npc);
        if (!model.equals(currentModel) || manifest == null) {
            reset();
            model = currentModel;
            manifest = NpcModelManifest.load(model);
        }
        var data = (NpcYsmAppearanceData) npc;
        if (configurationRevision != data.cnpc$getYsmAppearanceRevision()) {
            configured.clear();
            roaming.values.clear();
            CompoundTag values = NpcAppearance.values(npc, model);
            for (var entry : manifest.supportedForms().entrySet()) {
                String savedKey = values.getAllKeys().stream().filter(key -> key.equalsIgnoreCase(entry.getKey()))
                        .findFirst().orElse(entry.getKey());
                if (!values.contains(savedKey, net.minecraft.nbt.Tag.TAG_ANY_NUMERIC)) continue;
                double value = values.getDouble(savedKey);
                if (!Double.isFinite(value)) continue;
                String[] names = entry.getKey().substring(entry.getKey().indexOf('.') + 1).split("\\.");
                int[] path = new int[names.length];
                boolean known = true;
                for (int i = 0; i < names.length; i++) {
                    path[i] = oOO0OO0oO0oooo00OooooO0O.o0OOooo0o0OO00OoOOOo0o0O(names[i]);
                    if (path[i] == Integer.MIN_VALUE) path[i] = oOO0OO0oO0oooo00OooooO0O
                            .o0OOooo0o0OO00OoOOOo0o0O(names[i].toLowerCase(Locale.ROOT));
                    known &= path[i] != Integer.MIN_VALUE;
                }
                if (known) configured.put(path, (float) entry.getValue().normalize(value));
            }
            configurationRevision = data.cnpc$getYsmAppearanceRevision();
        }
        // The query engine inserts this as variable.roaming before evaluating all NPC controllers.
        animatable.OoOOOOOo0oo0000oooOOOoOO().Oo0Oo0o00O00Oo0OOoOOoooo(roaming);
        // The ordinary v.* environment belongs to this NPC's engine. Reapply before evaluation,
        // after native preparation, so authored defaults cannot overwrite saved appearance inputs.
        var variables = (o0Oo0OooOoo0o0000o0oo0oo) animatable.OoOOOOOo0oo0000oooOOOoOO().O00OOOooOoooOoo0o0o0oO0O();
        configured.forEach((path, value) -> {
            if (path.length == 1) {
                variables.Oo0Oo0o00O00Oo0OOoOOoooo(path[0], value);
                return;
            }
            Object object = variables.o0OOooo0o0OO00OoOOOo0o0O(path[0]);
            if (!(object instanceof oOOoOOOoooOO000o00o0oooo)) {
                object = new Roaming();
                variables.Oo0Oo0o00O00Oo0OOoOOoooo(path[0], object);
            }
            var nested = (oOOoOOOoooOO000o00o0oooo) object;
            for (int i = 1; i < path.length - 1; i++) {
                Object child = nested.Oo0Oo0o00O00Oo0OOoOOoooo(path[i]);
                if (!(child instanceof oOOoOOOoooOO000o00o0oooo)) {
                    child = new Roaming();
                    nested.Oo0Oo0o00O00Oo0OOoOOoooo(path[i], child);
                }
                nested = (oOOoOOOoooOO000o00o0oooo) child;
            }
            nested.Oo0Oo0o00O00Oo0OOoOOoooo(path[path.length - 1], value);
        });
    }

    O0oOo0OoO0O0o0000o0O00o0 animation(OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event) {
        var animatable = event.o0OOooo0o0OO00OoOOOo0o0O();
        var npc = (EntityNPCInterface) animatable.OO00OOOOo0Ooo0oo0o0Oo0OO();
        var data = (NpcYsmAppearanceData) npc;
        var controller = event.o0OOO0o0o0OOo000oO00o00O();
        if (animationRevision != data.cnpc$getYsmAnimationRevision()) {
            animationRevision = data.cnpc$getYsmAnimationRevision();
            String animation = data.cnpc$getYsmAnimation();
            playing = false;
            controller.O00OOOooOoooOoo0o0o0oO0O();
            var clip = animation.isEmpty() ? null : animatable.OOOOo0O0oO0OOo0O0O0Oo0O0(animation);
            if (model.equals(data.cnpc$getYsmAnimationModel()) && !animation.isEmpty()
                    && clip != null && npc.level().getGameTime() - data.cnpc$getYsmAnimationStartedAt()
                    < clip.o0OOooo0o0OO00OoOOOo0o0O) {
                controller.Oo0Oo0o00O00Oo0OOoOOoooo(animation, OooOO0OOOoO0oOO0OOOO0Ooo.valueOf("PLAY_ONCE"));
                playing = true;
                return CONTINUE;
            }
        }
        if (playing && controller.Ooooo0oooO0oooOOOoO0000O()) playing = false;
        return playing ? CONTINUE : STOP;
    }

    /** A separate coded slot keeps its server clock out of locomotion and weapon controllers. */
    static final class Controller extends oo000oooo0OOoo00O0o0OOOO<YsmNpcAnimatable> {
        Controller(YsmNpcAnimatable animatable) {
            super(animatable, "cnpcysmcompat.extra", 0,
                    (event, evaluator) -> animatable.appearance.animation(event));
        }

        @Override
        public void Oo0Oo0o00O00Oo0OOoOOoooo(OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event,
                O0Oooo00oOo00O00OoOOOooO<O0O00Oo0o0oO0oo0oO00OOoO<?>> evaluator, boolean update) {
            var animatable = event.o0OOooo0o0OO00OoOOOo0o0O();
            var npc = (EntityNPCInterface) animatable.OO00OOOOo0Ooo0oo0o0Oo0OO();
            var data = (NpcYsmAppearanceData) npc;
            float originalClock = event.Oo0Oo0o00O00Oo0OOoOOoooo;
            try {
                boolean changed = animatable.appearance.animationRevision != data.cnpc$getYsmAnimationRevision();
                if (changed) {
                    // Initialize exactly once at time zero, then seek by sampling the native engine.
                    // Neither PLAY_ONCE nor a guessed completion timeout is sent every frame.
                    event.Oo0Oo0o00O00Oo0OOoOOoooo = 0;
                    super.Oo0Oo0o00O00Oo0OOoOOoooo(event, evaluator, false);
                }
                event.Oo0Oo0o00O00Oo0OOoOOoooo = Math.max(0,
                        npc.level().getGameTime() - data.cnpc$getYsmAnimationStartedAt() + animatable.partialTick());
                super.Oo0Oo0o00O00Oo0OOoOOoooo(event, evaluator, changed ? false : update);
            } finally {
                event.Oo0Oo0o00O00Oo0OOoOOoooo = originalClock;
            }
        }
    }

    private static final class Roaming implements oOOoOOOoooOO000o00o0oooo {
        private final Map<Integer, Object> values = new HashMap<>();
        @Override public Object Oo0Oo0o00O00Oo0OOoOOoooo(int id) { return values.get(id); }
        @Override public void Oo0Oo0o00O00Oo0OOoOOoooo(int id, Object value) { values.put(id, value); }
        @Override public oOOoOOOoooOO000o00o0oooo d_() {
            Roaming copy = new Roaming();
            copy.values.putAll(values);
            return copy;
        }
    }
}
