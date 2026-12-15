package com.vomiter.tfclc.mixin.worldgen.remap;

import com.vomiter.tfclc.worldgen.remapper.LostCitiesPlantRemapper;
import com.vomiter.tfclc.worldgen.remapper.wood.LostCitiesWoodRemapper;
import mcjty.lostcities.worldgen.LostCityTerrainFeature;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = LostCityTerrainFeature.class, remap = false)
public abstract class LostCityTerrainFeature_TFCParkFoliageMixin {

    @ModifyVariable(
            method = "handleTodo",
            at = @At("HEAD"),
            argsOnly = true,
            ordinal = 0
    )
    private BlockState tfclc$replaceParkSaplingsAndFlowers(BlockState original) {
        if (original == null) {
            return null;
        }

        BlockState wood = LostCitiesWoodRemapper.remapVanillaWood(original);
        if (wood != null) return wood;

        BlockState plant = LostCitiesPlantRemapper.remapVanillaPlant(original);
        return plant == null ? original : plant.getBlock().withPropertiesOf(original);
    }
}
