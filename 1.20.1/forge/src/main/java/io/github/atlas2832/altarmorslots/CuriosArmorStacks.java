package io.github.atlas2832.altarmorslots;

import io.github.atlas2832.altarmorslots.compat.advancedae.AeArmorAccess;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

/** Read-only access to the armor stacks held by Curios. The returned stack is the live stack. */
public final class CuriosArmorStacks {

  private CuriosArmorStacks() {
  }

  /** Returns the Curios inventory of the player, or {@code null} when Curios is not attached. */
  public static ICuriosItemHandler inventory(Player player) {
    return CuriosApi.getCuriosInventory(player).resolve().orElse(null);
  }

  /** Returns the stack in the slot, or {@link ItemStack#EMPTY}. */
  public static ItemStack get(ICuriosItemHandler inventory, ArmorSlotMap.Entry entry) {
    ICurioStacksHandler stacks = inventory.getStacksHandler(entry.slotId()).orElse(null);
    if (stacks == null || stacks.getSlots() < 1) {
      return ItemStack.EMPTY;
    }
    return stacks.getStacks().getStackInSlot(0);
  }

  /** Returns the stack in the slot, or {@link ItemStack#EMPTY}. */
  public static ItemStack get(Player player, ArmorSlotMap.Entry entry) {
    ICuriosItemHandler inventory = inventory(player);
    return inventory == null ? ItemStack.EMPTY : get(inventory, entry);
  }

  /**
   * Returns the Curios stack standing in for the vanilla slot, or {@code null} when the real slot
   * should be used instead. The AdvancedAE hotkey window is the only case that can flip the choice.
   */
  public static ItemStack find(Player player, EquipmentSlot slot) {
    int armorIndex = ArmorSlotMap.armorIndex(slot);
    ArmorSlotMap.Entry entry = ArmorSlotMap.byArmorIndex(armorIndex);
    if (entry == null) {
      return null;
    }
    ItemStack curio = get(player, entry);
    if (curio.isEmpty()) {
      return null;
    }
    ItemStack vanillaStack = player.getInventory().armor.get(armorIndex);
    return AeArmorAccess.prefer(curio, vanillaStack) == curio ? curio : null;
  }

  /**
   * Builds the four vanilla armor slots with Curios taking priority, falling back to the real slot
   * when the matching Curios slot is empty.
   *
   * @return the replacement list, or {@code null} when every slot resolves to the vanilla stack
   */
  public static List<ItemStack> mergeArmorSlots(Player player, Iterable<ItemStack> vanilla) {
    ICuriosItemHandler inventory = inventory(player);
    if (inventory == null) {
      return null;
    }
    List<ItemStack> merged = new ArrayList<>(4);
    boolean replaced = false;
    int index = 0;
    for (ItemStack vanillaStack : vanilla) {
      ArmorSlotMap.Entry entry = ArmorSlotMap.byArmorIndex(index++);
      ItemStack curio = entry == null ? ItemStack.EMPTY : get(inventory, entry);
      ItemStack chosen = AeArmorAccess.prefer(curio, vanillaStack);
      merged.add(chosen);
      if (chosen != vanillaStack) {
        replaced = true;
      }
    }
    return replaced ? merged : null;
  }
}
