package dev.everysnow;

import net.minecraftforge.fml.util.thread.EffectiveSide;

/** Whether snow weather is on. Kept separately for the server and the client. */
public final class SnowState {
    public static volatile boolean server;
    public static volatile boolean client;

    public static boolean active() {
        return EffectiveSide.get().isClient() ? client : server;
    }
}
