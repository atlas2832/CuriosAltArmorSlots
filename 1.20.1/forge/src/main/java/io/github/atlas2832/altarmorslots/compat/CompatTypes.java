package io.github.atlas2832.altarmorslots.compat;

/**
 * Name-based type checks shared by the optional compats.
 *
 * <p>The compats must not reference their target mods at compile time, so interfaces are matched by
 * their fully qualified name while walking the class hierarchy. Results are cached per class by the
 * callers, because the answer only depends on the hierarchy.
 */
public final class CompatTypes {

  private CompatTypes() {
  }

  /** Returns whether {@code type} or one of its superclasses implements the named interface. */
  public static boolean implementsInterface(Class<?> type, String interfaceName) {
    for (Class<?> current = type; current != null; current = current.getSuperclass()) {
      if (declaresInterface(current, interfaceName)) {
        return true;
      }
    }
    return false;
  }

  private static boolean declaresInterface(Class<?> type, String interfaceName) {
    for (Class<?> iface : type.getInterfaces()) {
      if (iface.getName().equals(interfaceName) || declaresInterface(iface, interfaceName)) {
        return true;
      }
    }
    return false;
  }
}
