package io.github.atlas2832.altarmorslots.compat.advancedae;

import io.github.atlas2832.altarmorslots.CommonConstants;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * Clears a stale AdvancedAE hotkey window at the start of each tick.
 *
 * <p>The window lasts one keypress, so no legitimate window spans a tick boundary; this recovers
 * the depth a throwing hotkey left behind.
 */
@Mod.EventBusSubscriber(modid = CommonConstants.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AaeWindowSweeper {

  private AaeWindowSweeper() {
  }

  @SubscribeEvent
  public static void onServerTick(TickEvent.ServerTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      AeArmorAccess.clearWindow();
    }
  }

  @SubscribeEvent
  public static void onClientTick(TickEvent.ClientTickEvent event) {
    if (event.phase == TickEvent.Phase.START) {
      AeArmorAccess.clearWindow();
    }
  }
}
