package org.polyfrost.polyhitbox.mixin;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.polyfrost.polyhitbox.render.HitboxRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
public class BlockCacheMixin {
    @Inject(method = "setBlocksDirty", at = @At("HEAD"))
    private void polyhitbox$blockChanged(BlockPos pos, BlockState oldState, BlockState newState, CallbackInfo ci) {
        HitboxRenderer.onBlocksChanged();
    }

    @Inject(method = "onChunkLoaded", at = @At("HEAD"))
    private void polyhitbox$chunkLoaded(ChunkPos pos, CallbackInfo ci) {
        HitboxRenderer.onBlocksChanged();
    }

    @Inject(method = "unload", at = @At("HEAD"))
    private void polyhitbox$chunkUnloaded(LevelChunk chunk, CallbackInfo ci) {
        HitboxRenderer.onBlocksChanged();
    }
}
