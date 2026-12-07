package com.ref.aea.integration.pccard;

import appeng.api.upgrades.Upgrades;
import com.ref.aea.AEA;
import com.ref.aea.integration.aae.AAEIntegration;
import com.ref.aea.integration.ae2.AE2Integration;
import com.ref.aea.integration.eae.EAEIntegration;
import java.lang.reflect.Method;
import java.util.function.BiConsumer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraftforge.registries.ForgeRegistries;

public class PCCardIntegration {
  private static final ResourceLocation PROGRAMMED_CIRCUIT_CARD_ID =
      ResourceLocation.fromNamespaceAndPath("pccard", "card_programmed_circuit");

  public static void initUpgrades() {
    BiConsumer<ItemLike, String> registrar = createRegistrar();
    if (registrar == null) {
      return;
    }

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

  private static BiConsumer<ItemLike, String> createRegistrar() {
    try {
      Class<?> registrationClass =
          Class.forName("yuuki1293.pccard.api.PatternProviderRegistration");
      Method registerMethod = registrationClass.getMethod("register", ItemLike.class);
      return (provider, group) -> {
        try {
          registerMethod.invoke(null, provider);
        } catch (Exception e) {
          AEA.LOGGER.warn("Failed to register mirror provider with PCCard API", e);
        }
      };
    } catch (ClassNotFoundException | NoSuchMethodException ignored) {
      // Fallback for older PCCard versions without PatternProviderRegistration API
    }

    Item cardItem = ForgeRegistries.ITEMS.getValue(PROGRAMMED_CIRCUIT_CARD_ID);
    if (cardItem == null || cardItem == Items.AIR) {
      return null;
    }
    return (provider, group) -> Upgrades.add(cardItem, provider, 1, group);
  }
}
