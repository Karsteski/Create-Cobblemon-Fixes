package com.karsteski.create_cobblemon_fixes.mixin;

import com.cobblemon.mod.common.api.storage.pc.link.ProximityPCLink;
import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.core.Position;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// We want the PC's distance check to take Sable sublevels into account
@Mixin(value= ProximityPCLink.class, remap = false)
public abstract class ProximityPCLinkMixin {
    @Redirect(method = "isPermitted(Lnet/minecraft/server/level/ServerPlayer;)Z",
        at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/Vec3;closerThan(Lnet/minecraft/core/Position;D)Z"),
            require = 1, expect = 1, allow = 1)
    private boolean ccf$closerThanAccountingForSublevels(Vec3 playerPosition, Position pcPosition, double range, ServerPlayer player)
    {
        return SableCompanion.INSTANCE.distanceSquaredWithSubLevels(player.level(), playerPosition, pcPosition) < range * range;
    }
}