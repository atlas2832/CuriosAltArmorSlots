package io.github.atlas2832.altarmorslots;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import top.theillusivec4.curios.api.CuriosApi;

@Mod(CommonConstants.MOD_ID)
public final class AltArmorSlotsForge {
  private static final Logger LOGGER = LogUtils.getLogger();

  public AltArmorSlotsForge() {
    for (ArmorSlotMap.Entry entry : ArmorSlotMap.entries()) {
      CuriosApi.registerCurioPredicate(entry.validatorId(),
          result -> ArmorSlotMap.accepts(entry, result.stack()));
    }
    LOGGER.info("{} loaded on Forge 1.20.1", CommonConstants.MOD_ID);
  }
}
