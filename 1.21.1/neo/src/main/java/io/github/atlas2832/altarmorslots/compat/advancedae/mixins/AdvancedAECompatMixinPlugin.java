package io.github.atlas2832.altarmorslots.compat.advancedae.mixins;

import io.github.atlas2832.altarmorslots.compat.CompatMixinPlugin;

/** Enables the AdvancedAE compat mixins only when AdvancedAE is installed. */
public final class AdvancedAECompatMixinPlugin extends CompatMixinPlugin {

  public AdvancedAECompatMixinPlugin() {
    super("net/pedroksl/advanced_ae/AdvancedAE.class");
  }

  @Override
  protected String modName() {
    return "AdvancedAE";
  }
}
