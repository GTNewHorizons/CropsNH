package com.gtnewhorizon.cropsnh.api;

import java.util.List;

import net.minecraft.item.ItemStack;
import net.minecraftforge.fluids.FluidStack;

import com.ruling_0.materiallib.api.Material;
import com.ruling_0.materiallib.api.MaterialLibAPI;

import gregtech.api.enums.GTValues;
import gregtech.api.enums.materials.FluidShapes;
import gregtech.api.enums.materials.Shapes;
import gregtech.api.material.MaterialUtils;
import gregtech.api.util.GTRecipeBuilder;

public class CropOreDuplicationRecipe {

    /** The material of the ore to allow the duplication of. */
    public final ItemStack input;
    public final ItemStack output;
    /** Additional items used as inputs for the conversion. */
    public final FluidStack additionalFluid;

    public CropOreDuplicationRecipe(Material ore) {
        this(ore, null, 0);
    }

    public CropOreDuplicationRecipe(Material ore, Material additionalFluid) {
        this(ore, additionalFluid, 144);
    }

    public CropOreDuplicationRecipe(Material ore, Material additionalFluid, int amount) {
        if (ore == null) {
            throw new IllegalArgumentException("mat is null");
        }
        if (!ore.hasShape(Shapes.crushed)) {
            throw new IllegalArgumentException("mat doesn't have a crushed ore form.");
        }
        this.input = MaterialLibAPI.getStack(ore, Shapes.crushed, 1);
        if (!ore.hasShape(Shapes.crushedPurified)) {
            throw new IllegalArgumentException("mat doesn't have a purified crushed ore form.");
        }
        this.output = MaterialLibAPI.getStack(ore, Shapes.crushedPurified, 4);
        FluidStack _additionalFluid = null;
        if (additionalFluid != null && amount > 0) {
            _additionalFluid = MaterialLibAPI.findFluidStack(additionalFluid, FluidShapes.fluidMolten, (int) amount);
            if (_additionalFluid == null) {
                _additionalFluid = MaterialLibAPI.findFluidStack(additionalFluid, FluidShapes.fluidGt, (int) amount);
                if (_additionalFluid == null) {
                    _additionalFluid = MaterialLibAPI
                        .findFluidStack(additionalFluid, FluidShapes.fluidGt, (int) amount);
                    if (_additionalFluid == null) {
                        throw new IllegalArgumentException("Additional fluid material doesn't have a fluid.");
                    }
                }
            }
        } else {
            List<Material> byProducts = MaterialUtils.oreByProducts(ore);
            if (!byProducts.isEmpty()) {
                _additionalFluid = MaterialLibAPI
                    .findFluidStack(byProducts.get(0), FluidShapes.fluidMolten, (int) amount);
            }
        }
        this.additionalFluid = _additionalFluid;
    }

    public GTRecipeBuilder getBuilder(ItemStack leafStack) {
        GTRecipeBuilder builder = GTValues.RA.stdBuilder()
            .itemInputs(leafStack, this.input);
        if (this.output != null) builder.itemOutputs(this.output);
        if (this.additionalFluid != null) builder.fluidOutputs(this.additionalFluid);
        return builder;
    }
}
