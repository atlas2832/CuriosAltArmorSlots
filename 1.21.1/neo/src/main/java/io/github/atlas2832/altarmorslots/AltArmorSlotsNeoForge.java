package io.github.atlas2832.altarmorslots;

import com.mojang.logging.LogUtils;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;

@Mod(CommonConstants.MOD_ID)
public final class AltArmorSlotsNeoForge {
  private static final Logger LOGGER = LogUtils.getLogger();

  public AltArmorSlotsNeoForge() {
    for (ArmorSlotMap.Entry entry : ArmorSlotMap.entries()) {
      CuriosApi.registerCurioPredicate(entry.validatorId(),
          result -> ArmorSlotMap.accepts(entry, result.stack()));
    }
    LOGGER.info("{} loaded on NeoForge 1.21.1", CommonConstants.MOD_ID);
  }
}
