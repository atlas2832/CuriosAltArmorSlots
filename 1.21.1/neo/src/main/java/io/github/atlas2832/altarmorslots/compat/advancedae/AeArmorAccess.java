package io.github.atlas2832.altarmorslots.compat.advancedae;

import io.github.atlas2832.altarmorslots.compat.CompatTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;

/**
 * AdvancedAE-specific read rules.
 *
 * <p>AdvancedAE reads the armor through {@code Inventory#getItem(36..39)} during menu construction
 * and through {@code Player#getArmorSlots} in the hotkey. The hotkey also gets a per-thread window
 * in which a quantum armor wins over an unrelated armor on the other side.
 *
 * <p>Everything is name-based: AdvancedAE and AE2 are optional and are not compile dependencies.
 */
public final class AeArmorAccess {

  private static final String AAE_PACKAGE = "net.pedroksl.advanced_ae.";

  private static final String AAE_NAMESPACE = "advanced_ae";

  private static final String AAE_PATH_PREFIX = "advanced_ae_";

  /** AE2's menu-host marker; both locator implementations check it. */
  private static final String AE_MENU_ITEM = "appeng.api.implementations.menuobjects.IMenuItem";

  /** Per-class cache; the answer only depends on the class hierarchy. */
  private static final ClassValue<Boolean> AAE_MENU_CLASS = new ClassValue<>() {
    @Override
    protected Boolean computeValue(Class<?> type) {
      for (Class<?> current = type; current != null; current = current.getSuperclass()) {
        if (current.getName().startsWith(AAE_PACKAGE)) {
          return true;
        }
      }
      return false;
    }
  };

  private static final ClassValue<Boolean> AE_MENU_ITEM_CLASS = new ClassValue<>() {
    @Override
    protected Boolean computeValue(Class<?> type) {
      return CompatTypes.implementsInterface(type, AE_MENU_ITEM);
    }
  };

  /** Hotkey window depth; only the AdvancedAE armor hotkey opens it. */
  private static final ThreadLocal<Integer> WINDOW = ThreadLocal.withInitial(() -> 0);

  private AeArmorAccess() {
  }

  /**
   * Returns whether the open menu belongs to AdvancedAE. Plain AE2 and AE2WTLib menus keep reading
   * the real armor slots.
   */
  public static boolean isAaeMenu(AbstractContainerMenu menu) {
    return menu != null && AAE_MENU_CLASS.get(menu.getClass());
  }

  /**
   * Returns whether the menu type id belongs to AdvancedAE. 1.20.1 uses AE2's namespace with an
   * {@code advanced_ae_} path; 1.21.1 uses the mod's own namespace.
   */
  public static boolean isAaeMenuId(ResourceLocation id) {
    return id != null
        && (AAE_NAMESPACE.equals(id.getNamespace()) || id.getPath().startsWith(AAE_PATH_PREFIX));
  }

  /** Returns whether this stack can host an AE2 menu (an {@code IMenuItem}). */
  private static boolean isMenuItem(ItemStack stack) {
    return !stack.isEmpty() && AE_MENU_ITEM_CLASS.get(stack.getItem().getClass());
  }

  /**
   * Returns whether the Curios stack should stand in for the real slot while an AdvancedAE menu is
   * involved. Whichever side holds an AE host wins; Curios keeps priority when both or neither do.
   */
  public static boolean showsCurios(ItemStack curioStack, ItemStack vanillaStack) {
    if (curioStack.isEmpty()) {
      return false;
    }
    if (isMenuItem(curioStack)) {
      return true;
    }
    if (isMenuItem(vanillaStack)) {
      return false;
    }
    return true;
  }

  /** Opens one level of the hotkey window for the current thread. */
  public static void beginWindow() {
    WINDOW.set(WINDOW.get() + 1);
  }

  /** Closes one level of the hotkey window, clamped at zero. */
  public static void endWindow() {
    int depth = WINDOW.get() - 1;
    if (depth <= 0) {
      WINDOW.remove();
    } else {
      WINDOW.set(depth);
    }
  }

  /** Drops every level; safety net for a throwing hotkey. */
  public static void clearWindow() {
    WINDOW.remove();
  }

  /** Returns the stack a vanilla armor read should see; Curios first unless the window flips it. */
  public static ItemStack prefer(ItemStack curioStack, ItemStack vanillaStack) {
    if (curioStack.isEmpty()) {
      return vanillaStack;
    }
    if (WINDOW.get() > 0) {
      if (isMenuItem(curioStack)) {
        return curioStack;
      }
      if (isMenuItem(vanillaStack)) {
        return vanillaStack;
      }
    }
    return curioStack;
  }
}
