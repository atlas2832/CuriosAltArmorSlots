package io.github.atlas2832.altarmorslots.compat.advancedae;

import io.github.atlas2832.altarmorslots.CommonConstants;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Clears a stale AdvancedAE hotkey window at the start of each tick.
 *
 * <p>The window lasts one keypress, so no legitimate window spans a tick boundary; this recovers
 * the depth a throwing hotkey left behind.
 */
@EventBusSubscriber(modid = CommonConstants.MOD_ID)
public final class AaeWindowSweeper {

  private AaeWindowSweeper() {
  }

  @SubscribeEvent
  public static void onServerTick(ServerTickEvent.Pre event) {
    AeArmorAccess.clearWindow();
  }

  @SubscribeEvent
  public static void onClientTick(ClientTickEvent.Pre event) {
    AeArmorAccess.clearWindow();
  }
}
