package io.github.atlas2832.altarmorslots.compat.mekanism;

import net.minecraft.world.item.ItemStack;

/**
 * Capability added to Mekanism's {@code ModuleTweakerContainer} to expose its
 * {@code isTweakableItem} check without reflection. It lives outside the mixin package because
 * Mixin rejects direct references to classes inside a declared mixin package.
 */
public interface ModuleTweakable {

  /** Mirrors {@code ModuleTweakerContainer#isTweakableItem(ItemStack)}. */
  boolean curios_alt_armor$isTweakable(ItemStack stack);
}
