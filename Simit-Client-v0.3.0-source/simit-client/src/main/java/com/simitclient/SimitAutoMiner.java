package com.simitclient;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Client-side tunnel helper. It uses the normal Minecraft interaction manager,
 * so multiplayer servers remain authoritative: protected blocks, permissions,
 * reach checks and server rules are not bypassed.
 */
public final class SimitAutoMiner {
    private enum Phase {
        SELECT,
        BREAK_LOWER,
        BREAK_UPPER,
        WALK
    }

    private static Phase phase = Phase.SELECT;
    private static Direction direction;
    private static BlockPos origin;
    private static BlockPos activeTarget;
    private static boolean breaking;
    private static double walkStartX;
    private static double walkStartZ;
    private static int walkTicks;
    private static int breakTicks;
    private static boolean forwardWasDown;
    private static boolean forwardOverridden;
    private static String status = "Kapalı";

    private SimitAutoMiner() {}

    public static void tick(Minecraft client) {
        if (!SimitSettings.isEnabled(SimitModule.AUTO_MINER)) {
            reset(client, "Kapalı");
            return;
        }

        if (client.player == null || client.level == null || client.gameMode == null) {
            reset(client, "Dünya bekleniyor");
            return;
        }

        if (client.screen != null) {
            releaseForward(client);
            stopBreaking(client);
            status = "Menü açık - beklemede";
            return;
        }

        if (phase == Phase.SELECT) {
            beginCycle(client);
        }

        BlockPos lower = origin.relative(direction);
        BlockPos upper = lower.above();

        if (phase == Phase.BREAK_LOWER || phase == Phase.BREAK_UPPER) {
            if (isLava(client, lower) || isLava(client, upper)) {
                turnRight(client, "Lav algılandı");
                return;
            }
            if (isUnbreakable(client, lower) || isUnbreakable(client, upper)) {
                turnRight(client, "Kırılamayan blok algılandı");
                return;
            }

            BlockPos target = phase == Phase.BREAK_LOWER ? lower : upper;
            BlockState state = client.level.getBlockState(target);
            if (state.isAir() || !state.getFluidState().isEmpty()) {
                stopBreaking(client);
                if (phase == Phase.BREAK_LOWER) {
                    phase = Phase.BREAK_UPPER;
                    status = "Üst blok kontrol ediliyor";
                } else {
                    phase = Phase.WALK;
                    walkTicks = 0;
                    status = "İlerlemeye hazır";
                }
                return;
            }

            if (!breaking || !target.equals(activeTarget)) {
                client.gameMode.startDestroyBlock(target, direction.getOpposite());
                activeTarget = target;
                breaking = true;
                breakTicks = 0;
            }

            // Multiplayer servers may reject a block break (for example in a
            // protected region). Never bypass that rejection; stop and turn away.
            breakTicks++;
            if (breakTicks > 400) {
                turnRight(client, "Blok kırılamadı veya sunucu izin vermedi");
                return;
            }

            client.gameMode.continueDestroyBlock(target, direction.getOpposite());
            if (client.level.getBlockState(target).isAir()) {
                stopBreaking(client);
                if (phase == Phase.BREAK_LOWER) {
                    phase = Phase.BREAK_UPPER;
                    status = "Alt blok kırıldı";
                } else {
                    phase = Phase.WALK;
                    walkTicks = 0;
                    status = "İki blok temizlendi";
                }
            } else {
                status = "Kırılıyor: " + state.getBlock().getName().getString();
            }
            return;
        }

        if (phase == Phase.WALK) {
            BlockPos destination = origin.relative(direction);
            BlockPos destinationHead = destination.above();
            BlockPos floor = destination.below();

            if (isLava(client, destination) || isLava(client, destinationHead) || isLava(client, floor)) {
                turnRight(client, "İleride lav var");
                return;
            }

            BlockState floorState = client.level.getBlockState(floor);
            if (floorState.isAir() || floorState.getCollisionShape(client.level, floor).isEmpty()) {
                turnRight(client, "Güvenli zemin yok");
                return;
            }

            if (walkTicks == 0) {
                walkStartX = client.player.getX();
                walkStartZ = client.player.getZ();
                forwardWasDown = client.options.keyUp.isDown();
                forwardOverridden = true;
            }

            client.options.keyUp.setDown(true);
            walkTicks++;

            double moved = (client.player.getX() - walkStartX) * direction.getStepX()
                    + (client.player.getZ() - walkStartZ) * direction.getStepZ();
            if (moved >= 0.95) {
                releaseForward(client);
                phase = Phase.SELECT;
                origin = null;
                walkTicks = 0;
                status = "1 blok ilerledi";
                return;
            }

            if (walkTicks > 50) {
                turnRight(client, "İlerleme engellendi");
                return;
            }

            status = "1 blok ilerliyor";
        }
    }

    private static void beginCycle(Minecraft client) {
        direction = Direction.fromYRot(client.player.getYRot());
        origin = client.player.blockPosition();
        phase = Phase.BREAK_LOWER;
        activeTarget = null;
        breaking = false;
        walkTicks = 0;
        status = "Öndeki iki blok kontrol ediliyor";
    }

    private static boolean isLava(Minecraft client, BlockPos pos) {
        return client.level.getBlockState(pos).getFluidState().is(FluidTags.LAVA);
    }

    private static boolean isUnbreakable(Minecraft client, BlockPos pos) {
        BlockState state = client.level.getBlockState(pos);
        return !state.isAir() && state.getFluidState().isEmpty()
                && state.getDestroySpeed(client.level, pos) < 0.0F;
    }

    private static void turnRight(Minecraft client, String reason) {
        stopBreaking(client);
        releaseForward(client);
        if (client.player != null) {
            if (direction == null) {
                direction = Direction.fromYRot(client.player.getYRot());
            }
            direction = direction.getClockWise();
            client.player.setYRot(Direction.getYRot(direction));
        }
        phase = Phase.SELECT;
        origin = null;
        activeTarget = null;
        walkTicks = 0;
        breakTicks = 0;
        status = reason + " - sağa dönüldü";
    }

    private static void stopBreaking(Minecraft client) {
        if (breaking && client.gameMode != null) {
            client.gameMode.stopDestroyBlock();
        }
        breaking = false;
        activeTarget = null;
        breakTicks = 0;
    }

    private static void releaseForward(Minecraft client) {
        if (forwardOverridden && client.options != null) {
            client.options.keyUp.setDown(forwardWasDown);
        }
        forwardOverridden = false;
    }

    private static void reset(Minecraft client, String newStatus) {
        stopBreaking(client);
        releaseForward(client);
        phase = Phase.SELECT;
        direction = null;
        origin = null;
        walkTicks = 0;
        breakTicks = 0;
        status = newStatus;
    }

    public static String getStatus() {
        return status;
    }
}
