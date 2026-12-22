package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.buddingamethyst.BuddingAmethyst;
import java.util.List;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Lets Silk Touch pick up budding amethyst. */
@Mixin(BlockBehaviour.class)
public abstract class BlockDropsMixin {
    @Inject(method = "getDrops", at = @At("RETURN"), cancellable = true)
    private void floofland_tweaks$silkTouchBuddingAmethyst(BlockState state, LootParams.Builder params, CallbackInfoReturnable<List<ItemStack>> cir) {
        List<ItemStack> vanilla = cir.getReturnValue();
        List<ItemStack> drops = BuddingAmethyst.drops(state, params, vanilla);
        if (drops != vanilla) {
            cir.setReturnValue(drops);
        }
    }
}
