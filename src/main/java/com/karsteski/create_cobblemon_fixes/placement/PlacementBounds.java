package com.karsteski.create_cobblemon_fixes.placement;

import java.util.function.UnaryOperator;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class PlacementBounds {
    private PlacementBounds() {};

    // Creates a bounding box defined with 8 corners, as two corners aren't sufficient after rotation
    public static AABB transform(AABB bounding_box, UnaryOperator<Vec3> transform) {
        double minX = Double.POSITIVE_INFINITY;
        double minY = Double.POSITIVE_INFINITY;
        double minZ = Double.POSITIVE_INFINITY;

        double maxX = Double.NEGATIVE_INFINITY;
        double maxY = Double.NEGATIVE_INFINITY;
        double maxZ = Double.NEGATIVE_INFINITY;

        for (int corner = 0; corner < 8; ++corner) {
            Vec3 point = transform.apply(new Vec3(
                    (corner & 1) == 0 ? bounding_box.minX : bounding_box.maxX,
                    (corner & 2) == 0 ? bounding_box.minY : bounding_box.maxY,
                    (corner & 4) == 0 ? bounding_box.minZ : bounding_box.maxZ));

            minX = Math.min(minX, point.x);
            minY = Math.min(minY, point.y);
            minZ = Math.min(minZ, point.z);

            maxX = Math.max(maxX, point.x);
            maxY = Math.max(maxY, point.y);
            maxZ = Math.max(maxZ, point.z);
        }

        return new AABB(minX, minY, minZ, maxX, maxY, maxZ);
    }
}
