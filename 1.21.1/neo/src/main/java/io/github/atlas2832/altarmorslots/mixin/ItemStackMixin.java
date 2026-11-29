package io.github.atlas2832.altarmorslots.mixin;

import io.github.atlas2832.altarmorslots.ArmorSlotMap;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Gives slot-aware armor the vanilla armor index instead of Curios' {@code -1}.
 *
 * <p>Tinkers' {@code INVENTORY_TICK} and TICEX's modifiers use that index to decide whether an
 * ability applies, so without this they silently do nothing. On 1.21.1 the index is the merged
 * inventory index ({@code 36..39}). Only a stack this mod reports through {@code getItemBySlot} is
 * rewritten.
 */
@Mixin(ItemStack.class)
public abstract class ItemStackMixin {

  @ModifyVariable(
      method = "inventoryTick",
      at = @At("HEAD"),
      argsOnly = true,
      index = 3
  )
  private int curios_alt_armor$armorSlot(int slotId, Level level, Entity entity) {
    if (slotId >= 0 || !(entity instanceof Player player)) {
      return slotId;
    }
    ItemStack stack = (ItemStack) (Object) this;
    for (ArmorSlotMap.Entry entry : ArmorSlotMap.entries()) {
      if (!ArmorSlotMap.accepts(entry, stack)) {
        continue;
      }
      if (player.getItemBySlot(entry.equipmentSlot()) != stack) {
        return slotId;
      }
      int index = ArmorSlotMap.armorIndex(entry.equipmentSlot());
      // 1.21.1 uses the merged inventory index; AAE and TICEX compare against 36..39.
      return index >= 0 ? Inventory.INVENTORY_SIZE + index : slotId;
    }
    return slotId;
  }
}
