package com.triplepickaxe.util;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public final class BlockPlane {
    private BlockPlane() {}

    /** 8 blocks around center, in the plane perpendicular to the hit face. */
    public static List<BlockPos> around(BlockPos c, Direction face) {
        List<BlockPos> list = new ArrayList<>(8);
        for (int a = -1; a <= 1; a++) {
            for (int b = -1; b <= 1; b++) {
                if (a == 0 && b == 0) continue;
                switch (face.getAxis()) {
                    case X -> list.add(c.add(0, a, b));
                    case Y -> list.add(c.add(a, 0, b));
                    case Z -> list.add(c.add(a, b, 0));
                }
            }
        }
        return list;
    }
}
