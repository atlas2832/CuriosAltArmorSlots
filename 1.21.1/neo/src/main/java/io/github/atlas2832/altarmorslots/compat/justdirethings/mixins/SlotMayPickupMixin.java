package io.github.atlas2832.altarmorslots.compat.justdirethings.mixins;

import io.github.atlas2832.altarmorslots.compat.justdirethings.ToolSettingsArmorAccess;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Stops JustDireThings' settings screen from taking the Curios armor it only displays.
 *
 * <p>The screen's slot for inventory index 36..39 is backed by the real armor compartment, so a
 * pickup or hotbar swap would remove the wrong stack and could copy the live Curios stack into the
 * hotbar. Making the displayed slot read-only keeps the screen a settings view.
 */
@Mixin(Slot.class)
public abstract class SlotMayPickupMixin {

  @Shadow
  @Final
  public Container container;

  @Shadow
  @Final
  private int slot;

  @Inject(method = "mayPickup", at = @At("HEAD"), cancellable = true)
  private void curios_alt_armor$blockCuriosArmorTake(Player player,
      CallbackInfoReturnable<Boolean> cir) {
    if (this.container instanceof Inventory inventory
        && ToolSettingsArmorAccess.showsCurios(inventory.player, this.slot)) {
      cir.setReturnValue(false);
    }
  }
}
