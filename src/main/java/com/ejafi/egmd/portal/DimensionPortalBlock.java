package com.ejafi.egmd.portal;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelWriter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.Portal;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jspecify.annotations.Nullable;

public final class DimensionPortalBlock extends Block implements Portal, LiquidBlockContainer {
    public static final EnumProperty<Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS;
    private static final VoxelShape X_AXIS_PANE = Block.box(0.0D, 0.0D, 6.0D, 16.0D, 16.0D, 10.0D);
    private static final VoxelShape Z_AXIS_PANE = Block.box(6.0D, 0.0D, 0.0D, 10.0D, 16.0D, 16.0D);
    private static final int PARTICLE_ALPHA = 0xC8;
    private static final int ALPHA_SHIFT = 24;
    private static final int RGB_MASK = 0xFFFFFF;
    private static final int PLACEMENT_FLAGS = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final double BLOCK_CENTER = 0.5D;
    private static final int AMBIENT_SOUND_ODDS = 100;
    private static final float AMBIENT_SOUND_VOLUME = 0.5F;
    private static final float AMBIENT_PITCH_SPREAD = 0.4F;
    private static final float AMBIENT_PITCH_BASE = 0.8F;
    private static final int SPARKS_PER_TICK = 4;
    private static final double RANDOM_MIDPOINT = 0.5D;
    private static final double SPARK_DRIFT_RANGE = 0.5D;
    private static final double SPARK_SIDE_OFFSET = 0.25D;
    private static final float SPARK_OUTWARD_SPEED = 2.0F;
    private static final int NON_PLAYER_TRANSITION_TICKS = 0;
    private static final int SHORTEST_PLAYER_TRANSITION_TICKS = 1;
    private static final float ARRIVAL_PITCH = 0.0F;

    private final PortalVariant variant;
    private final int particleColor;

    DimensionPortalBlock(BlockBehaviour.Properties properties, PortalVariant variant) {
        super(properties);
        this.variant = variant;
        this.particleColor = PARTICLE_ALPHA << ALPHA_SHIFT | (variant.tintColor() & RGB_MASK);
        this.registerDefaultState(this.stateDefinition.any().setValue(AXIS, Axis.X));
    }

    public static VoxelShape getPaneShape(Axis axis) {
        return axis == Axis.Z ? Z_AXIS_PANE : X_AXIS_PANE;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getPaneShape(state.getValue(AXIS));
    }

    Block getFrameBlock() {
        return variant.frameBlock();
    }

    @Override
    protected void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
        if (entity.canUsePortal(false)) {
            entity.setAsInsidePortal(this, pos);
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextInt(AMBIENT_SOUND_ODDS) == 0) {
            level.playLocalSound(
                    pos.getX() + BLOCK_CENTER,
                    pos.getY() + BLOCK_CENTER,
                    pos.getZ() + BLOCK_CENTER,
                    SoundEvents.PORTAL_AMBIENT,
                    SoundSource.BLOCKS,
                    AMBIENT_SOUND_VOLUME,
                    random.nextFloat() * AMBIENT_PITCH_SPREAD + AMBIENT_PITCH_BASE,
                    false);
        }

        ColorParticleOption particle =
                ColorParticleOption.create(PortalRegisters.PORTAL_SPARK.get(), this.particleColor);
        boolean emitsAlongX = state.getValue(AXIS) == Axis.Z;
        for (int i = 0; i < SPARKS_PER_TICK; ++i) {
            double x = pos.getX() + random.nextDouble();
            double y = pos.getY() + random.nextDouble();
            double z = pos.getZ() + random.nextDouble();
            double xSpeed = rollDrift(random);
            double ySpeed = rollDrift(random);
            double zSpeed = rollDrift(random);
            int side = random.nextBoolean() ? 1 : -1;
            if (emitsAlongX) {
                x = pos.getX() + BLOCK_CENTER + SPARK_SIDE_OFFSET * side;
                xSpeed = random.nextFloat() * SPARK_OUTWARD_SPEED * side;
            } else {
                z = pos.getZ() + BLOCK_CENTER + SPARK_SIDE_OFFSET * side;
                zSpeed = random.nextFloat() * SPARK_OUTWARD_SPEED * side;
            }

            level.addParticle(particle, x, y, z, xSpeed, ySpeed, zSpeed);
        }
    }

    private static double rollDrift(RandomSource random) {
        return (random.nextFloat() - RANDOM_MIDPOINT) * SPARK_DRIFT_RANGE;
    }

    @Override
    public Transition getLocalTransition() {
        return Portal.Transition.CONFUSION;
    }

    @Override
    public int getPortalTransitionTime(ServerLevel serverLevel, Entity entity) {
        if (!(entity instanceof Player player)) {
            return NON_PLAYER_TRANSITION_TICKS;
        }

        return Math.max(
                SHORTEST_PLAYER_TRANSITION_TICKS,
                serverLevel.getGameRules().getInt(chooseDelayRule(player.getAbilities().invulnerable)));
    }

    @Override
    public @Nullable DimensionTransition getPortalDestination(ServerLevel serverLevel, Entity entity, BlockPos pos) {
        return switch (new PortalTravel(variant).findPassage(serverLevel, entity, pos)) {
            case PortalTravel.Passage.Open(ServerLevel destination, PortalExit exit) ->
                createTransition(destination, exit);
            case PortalTravel.Passage.Closed closed -> null;
            case PortalTravel.Passage.NoSafeSite noSafeSite -> {
                notifyNoSafeSite(entity);
                yield null;
            }
        };
    }

    private static DimensionTransition createTransition(ServerLevel destination, PortalExit exit) {
        return new DimensionTransition(
                destination,
                exit.position(),
                Vec3.ZERO,
                exit.yRot(),
                ARRIVAL_PITCH,
                DimensionTransition.PLAY_PORTAL_SOUND.then(DimensionTransition.PLACE_PORTAL_TICKET));
    }

    private static void notifyNoSafeSite(Entity entity) {
        if (entity instanceof ServerPlayer player) {
            player.displayClientMessage(Component.translatable(PortalMessages.NO_SAFE_LOCATION), true);
        }
    }

    static GameRules.Key<GameRules.IntegerValue> chooseDelayRule(boolean invulnerable) {
        return invulnerable
                ? GameRules.RULE_PLAYERS_NETHER_PORTAL_CREATIVE_DELAY
                : GameRules.RULE_PLAYERS_NETHER_PORTAL_DEFAULT_DELAY;
    }

    @Override
    public boolean canPlaceLiquid(
            @Nullable Player player, BlockGetter level, BlockPos pos, BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    public boolean placeLiquid(LevelAccessor level, BlockPos pos, BlockState state, FluidState fluidState) {
        return false;
    }

    @Override
    protected boolean canBeReplaced(BlockState state, Fluid fluid) {
        return false;
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        Axis axis = state.getValue(AXIS);
        boolean frameChanged = !isAcrossPlane(axis, direction) && !neighborState.is(this);
        if (frameChanged && !hasCompleteFrame(level, pos, axis)) {
            return Blocks.AIR.defaultBlockState();
        }

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    private boolean hasCompleteFrame(BlockGetter level, BlockPos pos, Axis axis) {
        var frames = new PortalFrameReader(level, this);
        return frames.find(pos, axis).filter(frames::isComplete).isPresent();
    }

    void fill(LevelWriter writer, PortalFrame frame) {
        BlockState state = defaultBlockState().setValue(AXIS, frame.axis());
        frame.streamInterior().forEach(pos -> writer.setBlock(pos, state, PLACEMENT_FLAGS));
    }

    static boolean isAcrossPlane(Axis portalAxis, Direction direction) {
        Axis neighborAxis = direction.getAxis();
        return neighborAxis.isHorizontal() && neighborAxis != portalAxis;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AXIS);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) {
            return state.setValue(AXIS, state.getValue(AXIS) == Axis.X ? Axis.Z : Axis.X);
        }
        return state;
    }
}
