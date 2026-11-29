package com.ejafi.egmd.dimension;

import com.ejafi.egmd.Egmd;
import com.ejafi.egmd.GameTestFakers;
import com.ejafi.egmd.GameTestTemplates;
import net.datafaker.Faker;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Egmd.MOD_ID)
@PrefixGameTestTemplate(false)
public final class BedGuardGameTests {
    private BedGuardGameTests() {}

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void on_player_right_click_block_leaves_click_alone_when_dimension_is_overworld(
            GameTestHelper helper) {
        Faker faker = GameTestFakers.create(helper);
        helper.setBlock(GameTestTemplates.EMPTY_7X7X7_CENTER, BedClickFaker.generateBedState(faker));
        BlockPos bed = helper.absolutePos(GameTestTemplates.EMPTY_7X7X7_CENTER);

        PlayerInteractEvent.RightClickBlock event = NeoForge.EVENT_BUS.post(new PlayerInteractEvent.RightClickBlock(
                helper.makeMockPlayer(GameType.SURVIVAL),
                InteractionHand.MAIN_HAND,
                bed,
                new BlockHitResult(Vec3.atCenterOf(bed), Direction.UP, bed, false)));

        helper.assertValueEqual(event.isCanceled(), false, "click canceled");
        helper.succeed();
    }
}
