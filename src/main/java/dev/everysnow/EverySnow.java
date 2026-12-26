package dev.everysnow;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.TimeArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.event.server.ServerStoppedEvent;
import net.minecraftforge.fml.common.Mod;

@Mod("everysnow")
public class EverySnow {
    private static final int DEFAULT_TICKS = 1_000_000;

    public EverySnow() {
        Network.register();
        MinecraftForge.EVENT_BUS.addListener(this::commands);
        MinecraftForge.EVENT_BUS.addListener(this::otherWeatherCommand);
        MinecraftForge.EVENT_BUS.addListener(this::tick);
        MinecraftForge.EVENT_BUS.addListener((ServerStartedEvent e) ->
                SnowState.server = SnowData.get(e.getServer()).active);
        MinecraftForge.EVENT_BUS.addListener((ServerStoppedEvent e) -> SnowState.server = false);
        MinecraftForge.EVENT_BUS.addListener((PlayerEvent.PlayerLoggedInEvent e) -> {
            if (e.getEntity() instanceof ServerPlayer player) Network.sendTo(player);
        });
    }

    private void commands(RegisterCommandsEvent event) {
        event.getDispatcher().register(Commands.literal("weather")
                .requires(s -> s.hasPermission(2))
                .then(Commands.literal("snow")
                        .executes(c -> start(c.getSource(), DEFAULT_TICKS, 8))
                        .then(Commands.argument("duration", TimeArgument.time(1))
                                .executes(c -> start(c.getSource(),
                                        IntegerArgumentType.getInteger(c, "duration"), 8))
                                .then(Commands.argument("maxLayers", IntegerArgumentType.integer(1, 8))
                                        .executes(c -> start(c.getSource(),
                                                IntegerArgumentType.getInteger(c, "duration"),
                                                IntegerArgumentType.getInteger(c, "maxLayers")))))));
    }

    private static int start(CommandSourceStack source, int ticks, int layers) {
        MinecraftServer server = source.getServer();
        SnowData data = SnowData.get(server);
        if (!data.active) {
            data.previousHeight = server.overworld().getGameRules()
                    .getInt(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT);
        }
        data.active = true;
        data.setDirty();
        setHeight(server, layers);
        server.overworld().setWeatherParameters(0, ticks, true, false);
        SnowState.server = true;
        Network.sendAll();
        source.sendSuccess(() -> Component.literal("Snowing everywhere, up to " + layers + " layers"), true);
        return 1;
    }

    private static void stop(MinecraftServer server) {
        SnowData data = SnowData.get(server);
        data.active = false;
        data.setDirty();
        setHeight(server, data.previousHeight);
        SnowState.server = false;
        Network.sendAll();
    }

    private static void setHeight(MinecraftServer server, int layers) {
        server.getCommands().performPrefixedCommand(
                server.createCommandSourceStack().withSuppressedOutput(),
                "gamerule snowAccumulationHeight " + layers);
    }

    // /weather clear, rain or thunder ends snow mode.
    private void otherWeatherCommand(CommandEvent event) {
        String command = event.getParseResults().getReader().getString().replaceFirst("^/", "");
        if (SnowState.server && command.matches("(minecraft:)?weather (clear|rain|thunder).*")) {
            stop(event.getParseResults().getContext().getSource().getServer());
        }
    }

    // So does the weather running out, or sleeping through it.
    private void tick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && SnowState.server
                && event.level instanceof ServerLevel level && level.dimension() == Level.OVERWORLD
                && !level.getLevelData().isRaining()) {
            stop(level.getServer());
        }
    }
}
