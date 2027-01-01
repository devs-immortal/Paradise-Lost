package net.id.paradise_lost.mixin.entity;

import net.id.paradise_lost.entity.MinecartFloatPoseAccess;
import net.id.paradise_lost.particle.ParadiseLostParticleTypes;
import net.id.paradise_lost.util.minecart.MinecartFlightHelper;
import net.id.paradise_lost.util.minecart.MinecartFloatDebugHelper;
import net.id.paradise_lost.util.minecart.MinecartFloatPoseHelper;
import net.id.paradise_lost.util.minecart.MinecartFloatRenderHelper;
import net.id.paradise_lost.util.minecart.MinecartFloatRotationHelper;
import net.id.paradise_lost.util.minecart.MinecartFloatStateHelper;
import net.id.paradise_lost.util.minecart.MinecartRailConnectHelper;
import net.id.paradise_lost.util.minecart.MinecartRailLocatorHelper;
import net.id.paradise_lost.util.minecart.MinecartRailLookaheadHelper;
import net.id.paradise_lost.util.minecart.MinecartRailMotionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.entity.vehicle.VehicleEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractMinecart.class)
public abstract class AbstractMinecartEntityMixin extends VehicleEntity implements MinecartFloatPoseAccess {

    /**
     * Short noclip window so the cart clears the rail block without a multi-tick physics hitch.
     */
    @Unique
    private static final int EXIT_GRACE_TICKS = 2;

    @Unique
    private float paradiseLost$railRenderYaw;

    @Unique
    private float paradiseLost$railRenderPitch;

    @Unique
    private boolean paradiseLost$hasRailRenderPose;

    @Unique
    private int paradiseLost$exitGrace;

    @Unique
    private int paradiseLost$noDescentPathTicks;

    @Unique
    private boolean paradiseLost$wasOffRail;

    @Unique
    private int paradiseLost$openAirClimbGrace;

    @Unique
    private boolean paradiseLost$vanillaTrack;

    @Unique
    private boolean paradiseLost$ghostRedirect;

    @Shadow
    protected abstract void moveAlongTrack(BlockPos pos, BlockState state);

    @Unique
    private boolean paradiseLost$cornerNoclip;

    @Unique
    private double paradiseLost$enterX;

    @Unique
    private double paradiseLost$enterY;

    @Unique
    private double paradiseLost$enterZ;

    @Unique
    private Vec3 paradiseLost$enterMotion = Vec3.ZERO;

    protected AbstractMinecartEntityMixin(EntityType<?> entityType, Level world) {
        super(entityType, world);
    }

    @Shadow
    protected abstract double getMaxSpeed();

    /**
     * A floating cart is not driving over the block below it, so honey and soul sand must not drag it to a halt.
     */
    @Override
    public float getBlockSpeedFactor() {
        if (MinecartFloatStateHelper.isFloating((AbstractMinecart) (Object) this)) {
            return 1.0F;
        }
        return super.getBlockSpeedFactor();
    }

    @Override
    public void paradiseLost$setRailRenderPose(float yaw, float pitch) {
        paradiseLost$railRenderYaw = yaw;
        paradiseLost$railRenderPitch = pitch;
        paradiseLost$hasRailRenderPose = true;
    }

    @Override
    public float paradiseLost$getRailRenderYaw() {
        return paradiseLost$railRenderYaw;
    }

    @Override
    public float paradiseLost$getRailRenderPitch() {
        return paradiseLost$railRenderPitch;
    }

    @Override
    public boolean paradiseLost$hasRailRenderPose() {
        return paradiseLost$hasRailRenderPose;
    }

    @Override
    public void paradiseLost$clearRailRenderPose() {
        paradiseLost$hasRailRenderPose = false;
        paradiseLost$railRenderYaw = 0.0F;
        paradiseLost$railRenderPitch = 0.0F;
    }

    @Override
    public void paradiseLost$setOpenAirClimbGrace(int ticks) {
        paradiseLost$openAirClimbGrace = Math.max(0, ticks);
    }

    @Override
    public int paradiseLost$getOpenAirClimbGrace() {
        return paradiseLost$openAirClimbGrace;
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void paradiseLost$loadLegacyFloating(CompoundTag tag, CallbackInfo ci) {
        MinecartFloatStateHelper.loadLegacyNbt((AbstractMinecart) (Object) this, tag);
    }

    /**
     * Off-rail float only: force the vanilla off-track render path (entity yaw/pitch). Don't rewrite seated
     * {@code getPos}/{@code getPosOffs}, that broke curve posing (offs collapsed to renderer fell back to stuck entity
     * yaw on corners).
     */
    @Inject(method = "getPos(DDD)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"), cancellable = true)
    private void paradiseLost$skipFloatingRailSnap(double x, double y, double z, CallbackInfoReturnable<Vec3> cir) {
        if (MinecartFloatRenderHelper.shouldSkipRailRenderSnap((AbstractMinecart) (Object) this)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "getPosOffs(DDDD)Lnet/minecraft/world/phys/Vec3;", at = @At("HEAD"), cancellable = true)
    private void paradiseLost$skipFloatingRailOffs(
        double x,
        double y,
        double z,
        double offset,
        CallbackInfoReturnable<Vec3> cir
    ) {
        if (MinecartFloatRenderHelper.shouldSkipRailRenderSnap((AbstractMinecart) (Object) this)) {
            cir.setReturnValue(null);
        }
    }

    @Inject(method = "moveAlongTrack", at = @At("HEAD"), cancellable = true)
    private void paradiseLost$skipMidairRailResnap(BlockPos pos, BlockState state, CallbackInfo ci) {
        AbstractMinecart cart = (AbstractMinecart) (Object) this;
        MinecartRailLocatorHelper.noteApproachPitch(cart);
        try {
            paradiseLost$beforeTrack(cart, pos, state, ci);
        } finally {
            if (ci.isCancelled()) {
                MinecartRailLocatorHelper.clearApproachPitch();
            }
        }
    }

    @Unique
    private void paradiseLost$beforeTrack(AbstractMinecart cart, BlockPos pos, BlockState state, CallbackInfo ci) {
        paradiseLost$vanillaTrack = false;
        paradiseLost$enterX = getX();
        paradiseLost$enterY = getY();
        paradiseLost$enterZ = getZ();
        paradiseLost$enterMotion = getDeltaMovement();
        boolean leftRails = level().isClientSide()
                ? MinecartFloatStateHelper.isOffRail(cart)
                : paradiseLost$wasOffRail;
        if (!level().isClientSide()
                && paradiseLost$wasOffRail
                && MinecartFloatStateHelper.isFloating(cart)
                && !MinecartRailLocatorHelper.isMidairAboveRail(cart, pos, true)) {
            // Still climbing past a floor/corner, don't seat yet or the tilt drops out.
            if (MinecartFloatRotationHelper.shouldDeferSlopeToCornerHardSeat(cart, pos, state)) {
                MinecartFloatRotationHelper.keepSlopeFloatThroughCorner(cart, pos, state);
                MinecartFloatDebugHelper.deferSeat(cart, "keep slope over corner/flat", pos);
                paradiseLost$moveFloating(cart, false);
                ci.cancel();
                return;
            }
            if (MinecartRailConnectHelper.shouldWaitToEnterRail(cart, pos, state)) {
                // Just clipping the corner. Keep the heading we had.
                paradiseLost$moveFloating(cart, false);
                ci.cancel();
                return;
            }
            // Close enough: snap onto the rail and hand off to vanilla.
            paradiseLost$exitGrace = 0;
            MinecartRailConnectHelper.prepareReconnect(cart);
            if (MinecartFloatStateHelper.isOffRail(cart)) {
                // prepareReconnect decided this isn't a real landing yet.
                paradiseLost$wasOffRail = true;
                MinecartFloatDebugHelper.deferSeat(cart, "reconnect kept float", pos);
                paradiseLost$moveFloating(cart, false);
                ci.cancel();
                return;
            }
            paradiseLost$wasOffRail = false;
            paradiseLost$beginCornerNoclip(state);
            MinecartFloatDebugHelper.hardSeat(cart, pos);
            return;
        }
        if (MinecartRailConnectHelper.shouldCancelTrackWhileFloating(cart, pos, state, leftRails)) {
            // Too high to seat, keep floating. Also catches client desync where offRail is already false.
            if (MinecartRailConnectHelper.isFlatRailConnectTooEarly(cart, pos, state)) {
                paradiseLost$moveFloating(cart, false);
                ci.cancel();
                return;
            }
            // Too high to seat: adopting this slope's incline here is what pitched the cart up
            // and then cancelled the track move, so it never connected.
            boolean tooHighToAdopt = state.getBlock() instanceof BaseRailBlock slopeRail
                    && state.getValue(slopeRail.getShapeProperty()).isAscending()
                    && MinecartRailLocatorHelper.isAboveAscendingSeat(cart, pos);
            if (!level().isClientSide() && !tooHighToAdopt
                    && !MinecartRailLocatorHelper.isGhostSlopeBelow(cart, pos, state)) {
                MinecartRailConnectHelper.adaptFloatWhileGhosting(cart, state);
            }
            MinecartFloatDebugHelper.skipTrack(
                cart,
                pos,
                leftRails,
                MinecartRailLocatorHelper.isUnsettledAboveFlatRail(cart)
            );
            paradiseLost$moveFloating(cart, false);
            ci.cancel();
        } else if (MinecartRailConnectHelper.shouldWaitToEnterRail(cart, pos, state)) {
            paradiseLost$moveFloating(cart, false);
            ci.cancel();
        } else if (MinecartRailLocatorHelper.isGhostSlopeBelow(cart, pos, state)) {
            // Slope under the rail we're on. Ride that rail instead of dropping, or keep floating if there isn't one.
            BlockPos above = pos.above();
            BlockState aboveState = level().getBlockState(above);
            if (!paradiseLost$ghostRedirect
                    && aboveState.getBlock() instanceof BaseRailBlock
                    && !MinecartRailLocatorHelper.isGhostSlopeBelow(cart, above, aboveState)) {
                paradiseLost$ghostRedirect = true;
                // Same inject runs again for the rail above. Clear the flag if that throws,
                // or every later slope skips the redirect and the cart floats off.
                try {
                    moveAlongTrack(above, aboveState);
                } finally {
                    paradiseLost$ghostRedirect = false;
                }
            } else {
                paradiseLost$moveFloating(cart, false);
            }
            ci.cancel();
        } else if (MinecartRailLookaheadHelper.shouldRefuseTrackPhase(cart, pos, state)) {
            // Descent pointed at a block. Don't let the track move set us inside it.
            MinecartRailLookaheadHelper.pullBackFromFloor(cart);
            paradiseLost$moveFloating(cart, false);
            ci.cancel();
        } else {
            paradiseLost$vanillaTrack = true;
            paradiseLost$beginCornerNoclip(state);
            MinecartRailMotionHelper.resolveSidewaysSlopeEntry(cart, state);
        }
    }

    /**
     * Corner curve clips the inside fence post, and that collision kills the new heading.
     * Ignore blocks for this one move.
     * Skip it when noPhysics is already on, so the reset does not turn someone else noclip off
     */
    @Unique
    private void paradiseLost$beginCornerNoclip(BlockState state) {
        if (noPhysics || !MinecartFloatStateHelper.isFloating((AbstractMinecart) (Object) this) || !MinecartRailConnectHelper.isCornerShape(state)) {
            return;
        }
        noPhysics = true;
        paradiseLost$cornerNoclip = true;
    }

    @Inject(method = "moveAlongTrack", at = @At("RETURN"))
    private void paradiseLost$correctVanillaTrackSnap(BlockPos pos, BlockState state, CallbackInfo ci) {
        // Pitch was saved for this thread at the start of the move. The return below still has to clear it,
        // or the next cart on this thread keeps the old pose and the ghost check reads the wrong tilt.
        try {
            if (paradiseLost$cornerNoclip) {
                noPhysics = false;
                paradiseLost$cornerNoclip = false;
            }
            // Normal carts never get a float incline, so the descent stop has to run after vanilla places them.
            if (!level().isClientSide()) {
                AbstractMinecart cart = (AbstractMinecart) (Object) this;
                if (MinecartRailLookaheadHelper.stopDeadEndDescent(cart)
                        && MinecartFloatStateHelper.isFloating(cart)) {
                    MinecartFlightHelper.levelOpenAirFlight(cart);
                }
            }
            if (!paradiseLost$vanillaTrack) {
                return;
            }
            paradiseLost$vanillaTrack = false;
            MinecartRailConnectHelper.correctVanillaTrackSnap(
                (AbstractMinecart) (Object) this,
                paradiseLost$enterX,
                paradiseLost$enterY,
                paradiseLost$enterZ,
                paradiseLost$enterMotion
            );
        } finally {
            MinecartRailLocatorHelper.clearApproachPitch();
        }
    }

    @Inject(method = "comeOffTrack", at = @At("HEAD"), cancellable = true)
    protected void moveOffRail(CallbackInfo ci) {
        AbstractMinecart cart = (AbstractMinecart) (Object) this;
        if (!MinecartFloatStateHelper.isFloating(cart) || MinecartFloatStateHelper.getFloatTime(cart) <= 0) {
            return;
        }
        if (!level().isClientSide()) {
            boolean alreadyOff = paradiseLost$wasOffRail;
            paradiseLost$beginFloatTakeoff(cart, "comeOff");
            paradiseLost$moveFloating(cart, true);
            if (!alreadyOff && !paradiseLost$wasOffRail) {
                // Takeoff was held; don't leave a stale offRail flag.
                MinecartFloatStateHelper.setOffRail(cart, false);
            }
            ci.cancel();
        } else if (MinecartFloatStateHelper.isOffRail(cart) || MinecartFloatStateHelper.isFloating(cart)) {
            // Client: kill vanilla come-off even if offRail hasn't synced yet.
            paradiseLost$moveFloating(cart, false);
            ci.cancel();
        }
    }

    /**
     * Start a float gap: freeze pose, set grace, mark off-rail. Called from comeOffTrack and the air tick branch
     * (leaving during moveAlongTrack can skip comeOff for a tick).
     */
    @Unique
    private void paradiseLost$beginFloatTakeoff(AbstractMinecart cart, String reason) {
        if (paradiseLost$wasOffRail) {
            return;
        }
        // A cart that has basically stopped isn't taking off, so don't lock in a flat takeoff.
        Vec3 exitMotion = getDeltaMovement();
        if (exitMotion.horizontalDistanceSqr() <= 0.0025D) {
            MinecartFloatDebugHelper.holdTakeoff(cart, reason);
            return;
        }
        // Capture incline before prepareTakeoff; flat takeoff clears it.
        int inclineAtExit = MinecartFloatStateHelper.getIncline(cart);
        MinecartFlightHelper.prepareTakeoff(cart);
        // Slightly longer grace when leaving a descent lip.
        int grace = inclineAtExit < 0
                ? MinecartRailConnectHelper.slopeDescentExitGraceTicks()
                : EXIT_GRACE_TICKS;
        paradiseLost$exitGrace = grace;
        paradiseLost$wasOffRail = true;
        MinecartFloatStateHelper.setOffRail(cart, true);
        MinecartFloatDebugHelper.airTakeoff(cart, reason, grace, inclineAtExit);
    }

    @Unique
    private void paradiseLost$moveFloating(AbstractMinecart cart, boolean tickFloatTime) {
        if (paradiseLost$openAirClimbGrace > 0) {
            paradiseLost$openAirClimbGrace--;
        }
        // Stair collision can zero xz; nudge enough to keep the diagonal.
        MinecartFlightHelper.assistOpenAirSlopeTravel(cart);
        MinecartFlightHelper.maintainClimbTowardFlatLanding(cart);
        double d = getMaxSpeed();
        Vec3 vec3d = getDeltaMovement();
        double x = Mth.clamp(vec3d.x, -d, d);
        double z = Mth.clamp(vec3d.z, -d, d);
        double y = 0.0D;
        int incline = MinecartFloatStateHelper.getIncline(cart);
        if (incline != 0) {
            boolean openAir = MinecartRailLocatorHelper.findRailPos(cart) == null;
            // Descending into empty air, hold height a bit, then level if nothing shows up.
            if (incline < 0 && openAir && !MinecartRailLookaheadHelper.shouldKeepOpenAirDescent(cart)) {
                y = 0.0D;
                if (++paradiseLost$noDescentPathTicks >= 4) {
                    MinecartFlightHelper.levelOpenAirFlight(cart);
                    incline = 0;
                    paradiseLost$noDescentPathTicks = 0;
                }
            } else if (incline > 0 && openAir && !MinecartRailLookaheadHelper.shouldKeepOpenAirClimb(cart)) {
                // Past the last slope/solid stair: the climb is over, so let the cart drop
                // instead of coasting level for the rest of the float.
                y = 0.0D;
                if (++paradiseLost$noDescentPathTicks >= 2) {
                    MinecartFlightHelper.levelOpenAirFlight(cart);
                    MinecartFloatStateHelper.stopFloating(cart);
                    incline = 0;
                    paradiseLost$noDescentPathTicks = 0;
                }
            } else {
                paradiseLost$noDescentPathTicks = 0;
                y = incline * Math.sqrt(x * x + z * z);
                y = MinecartRailConnectHelper.softenSlopeDescentOntoFlat(cart, y);
                y = MinecartRailConnectHelper.softenSlopeAscentOntoFlat(cart, y);
            }
        } else {
            paradiseLost$noDescentPathTicks = 0;
            BlockPos railPos = MinecartRailLocatorHelper.findRailPos(cart);
            if (railPos != null) {
                y = MinecartRailConnectHelper.descentSpeedOntoFlatRail(cart, railPos);
            }
        }
        setDeltaMovement(x, y, z);
        if (MinecartFloatStateHelper.getIncline(cart) < 0) {
            // Stopped against a dead-end block. Don't lift onto its top, that bounce carries the cart over it.
            if (MinecartRailLookaheadHelper.stopDeadEndDescent(cart)) {
                MinecartFlightHelper.levelOpenAirFlight(cart);
                paradiseLost$exitGrace = 0;
                setDeltaMovement(0.0D, 0.0D, 0.0D);
            } else if (MinecartRailLookaheadHelper.liftOutOfSolid(cart)) {
                MinecartFlightHelper.levelOpenAirFlight(cart);
                // The lift put us on the block. Grace noclip would then slide us into the next one.
                paradiseLost$exitGrace = 0;
                Vec3 lifted = getDeltaMovement();
                setDeltaMovement(lifted.x, 0.0D, lifted.z);
            }
        }

        Vec3 intended = getDeltaMovement();
        boolean noclip = MinecartRailConnectHelper.shouldUseSlopeNoclip(cart)
                || (paradiseLost$exitGrace > 0 && MinecartRailConnectHelper.shouldUseExitGraceNoclip(cart));
        if (paradiseLost$exitGrace > 0) {
            paradiseLost$exitGrace--;
        }
        if (noclip) {
            boolean previousNoPhysics = noPhysics;
            noPhysics = true;
            // One move with collision off. Put noPhysics back if move throws, or the cart keeps phasing.
            try {
                move(MoverType.SELF, getDeltaMovement());
            } finally {
                noPhysics = previousNoPhysics;
            }
        } else {
            move(MoverType.SELF, getDeltaMovement());
        }

        // Hit a floor, ceiling or wall with nothing to land on, level out and coast.
        if (!level().isClientSide()
                && MinecartFlightHelper.shouldLevelAgainstSolidBarrier(
                    cart,
                    onGround(),
                    verticalCollision,
                    horizontalCollision,
                    intended
                )) {
            MinecartFlightHelper.levelOpenAirFlight(cart);
            paradiseLost$exitGrace = 0;
            MinecartFloatDebugHelper.solidBarrier(cart, onGround(), verticalCollision, horizontalCollision);
        }

        if (tickFloatTime) {
            MinecartFloatStateHelper.tick(cart);
        }
    }

    @Inject(method = "tick", at = @At("RETURN"))
    public void tick(CallbackInfo ci) {
        AbstractMinecart cart = (AbstractMinecart) (Object) this;
        if (!MinecartFloatStateHelper.isFloating(cart)) {
            paradiseLost$exitGrace = 0;
            paradiseLost$noDescentPathTicks = 0;
            paradiseLost$wasOffRail = false;
            MinecartFloatStateHelper.setOffRail(cart, false);
            paradiseLost$clearRailRenderPose();
            return;
        }

        // comeOffTrack owns takeoff, don't flip offRail from a one-tick !onRail blip.

        boolean offRailNow = MinecartFloatStateHelper.isOffRail(cart);

        if (MinecartRailLocatorHelper.isCartOnRail(cart)) {
            boolean leftRails = level().isClientSide()
                    ? offRailNow
                    : (paradiseLost$wasOffRail || offRailNow);
            BlockPos railPos = MinecartRailLocatorHelper.findRailPos(cart);
            if (!level().isClientSide() && railPos != null) {
                MinecartRailMotionHelper.assistFloatingSlopeTravel(cart, level().getBlockState(railPos));
            }
            boolean midair = railPos != null && MinecartRailLocatorHelper.isMidairAboveRail(cart, railPos, leftRails);
            // Client can clear offRail while still a block or two above the pier.
            boolean unsettledFlat = MinecartRailLocatorHelper.isUnsettledAboveFlatRail(cart);
            boolean keepFloat = midair || unsettledFlat;

            if (offRailNow) {
                boolean settled = railPos != null && MinecartRailLocatorHelper.isSettledOnRail(cart, railPos);
                if (settled && !level().isClientSide()) {
                    BlockState seatState = level().getBlockState(railPos);
                    boolean deferToCorner = MinecartFloatRotationHelper.shouldDeferSlopeToCornerHardSeat(cart, railPos, seatState);
                    if (deferToCorner || MinecartRailConnectHelper.shouldWaitToEnterRail(cart, railPos, seatState)) {
                        if (deferToCorner) {
                            MinecartFloatRotationHelper.keepSlopeFloatThroughCorner(cart, railPos, seatState);
                        }
                        MinecartFloatRotationHelper.applyFloatingRotation(cart);
                        MinecartFloatDebugHelper.debugTick(cart, leftRails, midair, "deferSeatTick");
                    } else {
                        paradiseLost$exitGrace = 0;
                        MinecartRailConnectHelper.prepareReconnect(cart);
                        if (MinecartFloatStateHelper.isOffRail(cart)) {
                            paradiseLost$wasOffRail = true;
                            MinecartFloatRotationHelper.applyFloatingRotation(cart);
                            MinecartFloatDebugHelper.debugTick(cart, leftRails, midair, "deferSeatTick");
                        } else {
                            paradiseLost$wasOffRail = false;
                            MinecartFloatDebugHelper.debugTick(cart, false, false, "reconnect");
                        }
                    }
                } else {
                    if (!level().isClientSide()) {
                        if (railPos != null) {
                            MinecartRailConnectHelper.adaptFloatToFlatRailBelow(cart, level().getBlockState(railPos));
                        }
                        MinecartFloatRotationHelper.applyFloatingRotation(cart);
                    } else {
                        paradiseLost$applyClientFloatPose(cart);
                    }
                    MinecartFloatDebugHelper.debugTick(
                        cart,
                        leftRails,
                        midair,
                        midair && !settled ? "ghostRail" : "ghostRailLerp"
                    );
                }
            } else if (keepFloat) {
                // Still high even though offRail is already false, keep the float pose.
                if (!level().isClientSide()) {
                    if (railPos != null) {
                        MinecartRailConnectHelper.adaptFloatToFlatRailBelow(cart, level().getBlockState(railPos));
                    }
                    MinecartFloatRotationHelper.applyFloatingRotation(cart);
                } else {
                    paradiseLost$applyClientFloatPose(cart);
                }
                MinecartFloatDebugHelper.debugTick(
                    cart,
                    leftRails,
                    true,
                    unsettledFlat ? "ghostRailDesync" : "ghostRailPending"
                );
            } else {
                paradiseLost$exitGrace = 0;
                paradiseLost$wasOffRail = false;
                if (!level().isClientSide()) {
                    MinecartFloatPoseHelper.captureRailState(cart);
                    if (MinecartFloatStateHelper.getIncline(cart) != 0) {
                        MinecartFloatPoseHelper.captureRailRenderPose(cart);
                        // Offs can spit out garbage near mixed geometry, clamp back to 45 degrees.
                        MinecartFloatPoseHelper.maintainSlopeFloatPose(cart);
                        if (MinecartFloatRenderHelper.shouldSkipRailRenderSnap(cart)) {
                            MinecartFloatRotationHelper.maintainSlopeEntityPitch(cart);
                        } else {
                            MinecartFloatRotationHelper.publishSlopePoseToSync(cart);
                        }
                    } else {
                        MinecartFloatPoseHelper.syncFlatFloatYawFromMotion(cart);
                    }
                } else {
                    paradiseLost$applyClientFloatPose(cart);
                }
                MinecartFloatDebugHelper.debugTick(cart, false, false, "onRail");
            }
            if (!level().isClientSide()) {
                MinecartFloatStateHelper.tick(cart);
            }
            return;
        }

        // Open air. Client still applies float pose when offRail sync is late.
        if (!level().isClientSide()) {
            boolean firstExit = !paradiseLost$wasOffRail;
            paradiseLost$beginFloatTakeoff(cart, "airTakeoff");
            if (firstExit && paradiseLost$wasOffRail) {
                Vec3 motion = getDeltaMovement();
                int incline = MinecartFloatStateHelper.getIncline(cart);
                if (incline > 0
                        || (incline < 0 && (MinecartRailLocatorHelper.findRailPos(cart) != null
                                || MinecartRailLookaheadHelper.shouldKeepOpenAirDescent(cart)))) {
                    setDeltaMovement(motion.x, incline * motion.horizontalDistance(), motion.z);
                } else if (incline < 0) {
                    // No landing in sight, hold height, keep incline for the next look-ahead tick.
                    setDeltaMovement(motion.x, 0.0D, motion.z);
                }
            }
            if (paradiseLost$wasOffRail) {
                MinecartFloatRotationHelper.applyFloatingRotation(cart);
                if (firstExit) {
                    // comeOffTrack was skipped this tick (left during moveAlongTrack).
                    // Move now with slope noclip so we don't stick on the next stair pier.
                    paradiseLost$moveFloating(cart, true);
                }
            }
        } else if (MinecartFloatStateHelper.isOffRail(cart) || MinecartFloatStateHelper.isFloating(cart)) {
            paradiseLost$applyClientFloatPose(cart);
        }
        MinecartFloatDebugHelper.debugTick(cart, paradiseLost$wasOffRail, false, "air");
        if (level().isClientSide()) {
            Vec3 motion = getDeltaMovement();
            if (motion.lengthSqr() > 1.0E-4) {
                var pos = position();
                var rightParticlePos = pos.add(motion.normalize().scale(0.35F).yRot(1.57F));
                var leftParticlePos = pos.add(motion.normalize().scale(0.35F).yRot(-1.57F));
                level().addParticle(ParadiseLostParticleTypes.LEVITA_BLOOP, rightParticlePos.x(), getY(), rightParticlePos.z(), 0, 0, 0);
                level().addParticle(ParadiseLostParticleTypes.LEVITA_BLOOP, leftParticlePos.x(), getY(), leftParticlePos.z(), 0, 0, 0);
            }
        }
    }

    /**
     * 45 degrees only if the rail under this client cart really is a slope, since the incline sync runs ahead.
     */
    @Unique
    private void paradiseLost$applyClientFloatPose(AbstractMinecart cart) {
        if (MinecartFloatRenderHelper.clientShouldHoldSlopePose(cart)) {
            MinecartFloatPoseHelper.maintainSlopeFloatPose(cart);
        } else {
            MinecartFloatRotationHelper.applySyncedFloatingRotation(cart);
        }
    }
}
