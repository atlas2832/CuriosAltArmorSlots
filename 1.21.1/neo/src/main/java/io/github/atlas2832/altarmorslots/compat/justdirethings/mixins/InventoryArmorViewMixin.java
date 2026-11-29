package io.github.atlas2832.altarmorslots.compat.justdirethings.mixins;

import io.github.atlas2832.altarmorslots.compat.justdirethings.ToolSettingsArmorAccess;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shows the Curios armor in JustDireThings' tool settings screen.
 *
 * <p>The screen selects the armor to edit through {@code Inventory#getItem(36..39)}, and the setting
 * packets read it back the same way. The view is limited to the open settings menu. Writes are
 * cancelled only when the read was replaced, so {@code initializeContents} cannot copy Curios into
 * {@code Inventory#armor}.
 */
@Mixin(Inventory.class)
public abstract class InventoryArmorViewMixin {

  @Shadow
  @Final
  public Player player;

  @Inject(method = "getItem", at = @At("HEAD"), cancellable = true)
  private void curios_alt_armor$curiosArmorInToolSettings(int index,
      CallbackInfoReturnable<ItemStack> cir) {
    ItemStack curioStack = ToolSettingsArmorAccess.viewStack(this.player, index);
    if (curioStack != null) {
      cir.setReturnValue(curioStack);
    }
  }

  @Inject(method = "setItem", at = @At("HEAD"), cancellable = true)
  private void curios_alt_armor$blockToolSettingsArmorWrite(int index, ItemStack stack,
      CallbackInfo ci) {
    if (ToolSettingsArmorAccess.showsCurios(this.player, index)) {
      ci.cancel();
    }
  }
}
