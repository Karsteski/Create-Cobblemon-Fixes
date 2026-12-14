package com.karsteski.create_cobblemon_fixes.mixin;

import com.cobblemon.mod.common.block.entity.PokemonPastureBlockEntity;
import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.karsteski.create_cobblemon_fixes.placement.PlacementBounds;
import dev.ryanhcode.sable.companion.SableCompanion;
import dev.ryanhcode.sable.companion.SubLevelAccess;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Position;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = PokemonPastureBlockEntity.class, remap = false)
public abstract class PasturePlacementMixin {
    @Shadow
    public abstract boolean isSafeFloor(Level level, BlockPos pos, PokemonEntity entity);

    @Inject(method = "makeSuitableY(Lnet/minecraft/world/level/Level;Lnet/minecraft/core/BlockPos;Lcom/cobblemon/mod/common/entity/pokemon/PokemonEntity;Lnet/minecraft/world/phys/AABB;)Lnet/minecraft/core/BlockPos;",
            at = @At("HEAD"), cancellable = true, require = 1)
    private void ccf$findSublevelPlacement(Level level, BlockPos candidate, PokemonEntity entity,
                                           AABB bounding_box, CallbackInfoReturnable<BlockPos> cir)
    {
        var companion = SableCompanion.INSTANCE;
        SubLevelAccess sublevel = companion.getContaining(level, candidate);
        if (sublevel == null) {
            // An unloaded sublevel cannot be projected, so let Cobblemon handle that case
            if (companion.isInPlotGrid(level, candidate)) {
                cir.setReturnValue(null);
            }
            return;
        }

        BlockPos selected = null;
        final boolean search_up = ccf$collides(level, entity, bounding_box, sublevel);

        // Mirror Cobblemon's logic here
        for (int offset = 1; offset < 16; ++offset) {
            int dy = search_up ? offset : -offset;
            AABB test_box = bounding_box.move(0.5, dy, 0.5);
            final boolean collision = ccf$collides(level, entity, test_box, sublevel);
            if (search_up ? collision : !collision) {
                continue;
            }
            BlockPos floor = candidate.offset(0, search_up ? offset - 1 : -offset, 0);
            final boolean safe_floor = companion.findIncludingSubLevels(
                    level, (Position) floor.getCenter(), true, sublevel,
                    (space, resolved_pos) -> isSafeFloor(level, resolved_pos, entity));
            if (safe_floor) {
                selected = candidate.offset(0, search_up ? offset : 1 - offset, 0);
                break;
            }
        }

        // Tether placement still needs the sublevel position
        cir.setReturnValue(selected);
    }

    @Unique
    private static boolean ccf$collides(Level level, PokemonEntity entity, AABB local_box,
                                        SubLevelAccess sublevel)
    {
        AABB global_box = PlacementBounds.transform(local_box, sublevel.logicalPose()::transformPosition);
        return level.collidesWithSuffocatingBlock(entity, global_box);
    }
}
