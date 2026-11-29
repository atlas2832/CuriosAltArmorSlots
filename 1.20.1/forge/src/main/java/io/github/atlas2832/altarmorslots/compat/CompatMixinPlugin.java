package io.github.atlas2832.altarmorslots.compat;

import java.util.List;
import java.util.Set;
import org.objectweb.asm.tree.ClassNode;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Base for the optional compat mixin configs.
 *
 * <p>A resource lookup avoids loading the target mod before Mixin can transform it; a missing mod
 * then skips its mixins instead of leaving {@code Error loading class} warnings.
 */
public abstract class CompatMixinPlugin implements IMixinConfigPlugin {

  private static final Logger LOGGER = LoggerFactory.getLogger("curios_alt_armor");

  private final String targetResource;
  private boolean present;

  protected CompatMixinPlugin(String targetResource) {
    this.targetResource = targetResource;
  }

  /** Name used in the debug message; matches the mod's display name. */
  protected abstract String modName();

  @Override
  public void onLoad(String mixinPackage) {
    ClassLoader loader = getClass().getClassLoader();
    this.present = loader != null && loader.getResource(this.targetResource) != null;
    if (!this.present) {
      LOGGER.debug("{} is not installed, skipping the {} compat mixins", modName(), modName());
    }
  }

  @Override
  public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
    return this.present;
  }

  @Override
  public String getRefMapperConfig() {
    return null;
  }

  @Override
  public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
  }

  @Override
  public List<String> getMixins() {
    return null;
  }

  @Override
  public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName,
      IMixinInfo mixinInfo) {
  }

  @Override
  public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName,
      IMixinInfo mixinInfo) {
  }
}
