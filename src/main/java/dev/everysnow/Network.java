package dev.everysnow;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

/** Tells clients whether to draw snow. */
public final class Network {
    private static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation("everysnow", "main"), () -> "1", "1"::equals, "1"::equals);

    public record Sync(boolean active) {}

    public static void register() {
        CHANNEL.registerMessage(0, Sync.class,
                (msg, buf) -> buf.writeBoolean(msg.active()),
                buf -> new Sync(buf.readBoolean()),
                (msg, context) -> {
                    context.get().enqueueWork(() -> SnowState.client = msg.active());
                    context.get().setPacketHandled(true);
                });
    }

    public static void sendAll() {
        CHANNEL.send(PacketDistributor.ALL.noArg(), new Sync(SnowState.server));
    }

    public static void sendTo(ServerPlayer player) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new Sync(SnowState.server));
    }
}
