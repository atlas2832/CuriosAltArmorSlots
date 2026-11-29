package io.github.atlas2832.altarmorslots.compat.justdirethings.mixins;

import io.github.atlas2832.altarmorslots.compat.CompatMixinPlugin;

/** Enables the JustDireThings compat mixins only when JustDireThings is installed. */
public final class JustDireThingsCompatMixinPlugin extends CompatMixinPlugin {

  public JustDireThingsCompatMixinPlugin() {
    super("com/direwolf20/justdirethings/JustDireThings.class");
  }

  @Override
  protected String modName() {
    return "JustDireThings";
  }
}
