package io.github.atlas2832.altarmorslots.mixin;

import io.github.atlas2832.altarmorslots.ArmorSlotMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;

/**
 * Pins the four armor slot types to exactly one slot.
 *
 * <p>Curios recomputes the slot count from {@code baseSize} plus attribute modifiers in
 * {@code update()} and then calls {@code resize(int)}. Clamping the argument keeps other mods' slot
 * modifiers from adding more than one slot, so the excess stacks are never dropped.
 */
@Mixin(CurioStacksHandler.class)
public abstract class CurioStacksHandlerMixin {

  @Final
  @Shadow(remap = false)
  private String identifier;

  @ModifyArg(
      method = "update",
      remap = false,
      at = @At(
          value = "INVOKE",
          target = "Ltop/theillusivec4/curios/common/inventory/CurioStacksHandler;resize(I)V",
          remap = false
      )
  )
  private int curios_alt_armor$clampResize(int newSize) {
    return ArmorSlotMap.isArmorSlot(this.identifier) ? 1 : newSize;
  }
}
