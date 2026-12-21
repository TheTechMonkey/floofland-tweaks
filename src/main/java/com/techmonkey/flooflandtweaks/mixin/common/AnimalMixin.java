package com.techmonkey.flooflandtweaks.mixin.common;

import com.techmonkey.flooflandtweaks.tosstofeed.FoodSeeker;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.animal.Animal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Animal.class)
public abstract class AnimalMixin {
    @Inject(method = "customServerAiStep", at = @At("TAIL"))
    private void tossToFeed$seekDroppedFood(ServerLevel level, CallbackInfo ci) {
        FoodSeeker.tick((Animal) (Object) this, level);
    }
}
