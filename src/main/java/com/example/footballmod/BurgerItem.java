package com.example.footballmod;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

/**
 * Бургер: обычная еда, а ещё успокаивает Гиганта-футболиста.
 * - съесть бургер рядом с футболистом (до 16 блоков) - все футболисты рядом успокаиваются;
 * - ПКМ бургером по футболисту - накормить его (бургер тратится).
 * Ударишь успокоенного футболиста - он снова разозлится.
 */
public class BurgerItem extends Item {

    private static final double CALM_RADIUS = 16.0;

    public BurgerItem(Properties properties) {
        super(properties);
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity entity) {
        ItemStack result = super.finishUsingItem(stack, level, entity);
        if (!level.isClientSide) {
            for (FootballerEntity footballer : level.getEntitiesOfClass(
                    FootballerEntity.class, entity.getBoundingBox().inflate(CALM_RADIUS))) {
                footballer.calmDown(FootballerEntity.CALM_TICKS);
            }
        }
        return result;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target,
                                                  InteractionHand hand) {
        if (target instanceof FootballerEntity footballer) {
            if (!player.level().isClientSide) {
                footballer.calmDown(FootballerEntity.CALM_TICKS);
                if (!player.getAbilities().instabuild) {
                    stack.shrink(1);
                }
            }
            return InteractionResult.sidedSuccess(player.level().isClientSide);
        }
        return InteractionResult.PASS;
    }
}
