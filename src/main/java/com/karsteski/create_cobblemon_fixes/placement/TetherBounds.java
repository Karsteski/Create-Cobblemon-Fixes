package com.karsteski.create_cobblemon_fixes.placement;

import dev.ryanhcode.sable.companion.math.Pose3dc;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class TetherBounds {
    private TetherBounds() {};

    public static boolean contains(AABB local_bounding_box, Vec3 global_position, Pose3dc pasture_block_pose) {
        // If there is no pose, the pasture block is not on a sable sublevel, and no coordinate-space conversion is necessary
        Vec3 local_position = pasture_block_pose == null ? global_position : pasture_block_pose.transformPositionInverse(global_position);

        return local_bounding_box.contains(local_position);
    }
}
