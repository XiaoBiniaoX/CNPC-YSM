package top.cnpcysmcompat.editor.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.common.Mod;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcysmcompat.CnpcYsmCompat;
import top.cnpcysmcompat.api.NpcYsmAppearanceData;
import top.cnpcysmcompat.editor.NpcAppearanceNetwork;
import top.cnpcysmcompat.editor.NpcAppearanceWand;

@Mod.EventBusSubscriber(modid = CnpcYsmCompat.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class NpcAppearanceClient {
    private NpcAppearanceClient() {}

    @SubscribeEvent
    public static void colors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, layer) -> layer == 0 ? NpcAppearanceWand.COLOR : -1, NpcAppearanceWand.WAND.get());
    }

    public static void receive(NpcAppearanceNetwork.State state) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        var entity = minecraft.level.getEntity(state.id());
        if (!(entity instanceof EntityNPCInterface npc) || !state.uuid().equals(npc.getUUID())) return;
        ((NpcYsmAppearanceData) npc).cnpc$setYsmAppearance(state.configuration());
        receive(state.animation());
        if (state.open() && ModList.get().isLoaded("yes_steve_model")) {
            minecraft.setScreen(new NpcYsmRouletteScreen(npc, state.model()));
        }
    }

    public static void receive(NpcAppearanceNetwork.Animation packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) return;
        var entity = minecraft.level.getEntity(packet.id());
        if (entity instanceof EntityNPCInterface npc && packet.uuid().equals(npc.getUUID())) {
            ((NpcYsmAppearanceData) npc).cnpc$setYsmAnimation(packet.model(), packet.animation(), packet.startedAt(), packet.revision());
        }
    }
}
