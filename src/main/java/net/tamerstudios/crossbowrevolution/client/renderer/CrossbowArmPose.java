package net.tamerstudios.crossbowrevolution.client.renderer;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import net.tamerstudios.crossbowrevolution.item.crossbows.NormalCrossbow;
import net.tamerstudios.crossbowrevolution.item.crossbows.CranequinCrossbow;

public final class CrossbowArmPose {

    private CrossbowArmPose() {}

    public static HumanoidModel.ArmPose getPose(
            LivingEntity entity,
            InteractionHand hand,
            ItemStack stack
    ) {
        boolean isOurCrossbow =
                stack.getItem() instanceof NormalCrossbow
                || stack.getItem() instanceof CranequinCrossbow;

        if (!isOurCrossbow) {
            return null;
        }

        boolean charged = isCharged(stack);

        if (charged) {
            return HumanoidModel.ArmPose.CROSSBOW_HOLD;
        }

        if (entity.isUsingItem()
                && entity.getUsedItemHand() == hand
                && entity.getUseItem().getItem() == stack.getItem()) {
            return HumanoidModel.ArmPose.CROSSBOW_CHARGE;
        }

        return null;
    }

    private static boolean isCharged(ItemStack stack) {
        if (stack.getItem() instanceof NormalCrossbow) {
            return NormalCrossbow.isCharged(stack);
        }

        if (stack.getItem() instanceof CranequinCrossbow) {
            return CranequinCrossbow.isCharged(stack);
        }

        return false;
    }
}