package com.ref.aea.integration.aae.mirror;

import appeng.api.inventories.InternalInventory;
import appeng.api.networking.IGridNode;
import appeng.api.networking.IManagedGridNode;
import appeng.api.parts.IPart;
import appeng.api.parts.IPartHost;
import appeng.util.inv.AppEngInternalInventory;
import appeng.util.inv.filter.AEItemFilters;
import com.ref.aea.api.mirror.IMirror;
import com.ref.aea.api.mirror.IMirrorPatternService;
import com.ref.aea.api.mixin.ae.crafting.mirror.IMixinPatternProviderLogic;
import com.ref.aea.api.pos.SidedGlobalPos;
import java.util.*;
import javax.annotation.Nullable;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.server.ServerLifecycleHooks;
import net.pedroksl.advanced_ae.common.logic.AdvPatternProviderLogic;
import net.pedroksl.advanced_ae.common.logic.AdvPatternProviderLogicHost;
import org.jetbrains.annotations.NotNull;

public class MirrorAdvPatternProviderLogic extends AdvPatternProviderLogic
    implements IMirror<AdvPatternProviderLogic> {

  @Nullable private SidedGlobalPos sourcePos;
  @Nullable private InternalInventory activePatternInv;

  private final AdvPatternProviderLogicHost mirrorHost;
  private final Class<? extends AdvPatternProviderLogicHost> targetPartClass;
  private final Class<? extends AdvPatternProviderLogicHost> targetBeClass;

  public MirrorAdvPatternProviderLogic(
      IManagedGridNode mainNode,
      AdvPatternProviderLogicHost host,
      int patternInventorySize,
      Class<? extends AdvPatternProviderLogicHost> targetPartClass,
      Class<? extends AdvPatternProviderLogicHost> targetBeClass) {
    super(mainNode, host, patternInventorySize);
    this.mirrorHost = host;
    this.targetPartClass = targetPartClass;
    this.targetBeClass = targetBeClass;

    ((AppEngInternalInventory) super.getPatternInv()).setFilter(AEItemFilters.EXTRACT_ONLY);
    mainNode.addService(IMirror.class, this);
  }

  private void onSourceChanged() {
    IMixinPatternProviderLogic thisMixin = (IMixinPatternProviderLogic) this;
    IGridNode node = thisMixin.AEA$getMainNode().getNode();

    if (node != null) {
      node.getGrid()
          .getService(IMirrorPatternService.class)
          .updateMirrorPosition(node, this.sourcePos);
    }
    this.updateSource(null);
    super.saveChanges();
  }

  @Override
  public void addSidedGlobalPos(@NotNull SidedGlobalPos pos) {
    this.sourcePos = pos;
    this.onSourceChanged();
  }

  @Override
  public void clearSidedGlobalPos() {
    this.sourcePos = null;
    this.onSourceChanged();
  }

  @Override
  public Optional<SidedGlobalPos> getFirstSidedGlobalPos() {
    return Optional.ofNullable(sourcePos);
  }

  @Override
  public Optional<AdvPatternProviderLogic> getSource() {
    if (sourcePos == null || this.mirrorHost.getBlockEntity() == null || this.isClientSide()) {
      return Optional.empty();
    }

    MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
    if (server == null || !server.isRunning()) return Optional.empty();

    ServerLevel level = server.getLevel(sourcePos.globalPos().dimension());
    if (level == null || !level.isLoaded(sourcePos.globalPos().pos())) return Optional.empty();

    BlockEntity be = level.getBlockEntity(sourcePos.globalPos().pos());
    AdvPatternProviderLogic sourceLogic = null;

    if (be instanceof IPartHost iPartHost) {
      IPart part = iPartHost.getPart(sourcePos.direction().orElse(null));
      if (part != null && targetPartClass == part.getClass()) {
        sourceLogic = ((AdvPatternProviderLogicHost) part).getLogic();
      }
    }

    if (sourceLogic == null && be != null && targetBeClass == be.getClass()) {
      sourceLogic = ((AdvPatternProviderLogicHost) be).getLogic();
    }

    if (sourceLogic == null || sourceLogic instanceof IMirror) {
      return Optional.empty();
    }

    return Optional.of(sourceLogic);
  }

  @Override
  public void updateSource(IGridNode node) {
    if (node != null) {
      Object owner = node.getOwner();
      if (owner.getClass() == targetPartClass || owner.getClass() == targetBeClass) {
        syncFromSource(((AdvPatternProviderLogicHost) owner).getLogic());
        return;
      }
    }
    this.getSource().ifPresentOrElse(this::syncFromSource, this::clearLocalCache);
  }

  @Override
  public void writeToNBT(CompoundTag tag) {
    super.writeToNBT(tag);
    this.writeSourcePos(tag);
  }

  @Override
  public void readFromNBT(CompoundTag tag) {
    super.readFromNBT(tag);
    this.readSourcePos(tag);
  }

  @Override
  public void exportSettings(CompoundTag output) {
    this.writeSourcePos(output);
  }

  @Override
  public void importSettings(CompoundTag input, @Nullable Player player) {
    readSourcePos(input);
  }

  private void writeSourcePos(CompoundTag tag) {
    if (this.sourcePos != null) {
      this.sourcePos.toNbt(tag);
    }
  }

  private void readSourcePos(CompoundTag tag) {
    this.sourcePos = SidedGlobalPos.fromNbt(tag).orElse(null);
  }

  @Override
  public InternalInventory getPatternInv() {
    if (this.activePatternInv != null) {
      return this.activePatternInv;
    }
    return this.getSource()
        .map(AdvPatternProviderLogic::getPatternInv)
        .orElse(super.getPatternInv());
  }

  public void syncFromSource(AdvPatternProviderLogic source) {
    if (this.mirrorHost.getBlockEntity() == null
        || this.mirrorHost.getBlockEntity().getLevel() == null) {
      return;
    }
    this.activePatternInv = source.getPatternInv();
    try {
      this.updatePatterns();
    } finally {
      this.activePatternInv = null;
    }
  }

  private void clearLocalCache() {
    this.activePatternInv = super.getPatternInv();
    try {
      this.updatePatterns();
    } finally {
      this.activePatternInv = null;
    }
  }

  @Override
  public void onChangeInventory(InternalInventory inv, int slot) {}
}
