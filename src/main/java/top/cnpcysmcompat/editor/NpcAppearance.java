package top.cnpcysmcompat.editor;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcplus.api.NbtSeparationApi;
import top.cnpcysmcompat.CnpcYsmCompat;
import top.cnpcysmcompat.api.NpcYsmAppearanceData;
import top.cnpcysmcompat.api.NpcYsmModelData;

@Mod.EventBusSubscriber(modid = CnpcYsmCompat.MOD_ID)
public final class NpcAppearance {
    public static final String ROOT_KEY = "CnpcYsmAppearance";
    public static final NbtSeparationApi STORE = NbtSeparationApi.register(
            new ResourceLocation(CnpcYsmCompat.MOD_ID, "appearance"), ROOT_KEY);

    private NpcAppearance() {}
    public static void initialize() { /* Initialize the registered store before worlds load. */ }

    public static String model(EntityNPCInterface npc) {
        String model = ((NpcYsmModelData) npc.display).cnpc$getYsmModel();
        return model == null ? "" : model;
    }

    public static void open(ServerPlayer player, EntityNPCInterface npc) {
        if (!NpcAppearanceWand.isHeldBy(player)) return;
        if (model(npc).isEmpty()) {
            player.displayClientMessage(Component.translatable("cnpcysmcompat.editor.no_model"), true);
            return;
        }
        NpcAppearanceNetwork.sendState(player, npc, true);
    }

    @SubscribeEvent(priority = EventPriority.HIGH)
    public static void interact(PlayerInteractEvent.EntityInteract event) {
        if (!(event.getTarget() instanceof EntityNPCInterface npc)
                || !event.getItemStack().is(NpcAppearanceWand.WAND.get())) return;
        if (event.getEntity() instanceof ServerPlayer player) open(player, npc);
        event.setCancellationResult(InteractionResult.sidedSuccess(event.getLevel().isClientSide));
        event.setCanceled(true);
    }

    @SubscribeEvent
    public static void startTracking(PlayerEvent.StartTracking event) {
        if (event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof EntityNPCInterface npc) {
            NpcAppearanceNetwork.sendState(player, npc, false);
        }
    }

    /** Trusted logical-server operation shared by the wheel and future script callers. No playback is saved. */
    public static boolean play(EntityNPCInterface npc, String animationId) {
        if (npc.level().isClientSide || !npc.isAlive() || model(npc).isEmpty()
                || animationId == null || animationId.length() > 256 || animationId.startsWith("#")) return false;
        var data = (NpcYsmAppearanceData) npc;
        data.cnpc$setYsmAnimation(model(npc), animationId, npc.level().getGameTime(),
                data.cnpc$getYsmAnimationRevision() + 1);
        NpcAppearanceNetwork.broadcastAnimation(npc);
        return true;
    }

    static void configure(EntityNPCInterface npc, String key, double value) {
        // Dedicated servers need no client model library. Only bounded numeric appearance values travel;
        // each viewing client additionally filters them through its current model's declared forms.
        if (!isVariableKey(key) || !Double.isFinite(value) || Math.abs(value) > 1_000_000) return;
        var data = (NpcYsmAppearanceData) npc;
        CompoundTag configuration = data.cnpc$getYsmAppearance();
        String model = model(npc);
        if (!model.equals(configuration.getString("Model"))) configuration = new CompoundTag();
        CompoundTag values = configuration.getCompound("Values");
        key = key.toLowerCase(java.util.Locale.ROOT);
        for (String existing : java.util.Set.copyOf(values.getAllKeys())) {
            if (!existing.equals(key) && existing.equalsIgnoreCase(key)) values.remove(existing);
        }
        if (values.size() >= 256 && !values.contains(key)) return;
        configuration.putString("Model", model);
        values.putDouble(key, value);
        configuration.put("Values", values);
        data.cnpc$setYsmAppearance(configuration);
        // Write immediately through Plus, also retained on subsequent native NPC saves.
        CompoundTag external = new CompoundTag();
        external.put(ROOT_KEY, configuration.copy());
        STORE.saveNpc(npc, external);
        NpcAppearanceNetwork.broadcastState(npc);
    }

    public static boolean isVariableKey(String key) {
        return key != null && key.length() <= 130
                && key.matches("(?i)(?:v|variable)\\.[a-z_][a-z_0-9]*(?:\\.[a-z_][a-z_0-9]*)*");
    }

    public static CompoundTag values(EntityNPCInterface npc, String model) {
        CompoundTag configuration = ((NpcYsmAppearanceData) npc).cnpc$getYsmAppearance();
        return model.equals(configuration.getString("Model")) && configuration.contains("Values", Tag.TAG_COMPOUND)
                ? configuration.getCompound("Values") : new CompoundTag();
    }
}
