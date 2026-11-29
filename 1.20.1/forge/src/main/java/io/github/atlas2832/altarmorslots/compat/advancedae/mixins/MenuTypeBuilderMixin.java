package io.github.atlas2832.altarmorslots.compat.advancedae.mixins;

import io.github.atlas2832.altarmorslots.compat.advancedae.AeArmorAccess;
import io.github.atlas2832.altarmorslots.compat.advancedae.ArmorSlotView;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Opens {@link ArmorSlotView} around AdvancedAE menu construction.
 *
 * <p>AE2 resolves the host locator before {@code player.containerMenu} is set, so
 * {@link AeArmorAccess#isAaeMenu} cannot apply yet. {@code open} runs on the server and
 * {@code fromNetwork} on the client; both need the view.
 *
 * <p>Only AdvancedAE menu ids enter the view, so plain AE2 and AE2WTLib menus are untouched. The
 * target is not a compile dependency, hence {@link Pseudo} and {@code remap = false}; the handlers
 * take only the callback info and therefore never name AE2 types.
 */
@Pseudo
@Mixin(targets = "appeng.menu.implementations.MenuTypeBuilder", remap = false)
public abstract class MenuTypeBuilderMixin {

  /** The menu type id; non-null before {@code open} / {@code fromNetwork} can run. */
  @Shadow
  private ResourceLocation id;

  @Inject(method = "open", at = @At("HEAD"))
  private void curios_alt_armor$enterOpen(CallbackInfoReturnable<Boolean> cir) {
    if (isAdvancedAe()) {
      ArmorSlotView.enter();
    }
  }

  @Inject(method = "open", at = @At("RETURN"))
  private void curios_alt_armor$exitOpen(CallbackInfoReturnable<Boolean> cir) {
    if (isAdvancedAe()) {
      ArmorSlotView.exit();
    }
  }

  @Inject(method = "fromNetwork", at = @At("HEAD"))
  private void curios_alt_armor$enterFromNetwork(CallbackInfoReturnable<Object> cir) {
    if (isAdvancedAe()) {
      ArmorSlotView.enter();
    }
  }

  @Inject(method = "fromNetwork", at = @At("RETURN"))
  private void curios_alt_armor$exitFromNetwork(CallbackInfoReturnable<Object> cir) {
    if (isAdvancedAe()) {
      ArmorSlotView.exit();
    }
  }

  private boolean isAdvancedAe() {
    return AeArmorAccess.isAaeMenuId(this.id);
  }
}
