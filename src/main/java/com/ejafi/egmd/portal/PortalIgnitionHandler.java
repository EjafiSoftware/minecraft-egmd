package com.ejafi.egmd.portal;

import com.ejafi.egmd.Egmd;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.function.Predicate;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FireChargeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseFireBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = Egmd.MOD_ID)
public final class PortalIgnitionHandler {
    public static final TagKey<Item> PORTAL_IGNITERS =
            TagKey.create(Registries.ITEM, Egmd.createLocation("portal_igniters"));
    private static final List<Axis> PORTAL_AXES = List.of(Axis.X, Axis.Z);
    private static final Map<Block, PortalVariant> VARIANTS_BY_FRAME = PortalVariants.ALL.stream()
            .collect(Collectors.toUnmodifiableMap(PortalVariant::frameBlock, Function.identity()));
    private static final float IGNITION_SOUND_VOLUME = 1.0F;
    private static final float IGNITION_PITCH_SPREAD = 0.4F;
    private static final float IGNITION_PITCH_BASE = 0.8F;

    private PortalIgnitionHandler() {}

    @SubscribeEvent
    public static void onPlayerRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        switch (chooseIgnition(event.getLevel(), createAttempt(event))) {
            case Ignition.Ignored ignored -> {}
            case Ignition.MissingCorners missingCorners -> showCornerHint(event, missingCorners.variant());
            case Ignition.Lights lights -> light(event, lights);
        }
    }

    static Ignition chooseIgnition(BlockGetter level, IgnitionAttempt attempt) {
        if (!isIgniter(attempt.igniter())) {
            return new Ignition.Ignored();
        }

        Optional<IgnitionTarget> found = findTarget(level, attempt.hit()).filter(target -> canIgnite(attempt, target));
        if (found.isEmpty()) {
            return new Ignition.Ignored();
        }

        IgnitionTarget target = found.orElseThrow();
        DimensionPortalBlock portalBlock =
                PortalRegisters.getPortalBlock(target.variant()).get();
        var frames = new PortalFrameReader(level, portalBlock);
        List<PortalFrame> emptyFrames = PORTAL_AXES.stream()
                .flatMap(axis -> frames.find(target.portalPos(), axis).stream())
                .filter(frames::isEmpty)
                .toList();
        if (emptyFrames.isEmpty()) {
            return new Ignition.Ignored();
        }

        PortalCornerMaterials materials = PortalCornerMaterials.create(target.variant());
        return emptyFrames.stream()
                .filter(frame -> materials.canAcceptAll(frames.readCorners(frame)))
                .findFirst()
                .<Ignition>map(frame -> new Ignition.Lights(target.portalPos(), frame, portalBlock))
                .orElseGet(() -> chooseCornerHint(attempt.dimension(), target.variant()));
    }

    private static Ignition chooseCornerHint(ResourceKey<Level> dimension, PortalVariant variant) {
        return dimension.equals(Level.OVERWORLD) ? new Ignition.MissingCorners(variant) : new Ignition.Ignored();
    }

    static boolean isIgniter(ItemStack stack) {
        return stack.is(PORTAL_IGNITERS) || stack.canPerformAction(ItemAbilities.FIRESTARTER_LIGHT);
    }

    private static IgnitionAttempt createAttempt(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();
        ItemStack igniter = event.getItemStack();
        return new IgnitionAttempt(
                igniter,
                event.getHitVec(),
                event.getLevel().dimension(),
                player.isSpectator(),
                event.getUseItem(),
                target -> player.mayUseItemAt(target.portalPos(), target.face(), igniter));
    }

    private static boolean canIgnite(IgnitionAttempt attempt, IgnitionTarget target) {
        return !attempt.spectator()
                && attempt.itemUse() != TriState.FALSE
                && attempt.buildPermission().test(target)
                && PortalTravel.resolveDestination(
                                attempt.dimension(),
                                target.variant().dimension().levelKey())
                        .isPresent();
    }

    private static Optional<IgnitionTarget> findTarget(BlockGetter level, BlockHitResult hit) {
        BlockPos clickedPos = hit.getBlockPos();
        BlockState clicked = level.getBlockState(clickedPos);
        if (clicked.getBlock() instanceof BaseFireBlock) {
            return findVariantForFrame(level.getBlockState(clickedPos.below()))
                    .map(variant -> new IgnitionTarget(clickedPos, Direction.UP, variant));
        }

        Direction face = hit.getDirection();
        BlockPos portalPos = clickedPos.relative(face);
        return findVariantForFrame(clicked)
                .filter(variant -> PortalFrameReader.isOpenCell(level.getBlockState(portalPos)))
                .map(variant -> new IgnitionTarget(portalPos, face, variant));
    }

    private static void light(PlayerInteractEvent.RightClickBlock event, Ignition.Lights lights) {
        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        Level level = event.getLevel();
        if (level.isClientSide()) {
            return;
        }

        lights.portalBlock().fill(level, lights.frame());
        IgniterKind kind = IgniterKind.of(event.getItemStack());
        spendIgniter(event, kind);
        level.playSound(
                null,
                lights.portalPos(),
                kind.getSound(),
                SoundSource.BLOCKS,
                IGNITION_SOUND_VOLUME,
                level.getRandom().nextFloat() * IGNITION_PITCH_SPREAD + IGNITION_PITCH_BASE);
        level.gameEvent(event.getEntity(), GameEvent.BLOCK_PLACE, lights.portalPos());
    }

    private static Optional<PortalVariant> findVariantForFrame(BlockState frame) {
        return Optional.ofNullable(VARIANTS_BY_FRAME.get(PortalFrameReader.resolveInfestedHost(frame)));
    }

    private static void showCornerHint(PlayerInteractEvent.RightClickBlock event, PortalVariant variant) {
        if (!event.getLevel().isClientSide()) {
            event.getEntity().displayClientMessage(Component.translatable(variant.getCornerHintKey()), true);
        }
    }

    private static void spendIgniter(PlayerInteractEvent.RightClickBlock event, IgniterKind kind) {
        ItemStack stack = event.getItemStack();
        Player player = event.getEntity();
        switch (kind) {
            case CONSUMED -> stack.consume(1, player);
            case DAMAGED -> stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(event.getHand()));
        }
    }

    private enum IgniterKind {
        CONSUMED,
        DAMAGED;

        static IgniterKind of(ItemStack stack) {
            return stack.getItem() instanceof FireChargeItem ? CONSUMED : DAMAGED;
        }

        SoundEvent getSound() {
            return switch (this) {
                case CONSUMED -> SoundEvents.FIRECHARGE_USE;
                case DAMAGED -> SoundEvents.FLINTANDSTEEL_USE;
            };
        }
    }

    record IgnitionTarget(BlockPos portalPos, Direction face, PortalVariant variant) {}

    record IgnitionAttempt(
            ItemStack igniter,
            BlockHitResult hit,
            ResourceKey<Level> dimension,
            boolean spectator,
            TriState itemUse,
            Predicate<IgnitionTarget> buildPermission) {}

    sealed interface Ignition {
        record Ignored() implements Ignition {}

        record MissingCorners(PortalVariant variant) implements Ignition {}

        record Lights(BlockPos portalPos, PortalFrame frame, DimensionPortalBlock portalBlock) implements Ignition {}
    }
}
