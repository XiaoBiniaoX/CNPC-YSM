package top.cnpcysmcompat.compat.ysm;

import com.elfmcys.yesstevemodel.O0Oooo00oOo00O00OoOOOooO;
import com.elfmcys.yesstevemodel.O0oOo0OoO0O0o0000o0O00o0;
import com.elfmcys.yesstevemodel.O0ooO0o0O0O0ooooOO0o00OO;
import com.elfmcys.yesstevemodel.OOO0O0O0oo0ooooo00oOOOO0;
import com.elfmcys.yesstevemodel.OO00O0o0OooOOOo00OO00o00;
import com.elfmcys.yesstevemodel.OoOO00oOOooOOOo0OooO0000;
import com.elfmcys.yesstevemodel.OOo0ooo0oOOO0O0OoOOoO0OO;
import com.elfmcys.yesstevemodel.Oo0OOo00Oo00oO00Ooo0O00O;
import com.elfmcys.yesstevemodel.Oo0o0o0o0OOo0000ooo00o00;
import com.elfmcys.yesstevemodel.OoO00O0oOo0000oo0OOO0oO0;
import com.elfmcys.yesstevemodel.OoO0o0ooOO0ooOo0oO0oOOoo;
import com.elfmcys.yesstevemodel.OooOO0OOOoO0oOO0OOOO0Ooo;
import com.elfmcys.yesstevemodel.OoOO00O00O0o0OooOoO0O0oo;
import com.elfmcys.yesstevemodel.oOO0000O0oO0o0OooOOO0oO0;
import com.elfmcys.yesstevemodel.oOooO00OOoOoOOoo0OoOOOOO;
import com.elfmcys.yesstevemodel.oOOoOOOo00OOO00OoOOoo000;
import com.elfmcys.yesstevemodel.oO000ooO00OO000oOOoo0OoO;
import com.elfmcys.yesstevemodel.oO00o00OoO0OO0O0oooooO0o;
import com.elfmcys.yesstevemodel.oO00oooOoOo0O0oOo000o0Oo;
import com.elfmcys.yesstevemodel.oOOO0Oo0O00oo0O0oO0OooO0;
import com.elfmcys.yesstevemodel.oOooOOOOo0O0O0o00ooo000o;
import com.elfmcys.yesstevemodel.ooOo0OoOoo0ooOOoOO0o000O;
import it.unimi.dsi.fastutil.objects.Object2ReferenceMap;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.phys.AABB;
import top.cnpcysmcompat.compat.animation.NpcPoseSource.Action;
import top.cnpcysmcompat.compat.pathfinding.NpcSurfaceAttachment;

import java.util.ArrayList;
import java.util.List;

final class YsmNpcAnimationControllers {
    private static final float MIN_SPEED = 0.003F;
    private static final O0oOo0OoO0O0o0000o0O00o0 CONTINUE = O0oOo0OoO0O0o0000o0O00o0.valueOf("CONTINUE");
    private static final O0oOo0OoO0O0o0000o0O00o0 STOP = O0oOo0OoO0O0o0000o0O00o0.valueOf("STOP");
    private static final OooOO0OOOoO0oOO0OOOO0Ooo LOOP = OooOO0OOOoO0oOO0OOOO0Ooo.valueOf("LOOP");
    private static final OooOO0OOOoO0oOO0OOOO0Ooo PLAY_ONCE = OooOO0OOOoO0oOO0OOOO0Ooo.valueOf("PLAY_ONCE");

    private YsmNpcAnimationControllers() {
    }

    @SuppressWarnings("unchecked")
    static boolean install(YsmNpcAnimatable animatable) {
        var assembly = animatable.O0ooooOO0oOo000O0Oo00OOO();
        if (assembly == null || assembly.Oo0Oo0o00O00Oo0OOoOOoooo() == null
                || assembly.O00OOOooOoooOoo0o0o0oO0O() == null) {
            return false;
        }

        Oo0o0o0o0OOo0000ooo00o00 bundle = assembly.Oo0Oo0o00O00Oo0OOoOOoooo();
        OoO00O0oOo0000oo0OOO0oO0 resources = assembly.O00OOOooOoooOoo0o0o0oO0O();
        DataProvider provider = new DataProvider();
        List<oO00o00OoO0OO0O0oooooO0o<YsmNpcAnimatable>> installers = new ArrayList<>();
        // These native predicates accept LivingAnimatable and read this NPC's event only.
        // Their evaluator argument is unused in YSM 2.6.5.
        var holdMain = (oOOO0Oo0O00oo0O0oO0OooO0<YsmNpcAnimatable>) (Object) new oOO0000O0oO0o0OooOOO0oO0();
        var holdOff = (oOOO0Oo0O00oo0O0oO0OooO0<YsmNpcAnimatable>) (Object) new OoOO00O00O0o0OooOoO0O0oo();
        var use = (oOOO0Oo0O00oo0O0oO0OooO0<YsmNpcAnimatable>) (Object) new oOooO00OOoOoOOoo0OoOOOOO();

        parallel(installers, "pre_parallel", provider, bundle, resources, false);
        binder(installers, "vehicle", provider, bundle, resources, 0.1F,
                YsmNpcAnimationControllers::vehicleState);
        binder(installers, "pre_main", provider, bundle, resources, 0.0F,
                (entity, event) -> STOP);
        slot(installers, "main", 0.1F, YsmNpcAnimationControllers::mainState);
        binder(installers, "post_main", provider, bundle, resources, 0.0F,
                (entity, event) -> STOP);

        binder(installers, "pre_hold", provider, bundle, resources, 0.0F,
                (entity, event) -> STOP);
        binder(installers, "hold_offhand", provider, bundle, resources, 0.1F,
                (entity, event) -> holdOff.Oo0Oo0o00O00Oo0OOoOOoooo(event, (O0Oooo00oOo00O00OoOOOooO<?>) null));
        binder(installers, "hold_mainhand", provider, bundle, resources, 0.1F,
                (entity, event) -> nativeRequest(event, Action.HOLD,
                        () -> holdMain.Oo0Oo0o00O00Oo0OOoOOoooo(event, (O0Oooo00oOo00O00OoOOOooO<?>) null)));
        binder(installers, "post_hold", provider, bundle, resources, 0.0F,
                (entity, event) -> STOP);
        binder(installers, "fire", provider, bundle, resources, 0.0F,
                YsmNpcAnimationControllers::fireState);

        binder(installers, "pre_swing", provider, bundle, resources, 0.0F,
                (entity, event) -> STOP);
        binder(installers, "swing", provider, bundle, resources, 0.0F,
                YsmNpcAnimationControllers::swingState);
        binder(installers, "post_swing", provider, bundle, resources, 0.0F,
                (entity, event) -> STOP);
        binder(installers, "pre_use", provider, bundle, resources, 0.0F,
                (entity, event) -> STOP);
        binder(installers, "use", provider, bundle, resources, 0.1F,
                (entity, event) -> use.Oo0Oo0o00O00Oo0OOoOOoooo(event, (O0Oooo00oOo00O00OoOOOooO<?>) null));
        binder(installers, "post_use", provider, bundle, resources, 0.0F,
                (entity, event) -> STOP);
        binder(installers, "passenger", provider, bundle, resources, 0.1F,
                (entity, event) -> STOP);
        binder(installers, "cap", provider, bundle, resources, 0.0F,
                (entity, event) -> STOP);
        parallel(installers, "parallel", provider, bundle, resources, true);
        installers.add(new OoOO00oOOooOOOo0OooO0000<YsmNpcAnimatable>(
                "player", "armor", provider,
                (name, entity, slot) -> new oO00oooOoOo0O0oOo000o0Oo<>(
                        entity, name, 0.0F,
                        (oOOO0Oo0O00oo0O0oO0OooO0<YsmNpcAnimatable>) (Object)
                                new OOo0ooo0oOOO0O0OoOOoO0OO(slot)))
                .process(bundle, resources));

        installers.add((npc, consumer) -> consumer.accept(new YsmNpcAppearance.Controller(npc)));

        for (oO00o00OoO0OO0O0oooooO0o<YsmNpcAnimatable> installer : installers) {
            if (installer != null) {
                installer.create(animatable, animatable::Oo0Oo0o00O00Oo0OOoOOoooo);
            }
        }
        return true;
    }

    private static void slot(List<oO00o00OoO0OO0O0oooooO0o<YsmNpcAnimatable>> out,
                             String name, float transition, NpcPredicate predicate) {
        out.add((animatable, consumer) -> consumer.accept(new oO00oooOoOo0O0oOo000o0Oo<>(
                animatable, "player." + name, transition, new Adapter(predicate))));
    }

    private static void binder(List<oO00o00OoO0OO0O0oooooO0o<YsmNpcAnimatable>> out,
                               String name, DataProvider provider, Oo0o0o0o0OOo0000ooo00o00 bundle,
                               OoO00O0oOo0000oo0OOO0oO0 resources, float transition,
                               NpcPredicate predicate) {
        O0ooO0o0O0O0ooooOO0o00OO<YsmNpcAnimatable, Oo0o0o0o0OOo0000ooo00o00> binder =
                new O0ooO0o0O0O0ooooOO0o00OO<>("player", name, provider,
                        (key, animatable) -> new oO00oooOoOo0O0oOo000o0Oo<>(
                                animatable, key, transition, new Adapter(predicate)));
        out.add(binder.process(bundle, resources));
        if (!declaresBareSlot(name, provider, bundle, resources)) {
            slot(out, name, transition, predicate);
        }
    }

    private static boolean declaresBareSlot(String name, DataProvider provider,
                                              Oo0o0o0o0OOo0000ooo00o00 bundle,
                                              OoO00O0oOo0000oo0OOO0oO0 resources) {
        return provider.O00OOOooOoooOoo0o0o0oO0O(bundle, resources).containsKey("player." + name)
                || resources.O00OOOooOoooOoo0o0o0oO0O().containsKey("player_ctrl_" + name);
    }

    private static void parallel(List<oO00o00OoO0OO0O0oooooO0o<YsmNpcAnimatable>> out,
                                 String name, DataProvider provider,
                                 Oo0o0o0o0OOo0000ooo00o00 bundle,
                                 OoO00O0oOo0000oo0OOO0oO0 resources, boolean deprecatedMode) {
        OoO0o0ooOO0ooOo0oO0oOOoo<YsmNpcAnimatable, Oo0o0o0o0OOo0000ooo00o00> processor =
                new OoO0o0ooOO0ooOo0oO0oOOoo<>("player", name, true, provider,
                        (key, animatable, animation) -> new oO00oooOoOo0O0oOo000o0Oo<>(
                                animatable, key, 0.0F,
                                animation == null ? new Adapter((entity, event) -> STOP)
                                        : new NamedAnimation(animation), deprecatedMode));
        out.add(processor.process(bundle, resources));
    }

    private static O0oOo0OoO0O0o0000o0O00o0 mainState(
            LivingEntity entity, OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event) {
        boolean preview = YsmFacade.isPreview();
        Direction support = preview ? null : NpcSurfaceAttachment.supportNormal(entity);
        float speed = preview ? 0.0F : walkSpeed(entity, support);
        if (entity.isDeadOrDying()) return playMain(entity, event, "death", PLAY_ONCE);
        if (entity.isAutoSpinAttack()) return playMain(entity, event, "riptide", LOOP);
        if (entity.getPose() == Pose.SLEEPING) return playMain(entity, event, "sleep", LOOP);
        if (entity.isSwimming()) return playMain(entity, event, "swim", LOOP);
        if (entity.getPose() == Pose.SWIMMING) {
            return playMain(entity, event, speed > MIN_SPEED ? "climb" : "climbing", LOOP);
        }
        if (!preview && support == null && entity.onClimbable()) {
            double vertical = entity.getY() - entity.yo;
            return playMain(entity, event, vertical > 0 ? "ladder_up"
                    : vertical < 0 ? "ladder_down" : "ladder_stillness", LOOP);
        }
        if (entity.getPose() == Pose.FALL_FLYING && entity.isFallFlying()) {
            return playMain(entity, event, "elytra_fly", LOOP);
        }
        boolean grounded = preview || support != null || hasGroundSupport(entity);
        if (entity.isInWater() && !grounded) return playMain(entity, event, "swim_stand", LOOP);
        if (entity.hurtTime > 0) return playMain(entity, event, "attacked", PLAY_ONCE);
        if (!grounded && !entity.isInWater()) return playMain(entity, event, "jump", LOOP);
        if (grounded && entity.getPose() == Pose.CROUCHING) {
            return playMain(entity, event, speed > MIN_SPEED ? "sneak" : "sneaking", LOOP);
        }
        if (grounded && entity.isSprinting()) return playMain(entity, event, "run", LOOP);
        return playMain(entity, event, grounded && speed > MIN_SPEED ? "walk" : "idle", LOOP);
    }

    private static O0oOo0OoO0O0o0000o0O00o0 playMain(
            LivingEntity entity, OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event,
            String animation, OooOO0OOOoO0oOO0OOOO0Ooo loop) {
        O0oOo0OoO0O0o0000o0O00o0 state = oOOoOOOo00OOO00OoOOoo000
                .Oo0Oo0o00O00Oo0OOoOOoooo(entity, event, animation, loop);
        if (state != null) return state;
        state = OOO0O0O0oo0ooooo00oOOOO0
                .Oo0Oo0o00O00Oo0OOoOOoooo(entity, event, animation, loop);
        return state == null ? play(event, animation, loop) : state;
    }

    private static float walkSpeed(LivingEntity entity, Direction support) {
        double dx = entity.getX() - entity.xo;
        double dy = entity.getY() - entity.yo;
        double dz = entity.getZ() - entity.zo;
        return (float) Math.sqrt(switch (support == null ? Direction.Axis.Y : support.getAxis()) {
            case X -> dy * dy + dz * dz;
            case Y -> dx * dx + dz * dz;
            case Z -> dx * dx + dy * dy;
        });
    }

    private static boolean hasGroundSupport(LivingEntity entity) {
        if (entity.onGround()) return true;
        // Spawn/reset may precede the first ground update. Test only the thin foot pad,
        // so a nearby wall or ceiling cannot turn a genuine fall into grounded motion.
        AABB box = entity.getBoundingBox();
        AABB feet = new AABB(box.minX, box.minY - 0.01D, box.minZ,
                box.maxX, box.minY, box.maxZ);
        return entity.level().getBlockCollisions(entity, feet).iterator().hasNext();
    }

    private static O0oOo0OoO0O0o0000o0O00o0 vehicleState(
            LivingEntity entity, OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event) {
        var vehicle = entity.getVehicle();
        if (vehicle == null || !vehicle.isAlive()) return STOP;
        if (vehicle instanceof net.minecraft.world.entity.animal.Pig && has(event, "ride_pig")) {
            return play(event, "ride_pig", LOOP);
        }
        if (vehicle instanceof net.minecraft.world.entity.vehicle.Boat && has(event, "boat")) {
            return play(event, "boat", LOOP);
        }
        if (vehicle instanceof net.minecraft.world.entity.Saddleable && has(event, "ride")) {
            return play(event, "ride", LOOP);
        }
        return has(event, "sit") ? play(event, "sit", LOOP) : STOP;
    }

    private static O0oOo0OoO0O0o0000o0O00o0 swingState(
            LivingEntity entity, OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event) {
        YsmNpcAnimatable animatable = event.o0OOooo0o0OO00OoOOOo0o0O();
        // A model-authored SA clip can span several native combo stages.
        if (event.o0OOO0o0o0OOo000oO00o00O().Ooooo0oooO0oooOOOoO0000O()) {
            animatable.weaponPose.bladePlaybackFinished();
        }
        int format = animatable.O0ooooOO0oOo000O0Oo00OOO().Ooooo0oooO0oooOOOoO0000O()
                .oOOOo0OOO0ooooo0O00OO0o0();
        if (!entity.isSleeping() && oOOoOOOo00OOO00OoOOoo000.Oo0Oo0o00O00Oo0OOoOOoooo(entity.getMainHandItem())) {
            String bladeAction = oOOoOOOo00OOO00OoOOoo000.Oo0Oo0o00O00Oo0OOoOOoooo(event);
            if (!bladeAction.isBlank()) {
                return nativeRequest(event, Action.BLADE,
                        () -> has(event, bladeAction)
                                ? oOOO0Oo0O00oo0O0oO0OooO0.Oo0Oo0o00O00Oo0OOoOOoooo(event, bladeAction, PLAY_ONCE, format)
                                : CONTINUE);
            }
        }
        InteractionHand combatHand = animatable.weaponPose.consumeCombatSwing();
        if ((!entity.swinging && combatHand == null) || entity.isSleeping()) return CONTINUE;
        if (combatHand != null || entity.swingTime == 0 && animatable.Ooooo0oooO0oooOOOoO0000O()
                .Oo0Oo0o00O00Oo0OOoOOoooo(1)) {
            event.o0OOO0o0o0OOo000oO00o00O().OOOOo0O0oO0OOo0O0O0Oo0O0();
        }
        var conditions = animatable.OOoOOoOO00ooo0Ooo0o000O0();
        InteractionHand hand = combatHand == null ? entity.swingingArm : combatHand;
        boolean mainHand = hand == InteractionHand.MAIN_HAND;
        var condition = mainHand ? conditions.Oo0Oo0o00O00Oo0OOoOOoooo()
                : conditions.o0OOooo0o0OO00OoOOOo0o0O();
        String animation = condition == null ? null
                : condition.Oo0Oo0o00O00Oo0OOoOOoooo(entity, hand);
        if (animation == null || animation.isBlank()) {
            animation = mainHand ? "swing_hand" : "swing_offhand";
        }
        return oOOO0Oo0O00oo0O0oO0OooO0.Oo0Oo0o00O00Oo0OOoOOoooo(
                event, animation, PLAY_ONCE, format);
    }

    private static O0oOo0OoO0O0o0000o0O00o0 fireState(
            LivingEntity entity, OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event) {
        Action action = event.o0OOooo0o0OO00OoOOOo0o0O().weaponPose.action();
        if (action == Action.HOLD || action == Action.BLADE || action == Action.COMBAT) action = Action.NONE;
        O0oOo0OoO0O0o0000o0O00o0 state = nativeRequest(event, action,
                () -> OOO0O0O0oo0ooooo00oOOOO0.o0OOooo0o0OO00OoOOOo0o0O(entity.getMainHandItem(), event));
        return state == null ? STOP : state;
    }

    private static O0oOo0OoO0O0o0000o0O00o0 nativeRequest(
            OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event, Action action,
            java.util.function.Supplier<O0oOo0OoO0O0o0000o0O00o0> request) {
        var pose = event.o0OOooo0o0OO00OoOOOo0o0O().weaponPose;
        pose.recordAs(action);
        try {
            return request.get();
        } finally {
            pose.recordAs(Action.NONE);
        }
    }

    private static boolean has(OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event, String name) {
        YsmNpcAnimatable animatable = event.o0OOooo0o0OO00OoOOOo0o0O();
        return animatable != null && animatable.OOOOo0O0oO0OOo0O0O0Oo0O0(name) != null;
    }

    private static O0oOo0OoO0O0o0000o0O00o0 play(
            OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event, String name,
            OooOO0OOOoO0oOO0OOOO0Ooo loop) {
        event.o0OOO0o0o0OOo000oO00o00O().Oo0Oo0o00O00Oo0OOoOOoooo(name, loop);
        return CONTINUE;
    }

    private interface NpcPredicate {
        O0oOo0OoO0O0o0000o0O00o0 test(
                LivingEntity entity, OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event);
    }

    private record Adapter(NpcPredicate delegate)
            implements oOOO0Oo0O00oo0O0oO0OooO0<YsmNpcAnimatable> {
        @Override
        public O0oOo0OoO0O0o0000o0O00o0 Oo0Oo0o00O00Oo0OOoOOoooo(
                OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event,
                O0Oooo00oOo00O00OoOOOooO<?> evaluator) {
            YsmNpcAnimatable animatable = event.o0OOooo0o0OO00OoOOOo0o0O();
            return animatable == null ? STOP
                    : this.delegate.test(animatable.OO00OOOOo0Ooo0oo0o0Oo0OO(), event);
        }
    }

    private record NamedAnimation(String animationName)
            implements oOOO0Oo0O00oo0O0oO0OooO0<YsmNpcAnimatable> {
        @Override
        public O0oOo0OoO0O0o0000o0O00o0 Oo0Oo0o00O00Oo0OOoOOoooo(
                OO00O0o0OooOOOo00OO00o00<YsmNpcAnimatable> event,
                O0Oooo00oOo00O00OoOOOooO<?> evaluator) {
            event.o0OOO0o0o0OOo000oO00o00O().Oo0Oo0o00O00Oo0OOoOOoooo(this.animationName, LOOP);
            return CONTINUE;
        }
    }

    private static final class DataProvider
            implements oOooOOOOo0O0O0o00ooo000o<Oo0o0o0o0OOo0000ooo00o00> {
        @Override
        public Object2ReferenceMap<String, ooOo0OoOoo0ooOOoOO0o000O> O00OOOooOoooOoo0o0o0oO0O(
                Oo0o0o0o0OOo0000ooo00o00 bundle, OoO00O0oOo0000oo0OOO0oO0 resources) {
            return bundle.oo0OoO00oOoo000O0000o0oo();
        }

        @Override
        public Object2ReferenceMap<String, Oo0OOo00Oo00oO00Ooo0O00O> o0OOooo0o0OO00OoOOOo0o0O(
                Oo0o0o0o0OOo0000ooo00o00 bundle, OoO00O0oOo0000oo0OOO0oO0 resources) {
            return bundle.O00OOOooOoooOoo0o0o0oO0O();
        }

        @Override
        public oO000ooO00OO000oOOoo0OoO Oo0Oo0o00O00Oo0OOoOOoooo(
                Oo0o0o0o0OOo0000ooo00o00 bundle, OoO00O0oOo0000oo0OOO0oO0 resources) {
            return bundle.Ooooo0oooO0oooOOOoO0000O().Oo0Oo0o00O00Oo0OOoOOoooo();
        }
    }
}
