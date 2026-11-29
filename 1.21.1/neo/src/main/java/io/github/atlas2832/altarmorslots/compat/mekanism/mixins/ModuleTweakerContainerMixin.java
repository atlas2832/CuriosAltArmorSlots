package io.github.atlas2832.altarmorslots.compat.mekanism.mixins;

import io.github.atlas2832.altarmorslots.ArmorSlotMap;
import io.github.atlas2832.altarmorslots.CuriosArmorStacks;
import io.github.atlas2832.altarmorslots.compat.mekanism.ModuleTweakable;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/**
 * Widens Mekanism's module-tweaker gate to the armor worn in Curios.
 *
 * <p>{@code hasTweakableItem} only scans {@code Inventory#items}, {@code armor} and {@code offhand},
 * so armor reported through {@code getItemBySlot} has to be added here. The string target and the
 * optional config keep this class out of packs without Mekanism.
 */
@Pseudo
@Mixin(targets = "mekanism.common.inventory.container.ModuleTweakerContainer", remap = false)
public abstract class ModuleTweakerContainerMixin implements ModuleTweakable {

  /** Mekanism's own item test (module container check). */
  @Shadow
  public static boolean isTweakableItem(ItemStack stack) {
    throw new AssertionError();
  }

  /** Exposes Mekanism's check to {@code InventoryArmorViewMixin} without reflection. */
  @Override
  public boolean curios_alt_armor$isTweakable(ItemStack stack) {
    return isTweakableItem(stack);
  }

  @Inject(method = "hasTweakableItem", at = @At("RETURN"), cancellable = true, remap = false)
  private static void curios_alt_armor$countCuriosArmor(Player player,
      CallbackInfoReturnable<Boolean> cir) {
    if (cir.getReturnValueZ()) {
      return;
    }
    ICuriosItemHandler inventory = CuriosArmorStacks.inventory(player);
    if (inventory == null) {
      return;
    }
    for (ArmorSlotMap.Entry entry : ArmorSlotMap.entries()) {
      if (isTweakableItem(CuriosArmorStacks.get(inventory, entry))) {
        cir.setReturnValue(true);
        return;
      }
    }
  }
}
