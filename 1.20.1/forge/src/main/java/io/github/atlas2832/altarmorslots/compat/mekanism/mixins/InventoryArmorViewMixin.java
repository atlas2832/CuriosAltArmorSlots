package io.github.atlas2832.altarmorslots.compat.mekanism.mixins;

import io.github.atlas2832.altarmorslots.ArmorSlotMap;
import io.github.atlas2832.altarmorslots.CuriosArmorStacks;
import io.github.atlas2832.altarmorslots.compat.advancedae.ArmorSlotView;
import io.github.atlas2832.altarmorslots.compat.mekanism.ModuleTweakable;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shows the Curios armor in Mekanism's module tweaker and lets its settings packet find it.
 *
 * <p>The tweaker and {@code PacketUpdateModuleSettings} read {@code Inventory#getItem(36..39)},
 * bypassing {@code getItemBySlot}. The detour is limited to the open module tweaker, so vanilla's
 * inventory screen and shift-click keep using {@code Inventory#armor}.
 *
 * <p>A tweakable stack wins over a non-tweakable one because the tweaker can only edit module
 * containers. During AdvancedAE menu construction {@link ArmorSlotView} owns the view instead.
 */
@Mixin(Inventory.class)
public abstract class InventoryArmorViewMixin {

  /** {@code Inventory#items} has 36 entries, so the armor compartment starts here. */
  private static final int ARMOR_FIRST_INDEX = 36;

  private static final int ARMOR_LAST_INDEX = ARMOR_FIRST_INDEX + 3;

  @Shadow
  @Final
  public Player player;

  /** The real vanilla armor compartment, in feet, legs, chest, head order. */
  @Shadow
  @Final
  public NonNullList<ItemStack> armor;

  @Inject(method = "getItem", at = @At("HEAD"), cancellable = true)
  private void curios_alt_armor$curiosArmorInModuleTweaker(int index,
      CallbackInfoReturnable<ItemStack> cir) {
    if (index < ARMOR_FIRST_INDEX || index > ARMOR_LAST_INDEX) {
      return;
    }
    Player owner = this.player;
    if (owner == null) {
      return;
    }
    if (ArmorSlotView.isActive()) {
      // The AdvancedAE construction view owns the armor while its menu is built.
      return;
    }
    // null while the player's own InventoryMenu is built; instanceof handles that.
    if (!(owner.containerMenu instanceof ModuleTweakable tweakable)) {
      return;
    }
    int armorIndex = index - ARMOR_FIRST_INDEX;
    ArmorSlotMap.Entry entry = ArmorSlotMap.byArmorIndex(armorIndex);
    if (entry == null) {
      return;
    }
    ItemStack curioStack = CuriosArmorStacks.get(owner, entry);
    if (!tweakable.curios_alt_armor$isTweakable(curioStack)
        && tweakable.curios_alt_armor$isTweakable(this.armor.get(armorIndex))) {
      return;
    }
    if (!curioStack.isEmpty()) {
      cir.setReturnValue(curioStack);
    }
  }
}
