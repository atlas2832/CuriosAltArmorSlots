package io.github.atlas2832.altarmorslots.mixin;

import io.github.atlas2832.altarmorslots.ArmorSlotMap;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Routes durability damage from the real armor slots to the Curios armor.
 *
 * <p>{@code Inventory#hurtArmor} reads {@code this.armor} directly and never goes through
 * {@code getItemBySlot}, so a mixin is required on 1.20.1. On 1.21.1 the same path already uses
 * {@code getItemBySlot}.
 */
@Mixin(Inventory.class)
public abstract class InventoryMixin {

  @Redirect(
      method = "hurtArmor",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/core/NonNullList;get(I)Ljava/lang/Object;")
  )
  private Object curios_alt_armor$hurtCuriosArmor(NonNullList<ItemStack> armor, int index) {
    Inventory self = (Inventory) (Object) this;
    if (armor == self.armor) {
      ArmorSlotMap.Entry entry = ArmorSlotMap.byArmorIndex(index);
      if (entry != null) {
        return self.player.getItemBySlot(entry.equipmentSlot());
      }
    }
    return armor.get(index);
  }
}
