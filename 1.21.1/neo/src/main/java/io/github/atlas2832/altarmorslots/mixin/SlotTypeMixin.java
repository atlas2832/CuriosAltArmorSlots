package io.github.atlas2832.altarmorslots.mixin;

import io.github.atlas2832.altarmorslots.ArmorSlotMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.common.slottype.SlotType;

/**
 * Clamps the configured size of the armor slot types.
 *
 * <p>{@code CurioStacksHandler#update()} only sees sizes derived from {@code baseSize}; a data pack
 * that overrides {@code size} in {@code curios/slots/*.json} changes {@code baseSize} directly and
 * never goes through {@code resize}. This clamp covers that path, including the initial size passed
 * to the handler constructor.
 */
@Mixin(SlotType.class)
public abstract class SlotTypeMixin {

  @Final
  @Shadow(remap = false)
  private String identifier;

  @Inject(method = "getSize", at = @At("RETURN"), cancellable = true, remap = false)
  private void curios_alt_armor$clampSize(CallbackInfoReturnable<Integer> cir) {
    if (ArmorSlotMap.isArmorSlot(this.identifier) && cir.getReturnValueI() > 1) {
      cir.setReturnValue(1);
    }
  }
}
