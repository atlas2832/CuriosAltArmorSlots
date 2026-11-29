package io.github.atlas2832.altarmorslots.mixin;

import io.github.atlas2832.altarmorslots.ArmorSlotMap;
import net.minecraft.world.entity.Entity;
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
 * ability applies, so without this they silently do nothing. Only a stack this mod reports through
 * {@code getItemBySlot} is rewritten; unrelated Curios slots keep {@code -1}.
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
      return index >= 0 ? index : slotId;
    }
    return slotId;
  }
}
