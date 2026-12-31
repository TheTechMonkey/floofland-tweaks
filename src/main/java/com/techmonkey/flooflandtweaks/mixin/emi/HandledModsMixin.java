package com.techmonkey.flooflandtweaks.mixin.emi;

import java.util.HashSet;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * EMI skips the JEI plugin of every mod that lists an EMI plugin. Tom's Simple Storage 2.13.1 lists one that is not in
 * its jar, so it ended up with neither: no + button, no search sync and no dragging items into filters. A mod only
 * counts as handled by EMI when at least one of the plugins it lists really exists.
 */
@Pseudo
@Mixin(targets = "dev.emi.emi.jemi.JemiUtil", remap = false)
public class HandledModsMixin {
	@Inject(method = "getHandledMods", at = @At("RETURN"), cancellable = true, remap = false)
	private static void flooflandTweaks$onlyRealPlugins(CallbackInfoReturnable<Set<String>> cir) {
		Set<String> real = new HashSet<>();
		Set<String> missing = new HashSet<>();
		for (var container : FabricLoader.getInstance().getEntrypointContainers("emi", Object.class)) {
			String id = container.getProvider().getMetadata().getId();
			String className = container.getDefinition().split("::", 2)[0];
			boolean exists = HandledModsMixin.class.getClassLoader().getResource(className.replace('.', '/') + ".class") != null;
			(exists ? real : missing).add(id);
		}
		missing.removeAll(real);
		Set<String> handled = new HashSet<>(cir.getReturnValue());
		if (handled.removeAll(missing)) cir.setReturnValue(handled);
	}
}
