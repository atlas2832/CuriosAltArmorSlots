package io.github.atlas2832.altarmorslots.compat.mekanism.mixins;

import io.github.atlas2832.altarmorslots.compat.CompatMixinPlugin;

/** Enables the Mekanism compat mixins only when Mekanism is installed. */
public final class MekanismCompatMixinPlugin extends CompatMixinPlugin {

  public MekanismCompatMixinPlugin() {
    super("mekanism/common/inventory/container/ModuleTweakerContainer.class");
  }

  @Override
  protected String modName() {
    return "Mekanism";
  }
}
