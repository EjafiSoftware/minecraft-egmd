package com.ejafi.egmd.portal;

import com.ejafi.egmd.Egmd;
import com.ejafi.egmd.GameTestTemplates;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(Egmd.MOD_ID)
@PrefixGameTestTemplate(false)
public final class PortalCornerMaterialsGameTests {
    private PortalCornerMaterialsGameTests() {}

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_accept_all_rejects_frame_block_corners_when_variant_is_overworld_mining(
            GameTestHelper helper) {
        boolean accepted = canAcceptFrameBlockCorners(PortalVariants.OVERWORLD_MINING);

        helper.assertValueEqual(accepted, false, "frame block corners accepted");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_accept_all_rejects_frame_block_corners_when_variant_is_nether_mining(GameTestHelper helper) {
        boolean accepted = canAcceptFrameBlockCorners(PortalVariants.NETHER_MINING);

        helper.assertValueEqual(accepted, false, "frame block corners accepted");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_accept_all_rejects_frame_block_corners_when_variant_is_end_mining(GameTestHelper helper) {
        boolean accepted = canAcceptFrameBlockCorners(PortalVariants.END_MINING);

        helper.assertValueEqual(accepted, false, "frame block corners accepted");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_accept_all_rejects_frame_block_corners_when_variant_is_haunted(GameTestHelper helper) {
        boolean accepted = canAcceptFrameBlockCorners(PortalVariants.HAUNTED);

        helper.assertValueEqual(accepted, false, "frame block corners accepted");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_accept_all_accepts_default_corner_blocks_when_variant_is_overworld_mining(
            GameTestHelper helper) {
        boolean accepted = canAcceptDefaultCorners(PortalVariants.OVERWORLD_MINING);

        helper.assertValueEqual(accepted, true, "default corners accepted");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_accept_all_accepts_default_corner_blocks_when_variant_is_nether_mining(
            GameTestHelper helper) {
        boolean accepted = canAcceptDefaultCorners(PortalVariants.NETHER_MINING);

        helper.assertValueEqual(accepted, true, "default corners accepted");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_accept_all_accepts_default_corner_blocks_when_variant_is_end_mining(GameTestHelper helper) {
        boolean accepted = canAcceptDefaultCorners(PortalVariants.END_MINING);

        helper.assertValueEqual(accepted, true, "default corners accepted");
        helper.succeed();
    }

    @GameTest(template = GameTestTemplates.EMPTY_7X7X7)
    public static void can_accept_all_accepts_default_corner_blocks_when_variant_is_haunted(GameTestHelper helper) {
        boolean accepted = canAcceptDefaultCorners(PortalVariants.HAUNTED);

        helper.assertValueEqual(accepted, true, "default corners accepted");
        helper.succeed();
    }

    private static boolean canAcceptFrameBlockCorners(PortalVariant variant) {
        return PortalCornerMaterials.create(variant)
                .canAcceptAll(
                        PortalCornersFaker.fillCorners(variant.frameBlock().defaultBlockState()));
    }

    private static boolean canAcceptDefaultCorners(PortalVariant variant) {
        return PortalCornerMaterials.create(variant)
                .canAcceptAll(PortalCornersFaker.fillCorners(
                        variant.defaultCornerBlock().defaultBlockState()));
    }
}
