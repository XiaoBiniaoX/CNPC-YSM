package top.cnpcysmcompat.editor;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import noppes.npcs.entity.EntityNPCInterface;
import top.cnpcysmcompat.CnpcYsmCompat;
import top.cnpcysmcompat.api.NpcYsmAppearanceData;
import top.cnpcysmcompat.editor.client.NpcAppearanceClient;

import java.util.UUID;
import java.util.function.Supplier;

public final class NpcAppearanceNetwork {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(CnpcYsmCompat.MOD_ID, "appearance"), () -> "2", "2"::equals, "2"::equals);
    public static final int CONFIGURE = 0, PLAY = 1;

    private NpcAppearanceNetwork() {}

    public static void register() {
        CHANNEL.messageBuilder(Request.class, 0, NetworkDirection.PLAY_TO_SERVER)
                .encoder(Request::encode).decoder(Request::decode).consumerMainThread(Request::handle).add();
        CHANNEL.messageBuilder(State.class, 1, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(State::encode).decoder(State::decode).consumerMainThread(State::handle).add();
        CHANNEL.messageBuilder(Animation.class, 2, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(Animation::encode).decoder(Animation::decode).consumerMainThread(Animation::handle).add();
    }

    public static void request(EntityNPCInterface npc, String model, int operation, String key, double value) {
        CHANNEL.sendToServer(new Request(npc.getId(), npc.getUUID(), model, operation, key, value));
    }

    public static void sendState(ServerPlayer player, EntityNPCInterface npc, boolean open) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), state(npc, open));
    }

    static void broadcastState(EntityNPCInterface npc) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> npc), state(npc, false));
    }

    static void broadcastAnimation(EntityNPCInterface npc) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> npc), animation(npc));
    }

    private static Animation animation(EntityNPCInterface npc) {
        var data = (NpcYsmAppearanceData) npc;
        return new Animation(npc.getId(), npc.getUUID(), data.cnpc$getYsmAnimationModel(),
                data.cnpc$getYsmAnimation(), data.cnpc$getYsmAnimationStartedAt(), data.cnpc$getYsmAnimationRevision());
    }

    private static State state(EntityNPCInterface npc, boolean open) {
        return new State(npc.getId(), npc.getUUID(), NpcAppearance.model(npc),
                ((NpcYsmAppearanceData) npc).cnpc$getYsmAppearance(), open, animation(npc));
    }

    private record Request(int id, UUID uuid, String model, int operation, String key, double value) {
        void encode(FriendlyByteBuf b) {
            b.writeVarInt(id).writeUUID(uuid).writeUtf(model, 256);
            b.writeByte(operation);
            b.writeUtf(key, 256).writeDouble(value);
        }
        static Request decode(FriendlyByteBuf b) {
            return new Request(b.readVarInt(), b.readUUID(), b.readUtf(256), b.readUnsignedByte(), b.readUtf(256), b.readDouble());
        }
        void handle(Supplier<NetworkEvent.Context> context) {
            ServerPlayer player = context.get().getSender();
            if (player == null || !NpcAppearanceWand.isHeldBy(player)) return;
            var entity = player.level().getEntity(id);
            if (!(entity instanceof EntityNPCInterface npc) || !uuid.equals(npc.getUUID()) || !npc.isAlive()
                    || player.distanceToSqr(npc) > 64 || model.isEmpty() || !model.equals(NpcAppearance.model(npc))) return;
            if (operation == CONFIGURE) NpcAppearance.configure(npc, key, value);
            if (operation == PLAY) NpcAppearance.play(npc, key);
        }
    }

    public record State(int id, UUID uuid, String model, CompoundTag configuration, boolean open, Animation animation) {
        void encode(FriendlyByteBuf b) {
            b.writeVarInt(id).writeUUID(uuid).writeUtf(model, 256).writeNbt(configuration).writeBoolean(open);
            animation.encode(b);
        }
        static State decode(FriendlyByteBuf b) {
            return new State(b.readVarInt(), b.readUUID(), b.readUtf(256), b.readNbt(), b.readBoolean(), Animation.decode(b));
        }
        void handle(Supplier<NetworkEvent.Context> context) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> NpcAppearanceClient.receive(this));
        }
    }

    public record Animation(int id, UUID uuid, String model, String animation, long startedAt, long revision) {
        void encode(FriendlyByteBuf b) {
            b.writeVarInt(id).writeUUID(uuid).writeUtf(model, 256).writeUtf(animation, 256);
            b.writeLong(startedAt).writeLong(revision);
        }
        static Animation decode(FriendlyByteBuf b) {
            return new Animation(b.readVarInt(), b.readUUID(), b.readUtf(256), b.readUtf(256), b.readLong(), b.readLong());
        }
        void handle(Supplier<NetworkEvent.Context> context) {
            DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> NpcAppearanceClient.receive(this));
        }
    }
}
