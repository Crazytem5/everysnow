package dev.everysnow.mixin;

import dev.everysnow.SnowState;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

// Every biome, vanilla or modded, is a Biome, so this covers Biomes O' Plenty too.
@Mixin(Biome.class)
public abstract class BiomeMixin {

    // Dry biomes (desert, savanna, badlands) need this to show any weather.
    @Inject(method = "hasPrecipitation", at = @At("HEAD"), cancellable = true)
    private void everysnow$hasPrecipitation(CallbackInfoReturnable<Boolean> cir) {
        if (SnowState.active()) cir.setReturnValue(true);
    }

    @Inject(method = "getPrecipitationAt", at = @At("HEAD"), cancellable = true)
    private void everysnow$precipitation(BlockPos pos, CallbackInfoReturnable<Biome.Precipitation> cir) {
        if (SnowState.active()) cir.setReturnValue(Biome.Precipitation.SNOW);
    }

    // Vanilla's rules minus the temperature check. Water freezing is left alone.
    // ServerLevel only, so newly generated chunks are not affected.
    @Inject(method = "shouldSnow", at = @At("HEAD"), cancellable = true)
    private void everysnow$shouldSnow(LevelReader level, BlockPos pos, CallbackInfoReturnable<Boolean> cir) {
        if (!SnowState.server || !(level instanceof ServerLevel world) || world.dimension() != Level.OVERWORLD) {
            return;
        }
        boolean result = false;
        if (pos.getY() >= world.getMinBuildHeight() && pos.getY() < world.getMaxBuildHeight()
                && world.getBrightness(LightLayer.BLOCK, pos) < 10) {
            BlockState state = world.getBlockState(pos);
            result = (state.isAir() || state.is(Blocks.SNOW))
                    && Blocks.SNOW.defaultBlockState().canSurvive(world, pos);
        }
        cir.setReturnValue(result);
    }
}
