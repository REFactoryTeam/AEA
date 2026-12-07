package com.ref.aea.integration.appflux;

import appeng.api.upgrades.Upgrades;
import com.glodblock.github.appflux.common.AFItemAndBlock;
import com.glodblock.github.appflux.util.AFUtil;
import com.glodblock.github.appflux.util.helpers.INeighborListener;
import com.ref.aea.AEA;
import com.ref.aea.integration.aae.AAEIntegration;
import com.ref.aea.integration.ae2.AE2Integration;
import com.ref.aea.integration.eae.EAEIntegration;
import java.util.function.BiConsumer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ItemLike;

public class AppFluxIntegration {

  public static void initUpgrades() {
    if (AFItemAndBlock.INDUCTION_CARD == null) {
      return;
    }

    BiConsumer<ItemLike, String> registrar =
        (provider, group) -> Upgrades.add(AFItemAndBlock.INDUCTION_CARD, provider, 1, group);

    if (AEA.AE2) {
      AE2Integration.forEachMirrorProvider(registrar);
    }
    if (AEA.EAE) {
      EAEIntegration.forEachMirrorProvider(registrar);
    }
    if (AEA.AAE) {
      AAEIntegration.forEachMirrorProvider(registrar);
    }
  }

  public static void notifyBlockUpdate(Object logic, BlockPos pos, BlockPos fromPos) {
    if (logic instanceof INeighborListener listener) {
      AFUtil.notifyNeighbor(listener, pos, fromPos);
    }
  }
}
