package com.david.nuclear;

import net.minecraft.block.Blocks;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;

import java.util.ArrayList;
import java.util.List;

public class OptimizedExplosionManager {
    private static final List<ActiveExplosion> EXPLOSIONS = new ArrayList<>();

    public static void trigger(ServerWorld world, BlockPos center, int maxRadius) {
        Box damageBox = new Box(center).expand(maxRadius * 0.8);
        for (Entity entity : world.getOtherEntities(null, damageBox)) {
            if (entity instanceof LivingEntity living) {
                double dist = Math.sqrt(entity.squaredDistanceTo(center.getX(), center.getY(), center.getZ()));
                if (dist <= maxRadius * 0.8) {
                    living.damage(world, world.getDamageSources().explosion(null, null), 1000.0f);
                }
            }
        }
        world.spawnParticles(ParticleTypes.EXPLOSION_EMITTER, center.getX(), center.getY() + 2, center.getZ(), 15, 8.0, 8.0, 8.0, 0.1);
        EXPLOSIONS.add(new ActiveExplosion(world, center, maxRadius));
    }

    public static void tick(ServerWorld world) {
        EXPLOSIONS.removeIf(exp -> exp.world == world && exp.step());
    }

    private static class ActiveExplosion {
        final ServerWorld world;
        final BlockPos center;
        final int maxRadius;
        int currentRadius = 1;

        ActiveExplosion(ServerWorld world, BlockPos center, int maxRadius) {
            this.world = world;
            this.center = center;
            this.maxRadius = maxRadius;
        }

        boolean step() {
            for (int i = 0; i < 3; i++) {
                if (currentRadius > maxRadius) return true;
                carveShell(currentRadius);
                currentRadius++;
            }
            return false;
        }

        private void carveShell(int r) {
            int rSq = r * r;
            int prevRSq = (r - 1) * (r - 1);
            BlockPos.Mutable pos = new BlockPos.Mutable();

            for (int x = -r; x <= r; x++) {
                int xSq = x * x;
                for (int y = -r; y <= r; y++) {
                    int xySq = xSq + y * y;
                    if (xySq > rSq) continue;
                    int targetY = center.getY() + y;
                    if (targetY < world.getBottomY() || targetY > world.getTopYInclusive()) continue;

                    for (int z = -r; z <= r; z++) {
                        int distSq = xySq + z * z;
                        if (distSq <= rSq && distSq > prevRSq) {
                            pos.set(center.getX() + x, targetY, center.getZ() + z);
                            var state = world.getBlockState(pos);
                            if (!state.isAir() && state.getBlock() != Blocks.BEDROCK) {
                                world.setBlockState(pos, Blocks.AIR.getDefaultState(), 2);
                            }
                        }
                    }
                }
            }
        }
    }
}
