package com.ref.aea.mixin.ae.crafting.color;

import appeng.api.networking.IGrid;
import appeng.api.networking.crafting.CalculationStrategy;
import appeng.api.networking.crafting.ICraftingSimulationRequester;
import appeng.api.stacks.GenericStack;
import appeng.crafting.CraftingCalculation;
import appeng.me.service.CraftingService;
import appeng.me.service.helpers.NetworkCraftingProviders;
import com.ref.aea.api.mixin.ae.crafting.color.CraftingPlanCompressedRing;
import com.ref.aea.api.mixin.ae.crafting.color.IMixinCraftingService;
import com.ref.aea.config.AEAServerConfig;
import com.ref.aea.core.color.AEACraftingCalculation;
import com.ref.aea.core.color.AEANetworkCraftingProviders;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = CraftingService.class, remap = false)
public class CraftingServiceMixin implements IMixinCraftingService {

  @Shadow @Final private NetworkCraftingProviders craftingProviders;

  @Override
  @Nullable
  public CraftingPlanCompressedRing AEA$getCompressedRing(int color) {
    return ((AEANetworkCraftingProviders) this.craftingProviders)
        .getOrCalculateCompressedRing(color);
  }

  @Redirect(
      method = "<init>",
      at = @At(value = "NEW", target = "()Lappeng/me/service/helpers/NetworkCraftingProviders;"))
  private NetworkCraftingProviders redirectCraftingProviders() {
    return new AEANetworkCraftingProviders();
  }

  @Redirect(
      method = "beginCraftingCalculation",
      at =
          @At(
              value = "NEW",
              target =
                  "(Lnet/minecraft/world/level/Level;Lappeng/api/networking/IGrid;Lappeng/api/networking/crafting/ICraftingSimulationRequester;Lappeng/api/stacks/GenericStack;Lappeng/api/networking/crafting/CalculationStrategy;)Lappeng/crafting/CraftingCalculation;"))
  private CraftingCalculation redirectCraftingCalculation(
      Level level,
      IGrid grid,
      ICraftingSimulationRequester simRequester,
      GenericStack output,
      CalculationStrategy strategy) {
    if (AEAServerConfig.color) {
      return new AEACraftingCalculation(level, grid, simRequester, output, strategy);
    }
    return new CraftingCalculation(level, grid, simRequester, output, strategy);
  }
}
