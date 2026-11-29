package io.github.atlas2832.altarmorslots;

import java.util.List;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.common.Tags;

/**
 * The four Curios slots that behave as vanilla armor slots.
 *
 * <p>The slot ids are also used as the validator keys in the slot data files
 * ({@code data/curios_alt_armor/curios/slots/*.json}) and as the patch keys of
 * the Curios predicates registered by the mod.
 */
public final class ArmorSlotMap {

  public static final String HEAD = "armor_head";
  public static final String CHEST = "armor_chest";
  public static final String LEGS = "armor_legs";
  public static final String FEET = "armor_feet";

  /** Vanilla {@code Inventory#armor} order: index 0 is feet, index 3 is head. */
  private static final EquipmentSlot[] BY_ARMOR_INDEX = {
      EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
  };

  public record Entry(String slotId, EquipmentSlot equipmentSlot, TagKey<Item> tag) {

    public ResourceLocation validatorId() {
      return new ResourceLocation(CommonConstants.MOD_ID, this.slotId);
    }
  }

  private static final List<Entry> ENTRIES = List.of(
      new Entry(HEAD, EquipmentSlot.HEAD, Tags.Items.ARMORS_HELMETS),
      new Entry(CHEST, EquipmentSlot.CHEST, Tags.Items.ARMORS_CHESTPLATES),
      new Entry(LEGS, EquipmentSlot.LEGS, Tags.Items.ARMORS_LEGGINGS),
      new Entry(FEET, EquipmentSlot.FEET, Tags.Items.ARMORS_BOOTS)
  );

  private ArmorSlotMap() {
  }

  public static List<Entry> entries() {
    return ENTRIES;
  }

  /** Returns the entry for a Curios slot id, or {@code null} when the id is not ours. */
  public static Entry bySlotId(String slotId) {
    for (Entry entry : ENTRIES) {
      if (entry.slotId().equals(slotId)) {
        return entry;
      }
    }
    return null;
  }

  /** Returns the entry for a vanilla armor {@link EquipmentSlot}, or {@code null}. */
  public static Entry byEquipmentSlot(EquipmentSlot slot) {
    for (Entry entry : ENTRIES) {
      if (entry.equipmentSlot() == slot) {
        return entry;
      }
    }
    return null;
  }

  /** Returns the entry for a {@code Inventory#armor} index, or {@code null} when out of range. */
  public static Entry byArmorIndex(int index) {
    if (index < 0 || index >= BY_ARMOR_INDEX.length) {
      return null;
    }
    return byEquipmentSlot(BY_ARMOR_INDEX[index]);
  }

  /**
   * Returns the {@code Inventory#armor} index for an equipment slot, or {@code -1} when the slot is
   * not an armor slot.
   */
  public static int armorIndex(EquipmentSlot slot) {
    for (int i = 0; i < BY_ARMOR_INDEX.length; i++) {
      if (BY_ARMOR_INDEX[i] == slot) {
        return i;
      }
    }
    return -1;
  }

  public static boolean isArmorSlot(String slotId) {
    return bySlotId(slotId) != null;
  }

  /**
   * Whether the stack may be placed in the slot.
   *
   * <p>Accepted when the item is an {@link ArmorItem} for that body part, or when it is tagged as
   * armor for that body part. Keeping this to a predicate means no item tag files are needed.
   */
  public static boolean accepts(Entry entry, ItemStack stack) {
    if (stack.isEmpty()) {
      return false;
    }
    if (stack.getItem() instanceof ArmorItem armorItem) {
      return armorItem.getEquipmentSlot() == entry.equipmentSlot();
    }
    return stack.is(entry.tag());
  }
}
