package io.github.atlas2832.altarmorslots.compat.advancedae;

/**
 * Per-thread switch that enables the {@code Inventory#getItem(36..39)} view while an AE menu is
 * being constructed, before {@code player.containerMenu} points at it. Depth-counted so nested
 * constructions balance.
 */
public final class ArmorSlotView {

  private static final ThreadLocal<Integer> DEPTH = ThreadLocal.withInitial(() -> 0);

  private ArmorSlotView() {
  }

  /** Opens the view for the current thread. */
  public static void enter() {
    DEPTH.set(DEPTH.get() + 1);
  }

  /** Closes one level of the view for the current thread. */
  public static void exit() {
    int depth = DEPTH.get() - 1;
    if (depth <= 0) {
      DEPTH.remove();
    } else {
      DEPTH.set(depth);
    }
  }

  /** Returns whether the current thread is inside a menu-construction window. */
  public static boolean isActive() {
    return DEPTH.get() > 0;
  }

  /** Drops every level; safety net for a throwing menu constructor. */
  public static void clear() {
    DEPTH.remove();
  }
}
