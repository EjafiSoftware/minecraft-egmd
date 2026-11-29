package com.ejafi.egmd.dimension;

import com.ejafi.egmd.Egmd;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = Egmd.MOD_ID)
public final class BedGuard {
    private BedGuard() {}

    @SubscribeEvent
    public static void onPlayerRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Level level = event.getLevel();
        Player player = event.getEntity();
        BlockPos pos = event.getPos();
        var click = new BedClick(
                event.getHand(),
                level.getBlockState(pos),
                EgmdDimensions.getRestrictions(level.dimension()),
                new Hands(
                        player.isSecondaryUseActive(),
                        readHeldItem(player, InteractionHand.MAIN_HAND, pos),
                        readHeldItem(player, InteractionHand.OFF_HAND, pos)));
        if (!isRefused(click)) {
            return;
        }

        event.setCancellationResult(InteractionResult.SUCCESS);
        event.setCanceled(true);
        if (!level.isClientSide()) {
            player.displayClientMessage(Component.translatable(DimensionMessages.BED_REFUSED), true);
        }
    }

    private static HeldItem readHeldItem(Player player, InteractionHand hand, BlockPos pos) {
        ItemStack stack = player.getItemInHand(hand);
        return new HeldItem(stack.isEmpty(), stack.doesSneakBypassUse(player.level(), pos, player));
    }

    static boolean isRefused(BedClick click) {
        return click.hand() == InteractionHand.MAIN_HAND
                && !canUse(click.state(), click.restrictions())
                && !isBypassingBlockUse(click.hands());
    }

    static boolean canUse(BlockState state, Set<Restriction> restrictions) {
        return !(state.getBlock() instanceof BedBlock) || !restrictions.contains(Restriction.NO_BEDS);
    }

    static boolean isBypassingBlockUse(Hands hands) {
        HeldItem mainHand = hands.mainHand();
        HeldItem offHand = hands.offHand();
        return hands.sneaking()
                && !(mainHand.empty() && offHand.empty())
                && !(mainHand.sneakBypassingUse() && offHand.sneakBypassingUse());
    }

    record HeldItem(boolean empty, boolean sneakBypassingUse) {}

    record Hands(boolean sneaking, HeldItem mainHand, HeldItem offHand) {}

    record BedClick(InteractionHand hand, BlockState state, Set<Restriction> restrictions, Hands hands) {
        BedClick {
            restrictions = Set.copyOf(restrictions);
        }
    }
}
