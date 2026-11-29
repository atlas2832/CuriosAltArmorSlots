package io.github.atlas2832.altarmorslots.event;

import io.github.atlas2832.altarmorslots.ArmorSlotMap;
import io.github.atlas2832.altarmorslots.CommonConstants;
import io.github.atlas2832.altarmorslots.CuriosArmorStacks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;

/**
 * Bridges {@code ItemStack#onArmorTick} to the armor worn in Curios.
 *
 * <p>On 1.20.1, {@code Inventory#tick} calls {@code onArmorTick} for the real armor slots only,
 * while Curios only calls {@code inventoryTick}. This runs at the end of {@code Player#tick}, which
 * is where the real armor gets ticked too, on both the logical client and server.
 */
@Mod.EventBusSubscriber(modid = CommonConstants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ArmorTickBridge {

  private ArmorTickBridge() {
  }

  @SubscribeEvent
  public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
    if (event.phase != TickEvent.Phase.END) {
      return;
    }
    Player player = event.player;
    ICuriosItemHandler inventory = CuriosArmorStacks.inventory(player);
    if (inventory == null) {
      return;
    }
    for (ArmorSlotMap.Entry entry : ArmorSlotMap.entries()) {
      ItemStack stack = CuriosArmorStacks.get(inventory, entry);
      if (!stack.isEmpty()) {
        stack.onArmorTick(player.level(), player);
      }
    }
  }
}
