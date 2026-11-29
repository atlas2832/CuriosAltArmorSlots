package io.github.atlas2832.altarmorslots.mixin;

import io.github.atlas2832.altarmorslots.CuriosArmorStacks;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Makes vanilla equipment reads see the armor worn in Curios. The AdvancedAE hotkey window is the
 * only exception; writes ({@code setItemSlot}) are not emulated.
 */
@Mixin(Player.class)
public abstract class PlayerMixin {

  @Inject(method = "getItemBySlot", at = @At("RETURN"), cancellable = true)
  private void curios_alt_armor$preferCuriosArmor(EquipmentSlot slot,
      CallbackInfoReturnable<ItemStack> cir) {
    ItemStack stack = CuriosArmorStacks.find((Player) (Object) this, slot);
    if (stack != null) {
      cir.setReturnValue(stack);
    }
  }

  @Inject(method = "getArmorSlots", at = @At("RETURN"), cancellable = true)
  private void curios_alt_armor$mergeArmorSlots(CallbackInfoReturnable<Iterable<ItemStack>> cir) {
    List<ItemStack> merged =
        CuriosArmorStacks.mergeArmorSlots((Player) (Object) this, cir.getReturnValue());
    if (merged != null) {
      cir.setReturnValue(merged);
    }
  }
}
