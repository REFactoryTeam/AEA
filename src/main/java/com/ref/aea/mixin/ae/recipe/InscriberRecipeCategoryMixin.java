package com.ref.aea.mixin.ae.recipe;

import appeng.recipes.handlers.InscriberProcessType;
import appeng.recipes.handlers.InscriberRecipe;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "appeng.integration.modules.jei.InscriberRecipeCategory", remap = false)
public abstract class InscriberRecipeCategoryMixin {
  @Unique private final ThreadLocal<RecipeIngredientRole> aea$topBottomRole = new ThreadLocal<>();

  @Inject(
      method =
          "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lappeng/recipes/handlers/InscriberRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
      at = @At("HEAD"))
  private void aea$captureTopBottomRole(
      IRecipeLayoutBuilder builder, InscriberRecipe recipe, IFocusGroup focuses, CallbackInfo ci) {
    this.aea$topBottomRole.set(
        recipe.getProcessType() == InscriberProcessType.INSCRIBE
            ? RecipeIngredientRole.CATALYST
            : RecipeIngredientRole.INPUT);
  }

  @Inject(
      method =
          "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lappeng/recipes/handlers/InscriberRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
      at = @At("RETURN"))
  private void aea$clearTopBottomRole(
      IRecipeLayoutBuilder builder, InscriberRecipe recipe, IFocusGroup focuses, CallbackInfo ci) {
    this.aea$topBottomRole.remove();
  }

  @ModifyArg(
      method =
          "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lappeng/recipes/handlers/InscriberRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;addSlot(Lmezz/jei/api/recipe/RecipeIngredientRole;II)Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;",
              ordinal = 0),
      index = 0)
  private RecipeIngredientRole aea$modifyTopRole(RecipeIngredientRole role) {
    RecipeIngredientRole override = this.aea$topBottomRole.get();
    return override != null ? override : role;
  }

  @ModifyArg(
      method =
          "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lappeng/recipes/handlers/InscriberRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;addSlot(Lmezz/jei/api/recipe/RecipeIngredientRole;II)Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;",
              ordinal = 2),
      index = 0)
  private RecipeIngredientRole aea$modifyBottomRole(RecipeIngredientRole role) {
    RecipeIngredientRole override = this.aea$topBottomRole.get();
    return override != null ? override : role;
  }

  @ModifyArg(
      method =
          "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lappeng/recipes/handlers/InscriberRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;setSlotName(Ljava/lang/String;)Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;",
              ordinal = 1),
      index = 0)
  private String aea$modifyMiddleSlotName(String name) {
    return "middle";
  }

  @ModifyArg(
      method =
          "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lappeng/recipes/handlers/InscriberRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
      at =
          @At(
              value = "INVOKE",
              target =
                  "Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;setSlotName(Ljava/lang/String;)Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;",
              ordinal = 2),
      index = 0)
  private String aea$modifyBottomSlotName(String name) {
    return "bottom";
  }
}
