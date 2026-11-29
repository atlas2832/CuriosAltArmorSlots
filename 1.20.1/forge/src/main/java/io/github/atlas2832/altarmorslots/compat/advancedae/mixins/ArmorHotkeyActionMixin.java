package io.github.atlas2832.altarmorslots.compat.advancedae.mixins;

import io.github.atlas2832.altarmorslots.compat.advancedae.AeArmorAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Opens the AdvancedAE window around the quantum armor config hotkey.
 *
 * <p>{@code run} scans {@code Player#getArmorSlots}; with the Curios-first rule an unrelated armor
 * in Curios would hide a quantum piece in the real slot. The window exists for the screen, not for
 * armor behaviour.
 *
 * <p>The target is the {@code ae2addonlib} class registered by
 * {@code HotkeyRegistry#registerArmorAction}; AdvancedAE's own record of the same name is unused.
 * AdvancedAE is not a compile dependency, hence the string target and {@code remap = false}.
 */
@Pseudo
@Mixin(targets = "net.pedroksl.ae2addonlib.util.ArmorHotkeyAction", remap = false)
public abstract class ArmorHotkeyActionMixin {

  @Inject(method = "run", at = @At("HEAD"))
  private void curios_alt_armor$enterAaeWindow(CallbackInfoReturnable<Boolean> cir) {
    AeArmorAccess.beginWindow();
  }

  @Inject(method = "run", at = @At("RETURN"))
  private void curios_alt_armor$exitAaeWindow(CallbackInfoReturnable<Boolean> cir) {
    AeArmorAccess.endWindow();
  }
}
