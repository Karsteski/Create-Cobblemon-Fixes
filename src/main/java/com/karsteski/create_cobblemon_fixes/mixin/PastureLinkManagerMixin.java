package com.karsteski.create_cobblemon_fixes.mixin;

import com.cobblemon.mod.common.api.pasture.PastureLinkManager;
import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PastureLinkManager.class, remap = false)
public abstract class PastureLinkManagerMixin {
    // The function is static because the Cobblemon's Kotlin method getLinkByPlayer() is static
    // Note that the BlockPos passed in comes from the closerToCenterThan() call that we are redirecting, which is called on a BlockPos
    // The ServerPlayer parameter is captured from the enclosing function's parameters, getLinkByPlayer()
    @Redirect(method = "getLinkByPlayer(Lnet/minecraft/server/level/ServerPlayer;)Lcom/cobblemon/mod/common/api/pasture/PastureLink;",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/core/BlockPos;closerToCenterThan(Lnet/minecraft/core/Position;D)Z"),
            require = 1, expect = 1, allow = 1)
    private static boolean ccf$closerToCenterThanAccountingForSublevels(BlockPos pasturePosition, Position playerPosition, double range, ServerPlayer player)
    {
        return SableCompanion.INSTANCE.distanceSquaredWithSubLevels(player.level(), pasturePosition.getCenter(), playerPosition) < range * range;
    }

}
