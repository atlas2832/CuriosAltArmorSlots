package io.github.atlas2832.altarmorslots.compat.advancedae.mixins;

import io.github.atlas2832.altarmorslots.ArmorSlotMap;
import io.github.atlas2832.altarmorslots.CuriosArmorStacks;
import io.github.atlas2832.altarmorslots.compat.advancedae.AeArmorAccess;
import io.github.atlas2832.altarmorslots.compat.advancedae.ArmorSlotView;
import net.minecraft.core.NonNullList;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Shows the Curios armor through {@code Inventory#getItem(36..39)} while an AdvancedAE menu is
 * being constructed or is open.
 *
 * <p>AE2's locator resolves the menu host from that lookup, so an empty real slot would otherwise
 * prevent the menu from opening. The view is limited to AdvancedAE, so vanilla, plain AE2 and
 * AE2WTLib screens keep seeing the real armor slots.
 *
 * <p>{@link AeArmorAccess#showsCurios} picks the side holding an AE host. Writes are cancelled only
 * when the read was replaced, so {@code initializeContents} cannot copy Curios into
 * {@code Inventory#armor}.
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
  private void curios_alt_armor$curiosArmorInAaeMenu(int index,
      CallbackInfoReturnable<ItemStack> cir) {
    if (index < ARMOR_FIRST_INDEX || index > ARMOR_LAST_INDEX) {
      return;
    }
    Player owner = this.player;
    if (owner == null || !isViewActive(owner)) {
      return;
    }
    ItemStack curioStack = curiosArmor(owner, index);
    if (AeArmorAccess.showsCurios(curioStack, this.armor.get(index - ARMOR_FIRST_INDEX))) {
      cir.setReturnValue(curioStack);
    }
  }

  @Inject(method = "setItem", at = @At("HEAD"), cancellable = true)
  private void curios_alt_armor$blockAeArmorWrite(int index, ItemStack stack, CallbackInfo ci) {
    if (index < ARMOR_FIRST_INDEX || index > ARMOR_LAST_INDEX) {
      return;
    }
    Player owner = this.player;
    if (owner == null || !isViewActive(owner)) {
      return;
    }
    // Cancel only when the read is replaced, otherwise the write is the legitimate vanilla value.
    if (AeArmorAccess.showsCurios(curiosArmor(owner, index),
        this.armor.get(index - ARMOR_FIRST_INDEX))) {
      ci.cancel();
    }
  }

  /** Clears a construction window leaked by a throwing menu constructor. */
  @Inject(method = "tick", at = @At("HEAD"))
  private void curios_alt_armor$clearConstructionView(CallbackInfo ci) {
    ArmorSlotView.clear();
  }

  private static boolean isViewActive(Player owner) {
    return ArmorSlotView.isActive() || AeArmorAccess.isAaeMenu(owner.containerMenu);
  }

  private static ItemStack curiosArmor(Player owner, int index) {
    ArmorSlotMap.Entry entry = ArmorSlotMap.byArmorIndex(index - ARMOR_FIRST_INDEX);
    return entry == null ? ItemStack.EMPTY : CuriosArmorStacks.get(owner, entry);
  }
}
