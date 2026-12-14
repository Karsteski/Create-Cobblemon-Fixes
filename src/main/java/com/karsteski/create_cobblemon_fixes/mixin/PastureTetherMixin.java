package com.karsteski.create_cobblemon_fixes.mixin;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.karsteski.create_cobblemon_fixes.placement.TetherBounds;
import dev.ryanhcode.sable.companion.SableCompanion;
import net.minecraft.core.Position;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = PokemonEntity.class, remap = false)
public abstract class PastureTetherMixin {
    @Redirect(method = "tick()V",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/world/phys/AABB;contains(DDD)Z"),
            require = 1, expect = 1, allow = 1)
    private boolean ccf$checkTetherInPastureBlockCoordinateSpace(AABB bounding_box, double x, double y, double z)
    {
        var pokemon_entity = (PokemonEntity) (Object) this;

        var tether = pokemon_entity.getTethering();
        if (tether == null) {
            return bounding_box.contains(x, y, z);
        }

        var sublevel = SableCompanion.INSTANCE.getContaining(pokemon_entity.level(), tether.getPasturePos());
        if (sublevel == null) {
            return bounding_box.contains(x, y, z);
        }

        Vec3 global_position = SableCompanion.INSTANCE.projectOutOfSubLevel(pokemon_entity.level(),
                (Position) new Vec3(x, y, z));
        return TetherBounds.contains(bounding_box, global_position, sublevel.logicalPose());
    }
}
