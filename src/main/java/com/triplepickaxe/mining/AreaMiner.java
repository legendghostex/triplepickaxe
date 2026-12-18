package com.triplepickaxe.mining;

import com.triplepickaxe.enchantment.TripleEnchantments;
import com.triplepickaxe.util.BlockPlane;
import java.util.Map;
import java.util.WeakHashMap;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.block.BlockState;
import net.minecraft.block.FluidBlock;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;

public final class AreaMiner {
    private static final Map<PlayerEntity, Direction> FACES = new WeakHashMap<>();
    /** Re-entrancy guard: extra blocks must not trigger the mechanic again. */
    private static boolean mining = false;

    private AreaMiner() {}

    public static void register() {
        // Block still exists here, so the hit face can be raycast on the server.
        PlayerBlockBreakEvents.BEFORE.register((world, player, pos, state, be) -> {
            if (!mining && !world.isClient && player instanceof ServerPlayerEntity
                    && TripleEnchantments.has(world, player.getMainHandStack())) {
                FACES.put(player, faceOf(world, player, pos));
            }
            return true;
        });
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, be) -> {
            if (mining || !(world instanceof ServerWorld sw) || !(player instanceof ServerPlayerEntity sp)) return;
            Direction face = FACES.remove(player);
            if (face == null) return;
            mineArea(sw, sp, pos, face);
        });
    }

    private static Direction faceOf(World world, PlayerEntity p, BlockPos pos) {
        Vec3d start = p.getCameraPosVec(1.0F);
        Vec3d look = p.getRotationVec(1.0F);
        Vec3d end = start.add(look.multiply(p.getBlockInteractionRange() + 1.0));
        BlockHitResult hit = world.raycast(new RaycastContext(start, end,
                RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.NONE, p));
        if (hit.getType() == HitResult.Type.BLOCK && hit.getBlockPos().equals(pos)) return hit.getSide();
        return Direction.getFacing(look.x, look.y, look.z).getOpposite();
    }

    private static void mineArea(ServerWorld world, ServerPlayerEntity player, BlockPos center, Direction face) {
        mining = true;
        try {
            for (BlockPos target : BlockPlane.around(center, face)) {
                ItemStack tool = player.getMainHandStack();
                // Tool broke or was swapped mid-process: stop.
                if (!TripleEnchantments.has(world, tool)) break;
                if (!canBreak(world, target, tool)) continue;
                player.interactionManager.tryBreakBlock(target);
            }
        } finally {
            mining = false;
        }
    }

    private static boolean canBreak(ServerWorld world, BlockPos pos, ItemStack tool) {
        if (world.isOutOfHeightLimit(pos) || !world.getWorldBorder().contains(pos) || !world.isChunkLoaded(pos)) return false;
        BlockState s = world.getBlockState(pos);
        if (s.isAir() || s.getBlock() instanceof FluidBlock) return false;
        if (s.getHardness(world, pos) < 0) return false; // bedrock etc.
        return !s.isToolRequired() || tool.isSuitableFor(s);
    }
}
