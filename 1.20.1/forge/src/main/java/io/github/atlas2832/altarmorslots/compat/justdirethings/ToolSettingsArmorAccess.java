package io.github.atlas2832.altarmorslots.compat.justdirethings;

import io.github.atlas2832.altarmorslots.ArmorSlotMap;
import io.github.atlas2832.altarmorslots.CuriosArmorStacks;
import io.github.atlas2832.altarmorslots.compat.CompatTypes;
import io.github.atlas2832.altarmorslots.compat.advancedae.ArmorSlotView;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * JustDireThings-specific read rules for its tool settings screen.
 *
 * <p>The screen and its setting packets read the armor through {@code Inventory#getItem(36..39)}.
 * The view is limited to that open menu, and only when the Curios side holds something the screen
 * can edit. Everything is name-based: JustDireThings is optional and not a compile dependency.
 */
public final class ToolSettingsArmorAccess {

  private static final String TOOL_SETTINGS_MENU =
      "com.direwolf20.justdirethings.common.containers.ToolSettingContainer";

  private static final String TOGGLEABLE_TOOL =
      "com.direwolf20.justdirethings.common.items.interfaces.ToggleableTool";

  /** {@code Inventory#items} has 36 entries, so the armor compartment starts here. */
  private static final int ARMOR_FIRST_INDEX = 36;

  private static final int ARMOR_LAST_INDEX = ARMOR_FIRST_INDEX + 3;

  /** Per-class cache; the answer only depends on the class hierarchy. */
  private static final ClassValue<Boolean> TOOL_SETTINGS_MENU_CLASS = new ClassValue<>() {
    @Override
    protected Boolean computeValue(Class<?> type) {
      for (Class<?> current = type; current != null; current = current.getSuperclass()) {
        if (current.getName().equals(TOOL_SETTINGS_MENU)) {
          return true;
        }
      }
      return false;
    }
  };

  private static final ClassValue<Boolean> TOGGLEABLE_TOOL_CLASS = new ClassValue<>() {
    @Override
    protected Boolean computeValue(Class<?> type) {
      return CompatTypes.implementsInterface(type, TOGGLEABLE_TOOL);
    }
  };

  private ToolSettingsArmorAccess() {
  }

  /**
   * Returns the Curios stack that should stand in for the vanilla armor slot, or {@code null} when
   * the real slot should be read.
   *
   * <p>Like Mekanism's module tweaker, the screen can only edit a ToggleableTool, so that side wins.
   * Curios keeps priority when both or neither side can be edited.
   */
  public static ItemStack viewStack(Player owner, int index) {
    if (owner == null || index < ARMOR_FIRST_INDEX || index > ARMOR_LAST_INDEX) {
      return null;
    }
    if (ArmorSlotView.isActive() || !isToolSettingsMenu(owner.containerMenu)) {
      return null;
    }
    ItemStack curioStack = curiosArmor(owner, index);
    if (curioStack.isEmpty()) {
      return null;
    }
    ItemStack vanillaStack = owner.getInventory().armor.get(index - ARMOR_FIRST_INDEX);
    return isToggleableTool(curioStack) || !isToggleableTool(vanillaStack) ? curioStack : null;
  }

  /** Returns whether the Curios stack replaces the vanilla armor slot at {@code index}. */
  public static boolean showsCurios(Player owner, int index) {
    return viewStack(owner, index) != null;
  }

  /** Returns the Curios stack for a vanilla armor index, or {@link ItemStack#EMPTY}. */
  public static ItemStack curiosArmor(Player owner, int index) {
    ArmorSlotMap.Entry entry = ArmorSlotMap.byArmorIndex(index - ARMOR_FIRST_INDEX);
    return entry == null ? ItemStack.EMPTY : CuriosArmorStacks.get(owner, entry);
  }

  private static boolean isToolSettingsMenu(AbstractContainerMenu menu) {
    return menu != null && TOOL_SETTINGS_MENU_CLASS.get(menu.getClass());
  }

  private static boolean isToggleableTool(ItemStack stack) {
    return !stack.isEmpty() && TOGGLEABLE_TOOL_CLASS.get(stack.getItem().getClass());
  }
}
