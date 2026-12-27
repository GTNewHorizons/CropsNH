package com.gtnewhorizon.cropsnh.loaders.gtrecipes;

import static bartworks.API.recipe.BartWorksRecipeMaps.bacterialVatRecipes;
import static gregtech.api.recipe.RecipeEnvironment.CLEANROOM;
import static gregtech.api.recipe.RecipeMaps.alloySmelterRecipes;
import static gregtech.api.recipe.RecipeMaps.assemblerRecipes;
import static gregtech.api.recipe.RecipeMaps.autoclaveRecipes;
import static gregtech.api.recipe.RecipeMaps.brewingRecipes;
import static gregtech.api.recipe.RecipeMaps.centrifugeRecipes;
import static gregtech.api.recipe.RecipeMaps.chemicalBathRecipes;
import static gregtech.api.recipe.RecipeMaps.chemicalReactorRecipes;
import static gregtech.api.recipe.RecipeMaps.compressorRecipes;
import static gregtech.api.recipe.RecipeMaps.distillationTowerRecipes;
import static gregtech.api.recipe.RecipeMaps.extractorRecipes;
import static gregtech.api.recipe.RecipeMaps.fluidExtractionRecipes;
import static gregtech.api.recipe.RecipeMaps.hammerRecipes;
import static gregtech.api.recipe.RecipeMaps.maceratorRecipes;
import static gregtech.api.recipe.RecipeMaps.multiblockChemicalReactorRecipes;
import static gregtech.api.recipe.RecipeMaps.quantumForceTransformerRecipes;
import static gregtech.api.util.GTRecipeBuilder.INGOTS;
import static gregtech.api.util.GTRecipeBuilder.SECONDS;
import static gregtech.api.util.GTRecipeBuilder.STACKS;
import static gregtech.api.util.GTRecipeBuilder.TICKS;
import static gregtech.api.util.GTRecipeConstants.COIL_HEAT;
import static gregtech.api.util.GTRecipeConstants.GLASS;
import static gregtech.api.util.GTRecipeConstants.QFT_CATALYST;
import static gregtech.api.util.GTRecipeConstants.QFT_FOCUS_TIER;
import static gregtech.api.util.GTRecipeConstants.UniversalChemical;
import static gregtech.common.items.ItemComb.Voltage;
import static net.minecraftforge.fluids.FluidRegistry.getFluidStack;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.fluids.FluidRegistry;
import net.minecraftforge.fluids.FluidStack;

import com.gtnewhorizon.cropsnh.api.CropsNHItemList;
import com.gtnewhorizon.cropsnh.api.IMaterialLeafVariant;
import com.gtnewhorizon.cropsnh.handler.CropsNHFurnaceFuelHandler;
import com.gtnewhorizon.cropsnh.items.produce.ItemMaterialLeaf;
import com.gtnewhorizon.cropsnh.loaders.MaterialLeafLoader;
import com.gtnewhorizon.cropsnh.utility.CropsNHUtils;
import com.gtnewhorizon.cropsnh.utility.ModUtils;
import com.ruling_0.materiallib.api.Material;
import com.ruling_0.materiallib.api.MaterialLibAPI;
import com.ruling_0.materiallib.api.Shape;

import bartworks.API.enums.BioCultureEnum;
import bartworks.common.loaders.BioCultureLoader;
import cpw.mods.fml.common.registry.GameRegistry;
import gregtech.api.enums.GTValues;
import gregtech.api.enums.ItemList;
import gregtech.api.enums.TierEU;
import gregtech.api.enums.materials.FluidShapes;
import gregtech.api.enums.materials.Materials;
import gregtech.api.enums.materials.Shapes;
import gregtech.api.enums.materials.TEBlockShapes;
import gregtech.api.interfaces.IRecipeMap;
import gregtech.api.material.MaterialUtils;
import gregtech.api.objects.OreDictItemStack;
import gregtech.api.objects.SubstituteFluidStack;
import gregtech.api.recipe.RecipeMaps;
import gregtech.api.util.GTModHandler;
import gregtech.api.util.GTRecipeBuilder;
import gregtech.api.util.GTRecipeConstants;
import gregtech.api.util.GTUtility;
import gregtech.common.items.CombType;
import gregtech.common.items.DropType;
import gregtech.loaders.misc.GTBees;
import gtPlusPlus.xmod.gregtech.api.enums.GregtechItemList;
import gtPlusPlus.xmod.thermalfoundation.fluid.TFFluids;
import gtnhlanth.api.recipe.LanthanidesRecipeMaps;
import it.unimi.dsi.fastutil.ints.IntObjectImmutablePair;
import it.unimi.dsi.fastutil.ints.IntObjectPair;

public abstract class CropRecipes extends BaseGTRecipeLoader {

    private static final int PURIFIED_RECIPE_CIRCUIT = 1;
    private static final int IMPURE_DUST_RECIPE_CIRCUIT = 2;
    private static final int SECONDARY_PURIFIED_RECIPE_CIRCUIT = 3;
    private static final int SECONDARY_IMPURE_DUST_RECIPE_CIRCUIT = 4;
    public static final int DEFAULT_ORE_DUPLICATION_ORE_AMOUNT = 4;
    public static final int DEFAULT_ORE_CONVERSION_LEAF_AMOUNT = 4;
    /** for explicitly telling the game to not add a fluid byproduct. */
    public static final FluidStack NO_FLUID = new FluidStack(FluidRegistry.WATER, 0);

    public enum TierAcid {

        regWater("water"),
        distilWater("distilled water"),
        /** Sulfuric Acid **/
        t1("Sulfuric Acid"),
        /** Hydrochloric Acid **/
        t2("Hydrochloric Acid"),
        /** Formic Acid **/
        t3("Formic Acid"),
        /** Hydrofluoric Acid **/
        t4("Hydrofluoric Acid"),
        /** Nitric Acid **/
        t5("Nitric Acid"),
        /** Phthalic Acid **/
        t6("Phthalic Acid");

        /**
         * @param unused name exists to make IDEA give propper doc
         */
        TierAcid(String unused) {}

        private FluidStack fluid = null;
        private NBTTagCompound tag = null;

        public void set(FluidStack fluid) {
            if (fluid == null || fluid.getFluid() == null) {
                throw new IllegalArgumentException("fluid stack is null or fluid is null.");
            }
            if (this.fluid != null) {
                throw new IllegalStateException("Tired acid fluid is already set.");
            }
            this.fluid = fluid;
        }

        public FluidStack get() {
            if (this.fluid == null) {
                throw new IllegalStateException("Fluid hasn't been set yet");
            }
            return this.fluid.copy();
        }

        public FluidStack get(int amount) {
            FluidStack out = this.get();
            out.amount = amount;
            return out;
        }
    }

    public static void postInit() {
        TierAcid.distilWater.set(GTModHandler.getDistilledWater(250L));
        TierAcid.regWater.set(new FluidStack(FluidRegistry.WATER, 1000));
        // load tier acid enum
        TierAcid.t1.set(MaterialLibAPI.findFluidStack(Materials.SulfuricAcid, FluidShapes.fluidGt, 384));
        TierAcid.t2
            .set(MaterialLibAPI.findFluidStack(Materials.HydrochloricAcid, FluidShapes.fluidGt, (int) (384 * 2)));
        TierAcid.t3.set(liquid(Materials.FormicAcid, 384 * 3));
        TierAcid.t4
            .set(MaterialLibAPI.findFluidStack(Materials.HydrofluoricAcid, FluidShapes.fluidGt, (int) (384 * 4)));
        TierAcid.t5.set(MaterialLibAPI.findFluidStack(Materials.NitricAcid, FluidShapes.fluidGt, (int) (384 * 5)));
        // amount is same as tier 5 on purpose
        TierAcid.t6.set(MaterialLibAPI.findFluidStack(Materials.PhthalicAcid, FluidShapes.fluidGt, (int) (384 * 5)));
        // load them recipes
        addOreConversionRecipes();
        addOreMultiplicationRecipes();
        addPlantBallRecipes();
        addCopponRecipes();
        addCanolaRecipes();
        addMagicEssenceRecipes();
        addMicadiaRecipes();
        addMilkWartRecipes();
        addOilBerryRecipes();
        addTineRecipes();
        addUUABerryRecipes();
        addUUMBerryRecipes();
        addSaltyRootRecipes();
        addGlowingCoralRecipes();
        addNetherBerryBrewingRecipes();
        addSpaceFlowerRecipes();
        addSugarBeetRecipes();
        addGoldfishRecipes();
        addHempStemRecipes();
        addGaiaWartRecipes();
        addHopsRecipes();
        addCoffeeRecipes();
        addThiosulfineRecipes();
        addIndigoBlossomRecipes();
    }

    private static void addIndigoBlossomRecipes() {
        // extraction to indigo dye item
        recipe(2, 15, 0).itemInputs(CropsNHItemList.indigoBlossom.get(1))
            .itemOutputs(ItemList.Dye_Indigo.get(1))
            .addTo(extractorRecipes);
        // extraction to indigo dye fluid
        recipe(4, 6, 40).itemInputs(CropsNHItemList.indigoBlossom.get(1))
            .fluidOutputs(getFluidStack("indigo", 1 * INGOTS))
            .addTo(fluidExtractionRecipes);
    }

    private static void addThiosulfineRecipes() {

        addResidueConversionRecipe(
            hvRecipe(Voltage.HV.getSimpleTime()),
            CropsNHItemList.galvaniaLeaf.get(4),
            CropsNHItemList.thiosulfineFlower.get(1),
            CropsNHItemList.sulfurDopedGalvaniaResidue.get(1),
            TierAcid.t1.get(),
            Materials.Sphalerite,
            Materials.Gallium,
            new int[] { 25_00, 25_00 },
            // acts as an incentive to setup salty root
            TierAcid.t2.get());

        addResidueConversionRecipe(
            mvRecipe(Voltage.MV.getSimpleTime()),
            CropsNHItemList.plumbiliaLeaf.get(4),
            CropsNHItemList.thiosulfineFlower.get(1),
            CropsNHItemList.sulfurDopedPlumbiliaResidue.get(1),
            TierAcid.t1.get(),
            Materials.Galena,
            Materials.Silver,
            new int[] { 100_00, 25_00 },
            // acts as an incentive to setup salty root
            TierAcid.t2.get());

    }

    private static void addResidueConversionRecipe(GTRecipeBuilder builder, ItemStack mainLeaf, ItemStack extraLeaf,
        ItemStack residue, FluidStack chemBathAcid, Material mainMaterial, Material sideMaterial, int[] outputChances,
        FluidStack digesterAcid) {
        // leaves to residue
        builder.copy()
            .itemInputs(mainLeaf.copy(), extraLeaf.copy())
            .itemOutputs(residue.copy())
            .addTo(alloySmelterRecipes);

        // residue to ore
        GTRecipeBuilder chembathBuilder = builder.copy()
            .itemInputs(residue.copy())
            .fluidInputs(chemBathAcid.copy());

        ItemStack chembathSideMaterialDrop = MaterialLibAPI.getStack(sideMaterial, Shapes.dust, 1);

        // residue to purified ore
        chembathBuilder.copy()
            .circuit(PURIFIED_RECIPE_CIRCUIT)
            .itemOutputs(MaterialLibAPI.getStack(mainMaterial, Shapes.crushedPurified, 1), chembathSideMaterialDrop)
            .outputChances(outputChances)
            .addTo(chemicalBathRecipes);

        // residue to impure dust
        chembathBuilder.copy()
            .circuit(IMPURE_DUST_RECIPE_CIRCUIT)
            .itemOutputs(MaterialLibAPI.getStack(mainMaterial, Shapes.dustImpure, 1), chembathSideMaterialDrop)
            .outputChances(outputChances)
            .addTo(chemicalBathRecipes);

        // digester recipes
        GTRecipeBuilder digesterBuilder = builder.copy()
            .fluidInputs(digesterAcid.copy())
            .itemInputs(extraLeaf.copy(), mainLeaf.copy())
            .fluidOutputs(MaterialLibAPI.findFluidStack(sideMaterial, FluidShapes.fluidMolten, (int) (1 * INGOTS)))
            .metadata(COIL_HEAT, 800);

        digesterBuilder.copy()
            .circuit(PURIFIED_RECIPE_CIRCUIT)
            .itemOutputs(MaterialLibAPI.getStack(mainMaterial, Shapes.crushedPurified, 1))
            .addTo(LanthanidesRecipeMaps.digesterRecipes);

        digesterBuilder.copy()
            .circuit(IMPURE_DUST_RECIPE_CIRCUIT)
            .itemOutputs(MaterialLibAPI.getStack(mainMaterial, Shapes.dustImpure, 1))
            .addTo(LanthanidesRecipeMaps.digesterRecipes);

    }

    private static void addCoffeeRecipes() {
        GTModHandler.addShapelessCraftingRecipe(
            MaterialLibAPI.getStack(Materials.Coffee, Shapes.dust, 1),
            new Object[] { "craftingToolMortar", "cropCoffee" });
    }

    private static void addHopsRecipes() {
        recipe(4, 6, 40).itemInputs(CropsNHItemList.hops.get(1L))
            .fluidInputs(getFluidStack("potion.wheatyjuice", 750))
            .fluidOutputs(getFluidStack("potion.wheatyhopsjuice", 750))
            .addTo(brewingRecipes);

        recipe(4, 6, 40).itemInputs(CropsNHItemList.hops.get(1L))
            .fluidInputs(new SubstituteFluidStack(TierAcid.regWater.get(750), TierAcid.distilWater.get(750)))
            .fluidOutputs(getFluidStack("potion.hopsjuice", 750))
            .addTo(brewingRecipes);

        lvRecipe(30, 0)
            .itemInputs(
                new ItemStack(Items.sugar, 4),
                CropsNHItemList.hops.get(16L),
                MaterialLibAPI.getStack(Materials.Wheat, Shapes.dust, 8))
            .special(BioCultureEnum.getPetriDish(BioCultureLoader.BeerYeast))
            .fluidInputs(new SubstituteFluidStack(TierAcid.regWater.get(100), TierAcid.distilWater.get(100)))
            .fluidOutputs(FluidRegistry.getFluidStack("potion.beer", 5))
            .metadata(GLASS, 3)
            .addTo(bacterialVatRecipes);

        GTValues.RA.stdBuilder()
            .itemInputs(CropsNHItemList.hops.get(32L), MaterialLibAPI.getStack(Materials.Wheat, Shapes.dust, 16))
            .special(BioCultureEnum.getPetriDish(BioCultureLoader.BeerYeast))
            .fluidInputs(new SubstituteFluidStack(TierAcid.regWater.get(100), TierAcid.distilWater.get(100)))
            .fluidOutputs(FluidRegistry.getFluidStack("potion.darkbeer", 10))
            .metadata(GLASS, 3)
            .duration(30 * SECONDS)
            .eut(TierEU.RECIPE_LV)
            .addTo(bacterialVatRecipes);

    }

    private static void addGaiaWartRecipes() {
        recipe(5, 14, 40).itemInputs(CropsNHItemList.gaiaWart.get(1))
            .circuit(1)
            .fluidOutputs(MaterialLibAPI.findFluidStack(Materials.Methane, FluidShapes.fluidGt, 36))
            .addTo(centrifugeRecipes);
    }

    private static void addPlantBallRecipes() {
        GTRecipeBuilder baseMossRecipe = lvRecipe(3, 25);
        for (IMaterialLeafVariant variant : ItemMaterialLeaf.getRegisteredVariants()) {
            ItemStack input = variant.get()
                .copy();
            input.stackSize = 4;
            // TODO: REPLACE PLANT BALL WITH WHAT EVER ENDS UP REPLACING IT DOWN THE LINE
            lvRecipe(3, 25).itemInputs(input)
                .itemOutputs(ItemList.IC2_PlantballCompressed.get(1L))
                .addTo(compressorRecipes);
        }

        if (ModUtils.BiomesOPlenty.isModLoaded()) {
            lvRecipe(3, 25).itemInputs(CropsNHUtils.getModItem(ModUtils.BiomesOPlenty, "treeMoss", 4, 0))
                .itemOutputs(ItemList.IC2_Plantball.get(1L))
                .duration(15 * SECONDS)
                .eut(2)
                .addTo(compressorRecipes);
        }
    }

    private static void addOreMultiplicationRecipes() {
        createOreDuplicationRecipe(MaterialLeafLoader.bauxiaLeaf, Materials.Aluminium);
        createOreDuplicationRecipe(MaterialLeafLoader.bauxiaLeaf, Materials.Bauxite);

        createOreDuplicationRecipe(MaterialLeafLoader.copponFiber, Materials.Copper);
        createOreDuplicationRecipe(MaterialLeafLoader.copponFiber, Materials.Tetrahedrite);
        createOreDuplicationRecipe(MaterialLeafLoader.copponFiber, Materials.Chalcopyrite);
        createOreDuplicationRecipe(MaterialLeafLoader.copponFiber, Materials.Malachite);
        createOreDuplicationRecipe(MaterialLeafLoader.copponFiber, Materials.Pyrite);
        createOreDuplicationRecipe(MaterialLeafLoader.copponFiber, Materials.Stibnite);

        createOreDuplicationRecipe(MaterialLeafLoader.tineTwig, Materials.Tin);
        createOreDuplicationRecipe(MaterialLeafLoader.tineTwig, Materials.Cassiterite);
        createOreDuplicationRecipe(MaterialLeafLoader.tineTwig, Materials.CassiteriteSand);

        createOreDuplicationRecipe(MaterialLeafLoader.plumbiliaLeaf, Materials.Lead);
        createOreDuplicationRecipe(MaterialLeafLoader.plumbiliaLeaf, Materials.Galena);

        createOreDuplicationRecipe(MaterialLeafLoader.diareed, Materials.Diamond);
        createOreDuplicationRecipe(MaterialLeafLoader.diareed, Materials.Graphite);
        createOreDuplicationRecipe(MaterialLeafLoader.diareed, Materials.Coal);
        createOreDuplicationRecipe(MaterialLeafLoader.diareed, Materials.Lignite);

        createOreDuplicationRecipe(MaterialLeafLoader.ferrofernLeaf, Materials.Iron);
        createOreDuplicationRecipe(MaterialLeafLoader.ferrofernLeaf, Materials.Magnetite);
        createOreDuplicationRecipe(MaterialLeafLoader.ferrofernLeaf, Materials.BrownLimonite);
        createOreDuplicationRecipe(MaterialLeafLoader.ferrofernLeaf, Materials.YellowLimonite);
        createOreDuplicationRecipe(MaterialLeafLoader.ferrofernLeaf, Materials.VanadiumMagnetite);
        createOreDuplicationRecipe(MaterialLeafLoader.ferrofernLeaf, Materials.BandedIron);
        createOreDuplicationRecipe(MaterialLeafLoader.ferrofernLeaf, Materials.Pyrite);
        createOreDuplicationRecipe(MaterialLeafLoader.ferrofernLeaf, Materials.MeteoricIron);
        // disabling fluids on those 2, only granite needs it but molten basalt would probably be in the same boat
        // as molten granite which usually requires molten lava to make.
        createOreDuplicationRecipe(MaterialLeafLoader.ferrofernLeaf, Materials.BasalticMineralSand, NO_FLUID);
        createOreDuplicationRecipe(MaterialLeafLoader.ferrofernLeaf, Materials.GraniticMineralSand, NO_FLUID);

        // quadrupling leaf amount to account for salty root's higher than usual harvest multiplier of 4.
        createOreDuplicationRecipe(MaterialLeafLoader.saltyRoot.get(4), Materials.Salt);
        createOreDuplicationRecipe(MaterialLeafLoader.saltyRoot.get(4), Materials.RockSalt);
        createOreDuplicationRecipe(MaterialLeafLoader.saltyRoot.get(4), Materials.Saltpeter);
        createOreDuplicationRecipe(MaterialLeafLoader.saltyRoot.get(4), Materials.Spodumene);
        createOreDuplicationRecipe(MaterialLeafLoader.saltyRoot.get(4), Materials.Lepidolite);
        createOreDuplicationRecipe(MaterialLeafLoader.saltyRoot.get(4), Materials.Barite);
        createOreDuplicationRecipe(MaterialLeafLoader.saltyRoot.get(4), Materials.Borax);

        createOreDuplicationRecipe(MaterialLeafLoader.nickelbackLeaf, Materials.Nickel);
        createOreDuplicationRecipe(MaterialLeafLoader.nickelbackLeaf, Materials.Garnierite);
        createOreDuplicationRecipe(MaterialLeafLoader.nickelbackLeaf, Materials.Pentlandite);
        createOreDuplicationRecipe(MaterialLeafLoader.nickelbackLeaf, Materials.Cobaltite);
        createOreDuplicationRecipe(MaterialLeafLoader.nickelbackLeaf, Materials.Wulfenite);
        createOreDuplicationRecipe(MaterialLeafLoader.nickelbackLeaf, Materials.Powellite);

        createOreDuplicationRecipe(MaterialLeafLoader.galvaniaLeaf, Materials.Zinc);
        createOreDuplicationRecipe(MaterialLeafLoader.galvaniaLeaf, Materials.Sphalerite);
        createOreDuplicationRecipe(MaterialLeafLoader.galvaniaLeaf, Materials.Sulfur);

        createOreDuplicationRecipe(MaterialLeafLoader.argentiaLeaf, Materials.Silver);
        createOreDuplicationRecipe(MaterialLeafLoader.argentiaLeaf, Materials.Galena);

        createOreDuplicationRecipe(MaterialLeafLoader.auroniaLeaf, Materials.Gold);
        createOreDuplicationRecipe(MaterialLeafLoader.auroniaLeaf, Materials.Magnetite);

        createOreDuplicationRecipe(MaterialLeafLoader.micadiaFlower, Materials.Mica);

        createOreDuplicationRecipe(MaterialLeafLoader.pyrolusiumLeaf, Materials.Manganese);
        createOreDuplicationRecipe(MaterialLeafLoader.pyrolusiumLeaf, Materials.Grossular);
        createOreDuplicationRecipe(MaterialLeafLoader.pyrolusiumLeaf, Materials.Spessartine);
        createOreDuplicationRecipe(MaterialLeafLoader.pyrolusiumLeaf, Materials.Pyrolusite);
        createOreDuplicationRecipe(MaterialLeafLoader.pyrolusiumLeaf, Materials.Tantalite);

        final List<IntObjectPair<Shape>> tantaliteEBFVariations = new ArrayList<>(2);
        tantaliteEBFVariations.add(IntObjectImmutablePair.of(PURIFIED_RECIPE_CIRCUIT, Shapes.crushedPurified));
        tantaliteEBFVariations.add(IntObjectImmutablePair.of(IMPURE_DUST_RECIPE_CIRCUIT, Shapes.dustImpure));
        for (IntObjectPair<Shape> variation : tantaliteEBFVariations) {
            recipe(Voltage.HV.getChemicalEnergy(), Voltage.HV.getComplexTime())
                .itemInputs(
                    CropsNHItemList.pyrolusiumLeaf.get(4),
                    MaterialLibAPI.getStack(Materials.Tantalite, Shapes.crushed, 1))
                .circuit(variation.leftInt())
                // meant to mirror however much the usual tantalite persulfate recipe uses.
                .fluidInputs(MaterialLibAPI.findFluidStack(Materials.SodiumPersulfate, FluidShapes.fluidGt, 100))
                .itemOutputs(
                    MaterialLibAPI.getStack(Materials.Tantalite, variation.right(), DEFAULT_ORE_DUPLICATION_ORE_AMOUNT),
                    MaterialLibAPI.getStack(Materials.Tantalum, Shapes.ingotHot, 1))
                .metadata(COIL_HEAT, 800)
                .addTo(RecipeMaps.blastFurnaceRecipes);
        }

        createOreDuplicationRecipe(MaterialLeafLoader.titaniaLeaf, Materials.Titanium);
        createOreDuplicationRecipe(MaterialLeafLoader.titaniaLeaf, Materials.Ilmenite);
        createOreDuplicationRecipe(MaterialLeafLoader.titaniaLeaf, Materials.Bauxite);
        createOreDuplicationRecipe(MaterialLeafLoader.titaniaLeaf, Materials.Rutile);

        createOreDuplicationRecipe(MaterialLeafLoader.scheeliniumLeaf, Materials.Scheelite);
        createOreDuplicationRecipe(MaterialLeafLoader.scheeliniumLeaf, Materials.Tungstate);
        createOreDuplicationRecipe(MaterialLeafLoader.scheeliniumLeaf, Materials.Lithium);
        createOreDuplicationRecipe(MaterialLeafLoader.scheeliniumLeaf, Materials.Tungsten);

        createOreDuplicationRecipe(
            MaterialLeafLoader.platinaLeaf,
            Materials.Platinum,
            null,
            MaterialLibAPI.getStack(Materials.PlatinumMetallicPowder, Shapes.dust, 8));
        createOreDuplicationRecipe(MaterialLeafLoader.platinaLeaf, Materials.Cooperite);
        createOreDuplicationRecipe(
            MaterialLeafLoader.platinaLeaf,
            Materials.Palladium,
            null,
            MaterialLibAPI.getStack(Materials.PalladiumMetallicPowder, Shapes.dust, 8));
        createOreDuplicationRecipe(MaterialLeafLoader.platinaLeaf, Materials.Neodymium);
        createOreDuplicationRecipe(MaterialLeafLoader.platinaLeaf, Materials.Bastnasite);

        createOreDuplicationRecipe(
            MaterialLeafLoader.iridineFlower,
            Materials.Iridium,
            liquid(Materials.PlatinumConcentrate, 2000),
            MaterialLibAPI.getStack(Materials.IridiumMetalResidue, Shapes.dust, 8));

        createOreDuplicationRecipe(
            MaterialLeafLoader.osmianthFlower,
            Materials.Osmium,
            liquid(Materials.AcidicIridiumSolution, 1000),
            MaterialLibAPI.getStack(Materials.RarestMetalResidue, Shapes.dust, 8));

        createOreDuplicationRecipe(MaterialLeafLoader.reactoriaLeaf, Materials.Pitchblende);

        createOreDuplicationRecipe(MaterialLeafLoader.reactoriaStem, Materials.Uraninite);
        createOreDuplicationRecipe(MaterialLeafLoader.reactoriaStem, Materials.Uranium);
        createOreDuplicationRecipe(MaterialLeafLoader.reactoriaStem, Materials.Pitchblende);
        createOreDuplicationRecipe(MaterialLeafLoader.reactoriaStem, Materials.Uranium235);

        createOreDuplicationRecipe(MaterialLeafLoader.thunderFlower, Materials.Thorium);
        createOreDuplicationRecipe(MaterialLeafLoader.thunderFlower, Materials.Thorianite);

        createOreDuplicationRecipe(MaterialLeafLoader.stargatiumLeaf, Materials.Naquadah);
        createOreDuplicationRecipe(MaterialLeafLoader.stargatiumLeaf, Materials.NaquadahEnriched);
        createOreDuplicationRecipe(MaterialLeafLoader.stargatiumLeaf, Materials.Naquadria);

        createOreDuplicationRecipe(MaterialLeafLoader.bobsYerUncleBerry, Materials.Emerald);
        createOreDuplicationRecipe(MaterialLeafLoader.bobsYerUncleBerry, Materials.Beryllium);

        createOreDuplicationRecipe(MaterialLeafLoader.thiosulfineFlower, Materials.Sulfur);

        if (ModUtils.GalacticraftCore.isModLoaded()) {
            createOreDuplicationRecipe(MaterialLeafLoader.spaceFlower.get(9), Materials.MeteoricIron, Voltage.HV, null);
            createOreDuplicationRecipe(
                MaterialLeafLoader.spaceFlower.get(9),
                CropsNHUtils.getModItem(ModUtils.GalacticraftCore, "item.meteoricIronRaw", 1, 0),
                Materials.MeteoricIron,
                Voltage.HV,
                null);
        }

        if (ModUtils.GalacticraftMars.isModLoaded()) {
            createOreDuplicationRecipe(MaterialLeafLoader.spaceFlower.get(9), Materials.Desh, Voltage.HV, null);
            createOreDuplicationRecipe(
                MaterialLeafLoader.spaceFlower.get(9),
                CropsNHUtils.getModItem(ModUtils.GalacticraftMars, "item.null", 1, 0),
                Materials.Desh,
                Voltage.HV,
                null);
        }

        if (ModUtils.GalaxySpace.isModLoaded()) {
            createOreDuplicationRecipe(MaterialLeafLoader.spaceFlower.get(9), Materials.Oriharukon, Voltage.HV, null);
            createOreDuplicationRecipe(MaterialLeafLoader.spaceFlower.get(9), Materials.Ledox, Voltage.HV, null);
            createOreDuplicationRecipe(MaterialLeafLoader.spaceFlower.get(9), Materials.CallistoIce, Voltage.HV, null);
            createOreDuplicationRecipe(
                MaterialLeafLoader.spaceFlower.get(9),
                Materials.BlackPlutonium,
                Voltage.LuV,
                null);
            createOreDuplicationRecipe(MaterialLeafLoader.spaceFlower.get(9), Materials.DeepIron, Voltage.LuV, null);
        }

    }

    private static class PlatinaRecipeVariation {

        public int mult;
        public int circuit;
        public ItemStack residue;

        public PlatinaRecipeVariation(int mult, int circuit, ItemStack residue) {
            this.mult = mult;
            this.circuit = circuit;
            this.residue = residue;
        }
    }

    private static void addOreConversionRecipes() {

        mvRecipe(Voltage.MV.getSimpleTime() * 3).itemInputs(MaterialLeafLoader.micadiaFlower.get(1))
            .itemOutputs(MaterialLibAPI.getStack(Materials.Mica, Shapes.dust, 1))
            .addTo(extractorRecipes);

        ulvRecipe(3, 75).itemInputs(MaterialLeafLoader.copponFiber.get(9))
            .itemOutputs(
                new ItemStack[] { MaterialLibAPI.getStack(Materials.Copper, Shapes.dust, 1) },
                new int[] { 50_00 })
            .addTo(extractorRecipes);

        ulvRecipe(3, 75).itemInputs(MaterialLeafLoader.tineTwig.get(9))
            .itemOutputs(
                new ItemStack[] { MaterialLibAPI.getStack(Materials.Tin, Shapes.dust, 1) },
                new int[] { 50_00 })
            .addTo(extractorRecipes);

        ulvRecipe(3, 75).itemInputs(MaterialLeafLoader.plumbiliaLeaf.get(9))
            .itemOutputs(
                new ItemStack[] { MaterialLibAPI.getStack(Materials.Lead, Shapes.dust, 1) },
                new int[] { 50_00 })
            .addTo(extractorRecipes);

        ulvRecipe(3, 75).itemInputs(MaterialLeafLoader.argentiaLeaf.get(9))
            .itemOutputs(
                new ItemStack[] { MaterialLibAPI.getStack(Materials.Silver, Shapes.dust, 1) },
                new int[] { 50_00 })
            .addTo(extractorRecipes);

        ulvRecipe(3, 75).itemInputs(MaterialLeafLoader.ferrofernLeaf.get(9))
            .itemOutputs(
                new ItemStack[] { MaterialLibAPI.getStack(Materials.Iron, Shapes.dust, 1) },
                new int[] { 50_00 })
            .addTo(extractorRecipes);

        ulvRecipe(3, 75).itemInputs(MaterialLeafLoader.thiosulfineFlower.get(9))
            .itemOutputs(
                new ItemStack[] { MaterialLibAPI.getStack(Materials.Sulfur, Shapes.dust, 1) },
                new int[] { 50_00 })
            .addTo(extractorRecipes);

        createOreConversionRecipe(MaterialLeafLoader.copponFiber, Voltage.LV, Materials.Copper, TierAcid.t1);
        createOreConversionRecipe(MaterialLeafLoader.galvaniaLeaf, Voltage.LV, Materials.Zinc, TierAcid.t1);
        createOreConversionRecipe(MaterialLeafLoader.nickelbackLeaf, Voltage.LV, Materials.Nickel, TierAcid.t1);
        createOreConversionRecipe(MaterialLeafLoader.pyrolusiumLeaf, Voltage.LV, Materials.Manganese, TierAcid.t1);
        createOreConversionRecipe(MaterialLeafLoader.plumbiliaLeaf, Voltage.LV, Materials.Lead, TierAcid.t1);
        createOreConversionRecipe(MaterialLeafLoader.tineTwig, Voltage.LV, Materials.Tin, TierAcid.t1);
        createOreConversionRecipe(MaterialLeafLoader.argentiaLeaf, Voltage.LV, Materials.Silver, TierAcid.t1);
        createOreConversionRecipe(MaterialLeafLoader.ferrofernLeaf, Voltage.LV, Materials.Iron, TierAcid.t1);
        createOreConversionRecipe(MaterialLeafLoader.thiosulfineFlower, Voltage.LV, Materials.Sulfur, TierAcid.t1);
        createOreConversionRecipe(MaterialLeafLoader.diareed, Voltage.LV, Materials.Diamond, TierAcid.t2);

        createOreConversionRecipe(MaterialLeafLoader.auroniaLeaf, Voltage.LV, Materials.Gold, TierAcid.t2);
        // emeralds are needed for mv sensors/emitters so slightly higher reqs
        createOreConversionRecipe(MaterialLeafLoader.bobsYerUncleBerry, Voltage.LV, Materials.Emerald, TierAcid.t2);
        createOreConversionRecipe(
            MaterialLeafLoader.bauxiaLeaf,
            Voltage.MV,
            Materials.Aluminium,
            TierAcid.t2,
            PURIFIED_RECIPE_CIRCUIT,
            IMPURE_DUST_RECIPE_CIRCUIT);

        for (PlatinaRecipeVariation variation : new PlatinaRecipeVariation[] {
            new PlatinaRecipeVariation(1, 3, MaterialLibAPI.getStack(Materials.PlatinumResidue, Shapes.dustTiny, 1)),
            new PlatinaRecipeVariation(9, 9, MaterialLibAPI.getStack(Materials.PlatinumResidue, Shapes.dust, 1)) }) {
            lvRecipe((12 * SECONDS + 10 * TICKS) * variation.mult)
                .itemInputs(CropsNHItemList.platinaLeaf.get(4 * variation.mult))
                .circuit(variation.circuit)
                .fluidInputs(liquid(Materials.AquaRegia, 2000 * variation.mult))
                .itemOutputs(variation.residue)
                .fluidOutputs(liquid(Materials.PlatinumConcentrate, 2000 * variation.mult))
                .addTo(UniversalChemical);
        }

        // dream mandate: passive bauxite ore generation should be HV at the very least
        // since crops are significantly easier to produce a lot of stuff from, I'm bumping that gate to EV for crops.
        // Mostly because the mv recipe still outputs bauxite dust, and is therefore more similar to the bee's output
        // early on as it's reduced by a ton, and will therefore require a lot more infra to do a moon skip.
        createOreConversionRecipe(
            MaterialLeafLoader.bauxiaLeaf,
            Voltage.EV,
            Materials.Bauxite,
            TierAcid.t4,
            SECONDARY_PURIFIED_RECIPE_CIRCUIT,
            SECONDARY_IMPURE_DUST_RECIPE_CIRCUIT);
        createOreConversionRecipe(MaterialLeafLoader.scheeliniumLeaf, Voltage.EV, Materials.Scheelite, TierAcid.t5);
        createOreConversionRecipe(MaterialLeafLoader.reactoriaLeaf, Voltage.EV, Materials.Pitchblende, TierAcid.t5);
        createOreConversionRecipe(MaterialLeafLoader.reactoriaStem, Voltage.EV, Materials.Uranium, TierAcid.t6);
        createOreConversionRecipe(MaterialLeafLoader.thunderFlower, Voltage.EV, Materials.Thorium, TierAcid.t3);
        createOreConversionRecipe(MaterialLeafLoader.titaniaLeaf, Voltage.EV, Materials.Titanium, TierAcid.t6);
        createOreConversionRecipe(MaterialLeafLoader.starWart, Voltage.EV, Materials.NetherStar, TierAcid.t6);

        createOreConversionRecipe(
            MaterialLeafLoader.osmianthFlower,
            DEFAULT_ORE_CONVERSION_LEAF_AMOUNT * 2,
            Voltage.IV,
            liquid(Materials.AcidicOsmiumSolution, 1000),
            TierAcid.t6,
            Voltage.IV.getComplexTime() * 13);
        createOreConversionRecipe(
            MaterialLeafLoader.iridineFlower,
            DEFAULT_ORE_CONVERSION_LEAF_AMOUNT * 2,
            Voltage.IV,
            liquid(Materials.AcidicIridiumSolution, 1000),
            TierAcid.t6,
            Voltage.IV.getComplexTime() * 9);
        createOreConversionRecipe(MaterialLeafLoader.stargatiumLeaf, Voltage.IV, Materials.Naquadah, TierAcid.t6);

        // Platline skip using platline leaves ( Platinum, Osmium, Iridium)
        // ADD PALLADIUM INPUT/OUTPUT IF WE EVER ADD A PALLADIUM CROP
        uvRecipe(20, 00)
            .itemInputs(
                CropsNHItemList.platinaLeaf.get(64),
                CropsNHItemList.osmianthFlower.get(64),
                CropsNHItemList.iridineFlower.get(64))
            .fluidOutputs(
                // same values as the comb for now might want to lower it
                // if too strong
                MaterialLibAPI.findFluidStack(Materials.Platinum, FluidShapes.fluidMolten, (int) (1 * STACKS)),
                MaterialLibAPI.findFluidStack(Materials.Osmium, FluidShapes.fluidMolten, (int) (1 * STACKS)),
                MaterialLibAPI.findFluidStack(Materials.Iridium, FluidShapes.fluidMolten, (int) (1 * STACKS)))
            .metadata(QFT_CATALYST, GregtechItemList.PlatinumGroupCatalyst.get(0))
            .metadata(QFT_FOCUS_TIER, 1)
            .addTo(quantumForceTransformerRecipes);

        // knight metal transmutation recipe since gog is pretty much locked out of it without it.
        if (ModUtils.TwilightForest.isModLoaded() && ModUtils.ThaumicBases.isModLoaded()) {
            mvRecipe(10, 00).itemInputs(
                // start with steeleaf
                ModUtils.TwilightForest.getStack("item.steeleafHelm", 1, 0),
                ModUtils.TwilightForest.getStack("item.steeleafPlate", 1, 0),
                ModUtils.TwilightForest.getStack("item.steeleafLegs", 1, 0),
                ModUtils.TwilightForest.getStack("item.steeleafBoots", 1, 0),
                // mix in an equivalent magic source
                ModUtils.ThaumicBases.getStack("thauminiteHelmet", 1, 0),
                ModUtils.ThaumicBases.getStack("thauminiteChest", 1, 0),
                ModUtils.ThaumicBases.getStack("thauminiteLeggings", 1, 0),
                ModUtils.ThaumicBases.getStack("thauminiteBoots", 1, 0),
                // toss in some stainless for robustness
                MaterialLibAPI.getStack(Materials.StainlessSteel, Shapes.dust, 9))
                // pyro to melt everything together
                .fluidInputs(new FluidStack(TFFluids.fluidPyrotheum, 1000))
                .itemOutputs(ModUtils.TwilightForest.getStack("item.shardCluster", 1, 0))
                .addTo(assemblerRecipes);
        }

    }

    private static void addCopponRecipes() {

        recipe(2, 15, 0).itemInputs(MaterialLeafLoader.copponFiber.get(4), GTUtility.getIntegratedCircuit(1))
            .itemOutputs(new ItemStack(Blocks.wool, 1, 1))
            .addTo(assemblerRecipes);
    }

    private static void addCanolaRecipes() {
        // canola oil extraction
        recipe(2, 1, 60).itemInputs(MaterialLeafLoader.canolaFLower.get(1))
            .fluidOutputs(MaterialLibAPI.findFluidStack(Materials.SeedOil, FluidShapes.fluidGt, 125))
            .addTo(fluidExtractionRecipes);
    }

    private static void addMagicEssenceRecipes() {
        if (!ModUtils.Thaumcraft.isModLoaded()) return;
        Item thaumResourceItem = GameRegistry.findItem(ModUtils.Thaumcraft.ID, "ItemResource");

        // salis mundus extraction
        ulvRecipe(3, 20).itemInputs(MaterialLeafLoader.magicEssence.get(1))
            .itemOutputs(new ItemStack(thaumResourceItem, 16, 14))
            .addTo(RecipeMaps.extractorRecipes);

        // iron to thaumium conversion
        mvRecipe(12, 0).itemInputs(new Object[] { "dustIron", 4 }, CropsNHItemList.magicEssence.get(1))
            .fluidInputs(TierAcid.t1.get(1000))
            .itemOutputs(MaterialLibAPI.getStack(Materials.Thaumium, Shapes.dust, 4))
            .addTo(GTRecipeConstants.UniversalChemical);

        // thaumium to void conversion
        hvRecipe(12, 0)
            .itemInputs(
                new Object[] { "dustThaumium", 4 },
                CropsNHItemList.magicEssence.get(2),
                new ItemStack(thaumResourceItem, 1, 17))
            .fluidInputs(TierAcid.t2.get(4000))
            .itemOutputs(MaterialLibAPI.getStack(Materials.Void, Shapes.dust, 4))
            .addTo(multiblockChemicalReactorRecipes);

        if (ModUtils.TaintedMagic.isModLoaded()) {
            // void to shadow metal conversion
            ivRecipe(12, 0).itemInputs(new Object[] { "dustVoid", 4 }, CropsNHItemList.magicEssence.get(4))
                .fluidInputs(TierAcid.t4.get(16_000))
                .itemOutputs(MaterialLibAPI.getStack(Materials.Shadow, Shapes.dust, 4))
                .addTo(GTRecipeConstants.UniversalChemical);
            if (ModUtils.ThaumicTinkerer.isModLoaded() && ModUtils.BloodMagic.isModLoaded()) {
                // shadow metal to ichorium conversion
                luvRecipe(90, 0)
                    .itemInputs(
                        new Object[] { "dustVoid", 4 },
                        CropsNHItemList.magicEssence.get(8),
                        new Object[] { "ingotOsmiridium", 1 },
                        CropsNHUtils.getModItem(ModUtils.BloodMagic, "bloodMagicBaseItems", 4, 28),
                        CropsNHUtils.getModItem(ModUtils.BloodMagic, "bloodMagicBaseItems", 4, 29))
                    .fluidInputs(TierAcid.t6.get(190_000))
                    .itemOutputs(MaterialLibAPI.getStack(Materials.Ichorium, Shapes.ingot, 1))
                    .addTo(multiblockChemicalReactorRecipes);
            }
        }

        // knightmetal -> Steeleaf
        // Steeleafranks is a _very_ lazy steel source that used to be accessible to players without much of any
        // investment, it's slow growth speed was intended to maintain it's viability in the early tiers, but it's clear
        // that players will simply get around this by simply using larger fields, as the steps to produce steel from
        // steeleaf are simply that much faster than the intended BBF route.
        //
        // Since steeleaf is usually an exploration reward, the conversion recipe makes sense and probably should be
        // left as is for regular players to enjoy, so the crop itself has been adjusted in order to not penalize
        // regular players.
        //
        // My current solution is to lock the access to steeleaf to the ownership of steeleaf blocks, while this isn't
        // exactly the most effective solution (a dim lock requirement would be much more effective since the portal
        // device is locked to LV circuits), this will at least require a lot more setup in order to scale up the farms
        // to become viable.
        //
        // Adding dim requirements would require pushing forward some new features during a feature freeze, so that's
        // on hold for now, unless it's approved at which point I'll pr the dev branch i've been working on that adds
        // these locks and the minimum breeding req systems.
        //
        // The below requirement is a stop gap measure, as steeleafranks is the only alternative route GoG can use to
        // get steeleaf usually aside from guessing where the snow queen castle is and somehow setting up a mob farm
        // within the bounding box. The below recipe makes up for this by essentially locking it HV and some bee prog
        // to get hydra blood.
        // TODO: REMOVE ONCE MULTI THAT MAKES TF RESOURCES IS ADDED TO GTNH (CURRENTLY AIMED AT 2.10)
        if (ModUtils.TwilightForest.isModLoaded() && ModUtils.NewHorizonsCoreMod.isModLoaded()) {
            hvRecipe(12, 0).fluidInputs()
                .itemInputs(
                    CropsNHItemList.magicEssence.get(4),
                    MaterialLibAPI.getStack(Materials.FierySteel, Shapes.ingot, 4),
                    MaterialLibAPI.getStack(Materials.IronWood, Shapes.ingot, 4),
                    new ItemStack(Blocks.leaves, 4, 0))
                .fluidInputs(TierAcid.t4.get(4000))
                .itemOutputs(ModUtils.TwilightForest.getStack("item.steeleafIngot", 1, 0))
                .addTo(multiblockChemicalReactorRecipes);
        }

        // Platinum + Meteoric Iron -> Mytryl
        if (ModUtils.GalacticraftCore.isModLoaded()) {
            ivRecipe(90, 0).itemInputs(CropsNHItemList.spaceFlower.get(16), CropsNHItemList.magicEssence.get(4))
                .fluidInputs(
                    MaterialLibAPI.findFluidStack(Materials.Platinum, FluidShapes.fluidMolten, (int) (1 * INGOTS)),
                    MaterialLibAPI.findFluidStack(Materials.MeteoricIron, FluidShapes.fluidMolten, (int) (1 * INGOTS)),
                    TierAcid.t5.get(64_000))
                .itemOutputs(MaterialLibAPI.getStack(Materials.Mytryl, Shapes.dust, 1))
                .addTo(multiblockChemicalReactorRecipes);
        }

        // Magic essence from salis
        hvRecipe(7, 50).itemInputs(new ItemStack(thaumResourceItem, 64, 14))
            .fluidInputs(MaterialLibAPI.findFluidStack(Materials.Void, FluidShapes.fluidMolten, (int) (16 * INGOTS)))
            .itemOutputs(CropsNHItemList.magicEssence.get(1))
            .addTo(autoclaveRecipes);

        // inert prim perl crafting recipe
        if (ModUtils.NewHorizonsCoreMod.isModLoaded() && ModUtils.WitchingGadgets.isModLoaded()) {
            evRecipe(5 * 60, 0).itemInputs(CropsNHItemList.magicEssence.get(64))
                .fluidInputs(
                    MaterialLibAPI.findFluidStack(Materials.Ichorium, FluidShapes.fluidMolten, (int) (INGOTS * 3)))
                .itemOutputs(CropsNHUtils.getModItem(ModUtils.NewHorizonsCoreMod, "PrimordialPearlFragment", 3))
                .addTo(autoclaveRecipes);
        }

        // prim perl -> magic essence
        recipe(4, 6, 40).itemInputs(ModUtils.Thaumcraft.getStack("ItemEldritchObject", 1, 3))
            .itemOutputs(CropsNHItemList.magicEssence.get(8))
            .addTo(extractorRecipes);
    }

    private static void addMicadiaRecipes() {
        CropsNHFurnaceFuelHandler.FUEL_VALUE_MAP.put(CropsNHItemList.micadiaFlower.get(1), 100);
    }

    private static void addMilkWartRecipes() {
        // milk fluid extraction
        GTValues.RA.stdBuilder()
            .itemInputs(MaterialLeafLoader.milkWart.get(1))
            .itemOutputs(
                new ItemStack[] { MaterialLibAPI.getStack(Materials.Milk, Shapes.dust, 1) },
                new int[] { 10_00 })
            .fluidOutputs(GTModHandler.getMilk(150))
            .duration(6 * SECONDS + 8 * TICKS)
            .eut(4)
            .addTo(fluidExtractionRecipes);
        // milk powder extraction
        GTValues.RA.stdBuilder()
            .itemInputs(MaterialLeafLoader.milkWart.get(1))
            .itemOutputs(MaterialLibAPI.getStack(Materials.Milk, Shapes.dust, 1))
            .eut(4)
            .duration(6 * GTRecipeBuilder.SECONDS + 8 * GTRecipeBuilder.TICKS)
            .addTo(RecipeMaps.extractorRecipes);
    }

    private static void addOilBerryRecipes() {
        // oil comb centrifuging to oil berries
        if (ModUtils.Forestry.isModLoaded()) {
            GTBees.combs.addCentrifugeToItemStack(
                CombType.OIL,
                new ItemStack[] { CropsNHItemList.oilBerry.get(6), GTBees.drop.getStackForType(DropType.OIL),
                    ItemList.FR_Wax.get(1) },
                new int[] { 100 * 100, 100 * 100, 50 * 100 },
                Voltage.ULV);
        }

        // fluid extraction
        lvRecipe(2, 00).itemInputs(MaterialLeafLoader.oilBerry.get(1))
            .fluidOutputs(MaterialLibAPI.findFluidStack(Materials.Oil, FluidShapes.fluidGt, 100))
            .addTo(fluidExtractionRecipes);

        // density modification recipes
        FluidStack[] fluids = new FluidStack[] {
            MaterialLibAPI.findFluidStack(Materials.OilLight, FluidShapes.fluidGt, 100),
            MaterialLibAPI.findFluidStack(Materials.Oil, FluidShapes.fluidGt, 100),
            // raw oil
            MaterialLibAPI.findFluidStack(Materials.OilMedium, FluidShapes.fluidGt, 100),
            MaterialLibAPI.findFluidStack(Materials.OilHeavy, FluidShapes.fluidGt, 100) };
        for (int i = 0; i < fluids.length; i++) {
            FluidStack sourceFluid = fluids[i];

            // oil conversion, density up
            if (i > 0) {
                FluidStack targetFluid = fluids[i - 1].copy();
                sourceFluid.amount = 1000;
                targetFluid.amount = 1000;
                lvRecipe(0, 50).itemInputs(MaterialLeafLoader.oilBerry.get(1), GTUtility.getIntegratedCircuit(1))
                    .fluidInputs(sourceFluid.copy())
                    .fluidOutputs(targetFluid.copy())
                    .addTo(GTRecipeConstants.UniversalChemical);

                // bulk recipe for tps reasons
                sourceFluid.amount = 64_000;
                targetFluid.amount = 64_000;
                lvRecipe(0, 50 * 64).itemInputs(MaterialLeafLoader.oilBerry.get(1), GTUtility.getIntegratedCircuit(3))
                    .fluidInputs(sourceFluid.copy())
                    .fluidOutputs(targetFluid.copy())
                    .addTo(GTRecipeConstants.UniversalChemical);
            }

            // oil conversion, density down
            if (i < fluids.length - 1) {
                FluidStack targetFluid = fluids[i + 1].copy();
                sourceFluid.amount = 1000;
                targetFluid.amount = 1000;
                lvRecipe(0, 50).itemInputs(MaterialLeafLoader.oilBerry.get(1), GTUtility.getIntegratedCircuit(2))
                    .fluidInputs(sourceFluid.copy())
                    .fluidOutputs(targetFluid.copy())
                    .addTo(GTRecipeConstants.UniversalChemical);

                // bulk recipe for tps reasons
                sourceFluid.amount = 64_000;
                targetFluid.amount = 64_000;
                lvRecipe(0, 50 * 64).itemInputs(MaterialLeafLoader.oilBerry.get(1), GTUtility.getIntegratedCircuit(4))
                    .fluidInputs(sourceFluid.copy())
                    .fluidOutputs(targetFluid.copy())
                    .addTo(GTRecipeConstants.UniversalChemical);
            }
        }

        // longer recipes to make the pump/conversion recipes more valuable and require a bit more investment if a
        // player wants to go the straight berry route.
        // TODO: ADD HELPER FUNCTIONS TO GT5U TO HELP MAKE MAINTAINING THE RECIPES EASIER DOWN THE LINE
        final float BERRY_DT_RECIPE_MULT = 1.5f;
        final int EXTRACTION_BY_PASS_ADDITION = (1 * SECONDS * 10) / 4;
        // light oil
        hvRecipe((int) ((2 * SECONDS + 1 * TICKS) * BERRY_DT_RECIPE_MULT) + EXTRACTION_BY_PASS_ADDITION)
            .itemInputs(MaterialLeafLoader.oilBerry.get(10))
            .circuit(1)
            .fluidOutputs(
                MaterialLibAPI.findFluidStack(Materials.SulfuricHeavyFuel, FluidShapes.fluidGt, 70),
                MaterialLibAPI.findFluidStack(Materials.SulfuricLightFuel, FluidShapes.fluidGt, 130),
                MaterialLibAPI.findFluidStack(Materials.SulfuricNaphtha, FluidShapes.fluidGt, 200),
                MaterialLibAPI.findFluidStack(Materials.NaphthenicAcid, FluidShapes.fluidGt, 15),
                MaterialLibAPI.findFluidStack(Materials.SulfuricGas, FluidShapes.fluidGt, 1600))
            .addTo(distillationTowerRecipes);

        // oil
        hvRecipe((int) ((4 * SECONDS + 4 * TICKS) * BERRY_DT_RECIPE_MULT) + EXTRACTION_BY_PASS_ADDITION)
            .itemInputs(MaterialLeafLoader.oilBerry.get(10))
            .circuit(2)
            .fluidOutputs(
                MaterialLibAPI.findFluidStack(Materials.SulfuricHeavyFuel, FluidShapes.fluidGt, 300),
                MaterialLibAPI.findFluidStack(Materials.SulfuricLightFuel, FluidShapes.fluidGt, 1_000),
                MaterialLibAPI.findFluidStack(Materials.SulfuricNaphtha, FluidShapes.fluidGt, 400),
                MaterialLibAPI.findFluidStack(Materials.NaphthenicAcid, FluidShapes.fluidGt, 50),
                MaterialLibAPI.findFluidStack(Materials.SulfuricGas, FluidShapes.fluidGt, 1_200))
            .addTo(distillationTowerRecipes);

        // raw oil
        hvRecipe((int) ((2 * SECONDS + 12 * TICKS) * BERRY_DT_RECIPE_MULT) + EXTRACTION_BY_PASS_ADDITION)
            .itemInputs(MaterialLeafLoader.oilBerry.get(10))
            .circuit(3)
            .fluidOutputs(
                MaterialLibAPI.findFluidStack(Materials.SulfuricHeavyFuel, FluidShapes.fluidGt, 100),
                MaterialLibAPI.findFluidStack(Materials.SulfuricLightFuel, FluidShapes.fluidGt, 500),
                MaterialLibAPI.findFluidStack(Materials.SulfuricNaphtha, FluidShapes.fluidGt, 1_500),
                MaterialLibAPI.findFluidStack(Materials.NaphthenicAcid, FluidShapes.fluidGt, 25),
                MaterialLibAPI.findFluidStack(Materials.SulfuricGas, FluidShapes.fluidGt, 600))
            .addTo(distillationTowerRecipes);

        // heavy oil
        hvRecipe((int) ((6 * SECONDS) * BERRY_DT_RECIPE_MULT) + EXTRACTION_BY_PASS_ADDITION)
            .itemInputs(MaterialLeafLoader.oilBerry.get(10))
            .circuit(4)
            .fluidOutputs(
                MaterialLibAPI.findFluidStack(Materials.SulfuricHeavyFuel, FluidShapes.fluidGt, 1_000),
                MaterialLibAPI.findFluidStack(Materials.SulfuricLightFuel, FluidShapes.fluidGt, 450),
                MaterialLibAPI.findFluidStack(Materials.SulfuricNaphtha, FluidShapes.fluidGt, 150),
                MaterialLibAPI.findFluidStack(Materials.NaphthenicAcid, FluidShapes.fluidGt, 50),
                MaterialLibAPI.findFluidStack(Materials.SulfuricGas, FluidShapes.fluidGt, 600))
            .addTo(distillationTowerRecipes);
    }

    private static void addTineRecipes() {
        CropsNHFurnaceFuelHandler.FUEL_VALUE_MAP.put(CropsNHItemList.tineTwig.get(1), 100);

        ulvRecipe(3, 75).itemInputs(MaterialLeafLoader.tineTwig.get(2))
            .itemOutputs(MaterialLibAPI.getStack(Materials.Wood, Shapes.dust, 1))
            .addTo(maceratorRecipes);
    }

    private static void addUUABerryRecipes() {
        recipe(4, 6, 40).itemInputs(MaterialLeafLoader.uuaBerry.get(1))
            .fluidOutputs(MaterialLibAPI.findFluidStack(Materials.UUAmplifier, FluidShapes.fluidGt, 4))
            .addTo(fluidExtractionRecipes);
    }

    private static void addUUMBerryRecipes() {
        recipe(4, 6, 40).itemInputs(MaterialLeafLoader.uumBerry.get(1))
            .fluidOutputs(MaterialLibAPI.findFluidStack(Materials.UUMatter, FluidShapes.fluidGt, 4))
            .addTo(fluidExtractionRecipes);
    }

    private static void addSaltyRootRecipes() {
        lvRecipe(5, 0).itemInputs(MaterialLeafLoader.saltyRoot.get(1))
            .circuit(1)
            .fluidInputs(new FluidStack(FluidRegistry.WATER, 100))
            .itemOutputs(
                new ItemStack[] { MaterialLibAPI.getStack(Materials.Salt, Shapes.dust, 1),
                    MaterialLibAPI.getStack(Materials.RockSalt, Shapes.dust, 1),
                    MaterialLibAPI.getStack(Materials.Saltpeter, Shapes.dust, 1) },
                new int[] { 95_00, 80_00, 50_00 })
            .addTo(chemicalBathRecipes);

        // lock borax production to the tier the chembath multi unlocks (grisium right now, which is ev)
        // only reduce recipe time by 1 OC to imply the much thorough washing required to get borax.
        evRecipe(2, 50).itemInputs(MaterialLeafLoader.saltyRoot.get(1))
            .circuit(2)
            .fluidInputs(new FluidStack(FluidRegistry.WATER, 100))
            .itemOutputs(
                new ItemStack[] { MaterialLibAPI.getStack(Materials.Salt, Shapes.dust, 1),
                    MaterialLibAPI.getStack(Materials.RockSalt, Shapes.dust, 1),
                    MaterialLibAPI.getStack(Materials.Saltpeter, Shapes.dust, 1),
                    MaterialLibAPI.getStack(Materials.Borax, Shapes.dust, 1) },
                new int[] { 95_00, 80_00, 50_00, 5_00 })
            .addTo(chemicalBathRecipes);
    }

    private static void addGlowingCoralRecipes() {
        if (!ModUtils.BiomesOPlenty.isModLoaded()) {
            return;
        }
        // glowing coral to sunnarium
        ivRecipe(60 * 5 + 16, 0).itemInputs(CropsNHUtils.getModItem(ModUtils.BiomesOPlenty, "coral1", 32, 15))
            .fluidInputs(MaterialLibAPI.findFluidStack(Materials.UUMatter, FluidShapes.fluidGt, 1))
            .itemOutputs(MaterialLibAPI.getStack(Materials.Sunnarium, Shapes.dust, 2))
            .requiresEnvironment(CLEANROOM)
            .addTo(RecipeMaps.autoclaveRecipes);
    }

    private static void addNetherBerryBrewingRecipes() {
        if (!ModUtils.Natura.isModLoaded()) return;

        ulvRecipe(3, 40).itemInputs(CropsNHUtils.getModItem(ModUtils.Natura, "berry.nether", 16, 0))
            .fluidInputs(GTUtility.getWater(750))
            .fluidOutputs(new FluidStack(FluidRegistry.getFluid("potion.regen"), 750))
            .addTo(brewingRecipes);

        ulvRecipe(3, 40).itemInputs(CropsNHUtils.getModItem(ModUtils.Natura, "berry.nether", 16, 1))
            .fluidInputs(GTUtility.getWater(750))
            .fluidOutputs(new FluidStack(FluidRegistry.getFluid("potion.nightvision"), 750))
            .addTo(brewingRecipes);

        ulvRecipe(3, 40).itemInputs(CropsNHUtils.getModItem(ModUtils.Natura, "berry.nether", 16, 2))
            .fluidInputs(GTUtility.getWater(750))
            .fluidOutputs(new FluidStack(FluidRegistry.getFluid("potion.speed"), 750))
            .addTo(brewingRecipes);

        ulvRecipe(3, 40).itemInputs(CropsNHUtils.getModItem(ModUtils.Natura, "berry.nether", 16, 3))
            .fluidInputs(GTUtility.getWater(750))
            .fluidOutputs(new FluidStack(FluidRegistry.getFluid("potion.strength"), 750))
            .addTo(brewingRecipes);
    }

    private static void addSpaceFlowerRecipes() {
        if (!ModUtils.GalacticraftCore.isModLoaded()) return;
        // space flower to uum
        recipe(4, 6, 40).itemInputs(MaterialLeafLoader.spaceFlower.get(1))
            // it's growth time should make it worse than using uum berries
            .fluidOutputs(MaterialLibAPI.findFluidStack(Materials.UUMatter, FluidShapes.fluidGt, 4))
            .addTo(fluidExtractionRecipes);

        // iron to meteoric iron
        hvRecipe(12, 0).itemInputs(new OreDictItemStack("dustIron", 4), MaterialLeafLoader.spaceFlower.get(1))
            .fluidInputs(TierAcid.t3.get())
            .itemOutputs(MaterialLibAPI.getStack(Materials.MeteoricIron, Shapes.dust, 4))
            .addTo(UniversalChemical);

        // steel to meteoric steel
        hvRecipe(12, 0).itemInputs(new OreDictItemStack("dustSteel", 4), MaterialLeafLoader.spaceFlower.get(1))
            .fluidInputs(TierAcid.t3.get())
            .itemOutputs(MaterialLibAPI.getStack(Materials.MeteoricSteel, Shapes.dust, 4))
            .addTo(UniversalChemical);

        if (ModUtils.GalacticraftMars.isModLoaded()) {
            // titanium to desh
            hvRecipe(12, 0).itemInputs(new OreDictItemStack("dustTitanium", 4), MaterialLeafLoader.spaceFlower.get(4))
                .fluidInputs(TierAcid.t4.get())
                .itemOutputs(MaterialLibAPI.getStack(Materials.Desh, Shapes.dust, 4))
                .addTo(UniversalChemical);
        }

        if (ModUtils.GalaxySpace.isModLoaded()) {
            // bismuth to oriharukon
            hvRecipe(12, 0).itemInputs(new OreDictItemStack("dustBismuth", 4), MaterialLeafLoader.spaceFlower.get(8))
                .fluidInputs(TierAcid.t4.get())
                .itemOutputs(MaterialLibAPI.getStack(Materials.Oriharukon, Shapes.dust, 4))
                .addTo(UniversalChemical);

            // ice to callistoIce
            ivRecipe(12, 0).itemInputs(new OreDictItemStack("dustIce", 4), MaterialLeafLoader.spaceFlower.get(8))
                .fluidInputs(TierAcid.t5.get())
                .itemOutputs(MaterialLibAPI.getStack(Materials.CallistoIce, Shapes.dust, 4))
                .addTo(UniversalChemical);

            // lead to ledox
            ivRecipe(12, 0).itemInputs(new OreDictItemStack("dustLead", 4), MaterialLeafLoader.spaceFlower.get(8))
                .fluidInputs(TierAcid.t5.get())
                .itemOutputs(MaterialLibAPI.getStack(Materials.Ledox, Shapes.dust, 4))
                .addTo(UniversalChemical);

            if (ModUtils.Avaritia.isModLoaded()) {
                // crustal matrix ingot to mysterious crystal.
                zpmRecipe(12, 0)
                    .itemInputs(
                        CropsNHUtils.getModItem(ModUtils.Avaritia, "Resource", 1, 1),
                        MaterialLeafLoader.spaceFlower.get(16))
                    .fluidInputs(TierAcid.t6.get())
                    .itemOutputs(MaterialLibAPI.getStack(Materials.MysteriousCrystal, Shapes.dust, 4))
                    .addTo(UniversalChemical);
            }

            // meteoric iron to deep iron
            zpmRecipe(6, 0)
                .itemInputs(new OreDictItemStack("dustMeteoricIron", 4), MaterialLeafLoader.spaceFlower.get(16))
                .fluidInputs(TierAcid.t6.get())
                .itemOutputs(MaterialLibAPI.getStack(Materials.DeepIron, Shapes.dust, 4))
                .addTo(UniversalChemical);

            // pu241 to black plutonium
            zpmRecipe(6, 0)
                .itemInputs(new OreDictItemStack("dustPlutonium241", 4), MaterialLeafLoader.spaceFlower.get(64))
                .fluidInputs(TierAcid.t6.get())
                .itemOutputs(MaterialLibAPI.getStack(Materials.BlackPlutonium, Shapes.dust, 4))
                .addTo(UniversalChemical);
        }
    }

    private static void addSugarBeetRecipes() {
        ulvRecipe(3, 40).itemInputs(CropsNHItemList.sugarBeet.get(1))
            .itemOutputs(new ItemStack(Items.sugar, 8, 0))
            .addTo(extractorRecipes);
    }

    private static void addGoldfishRecipes() {
        // While some may fear it its unending cries, few know their cause. Most believed it's auric namesake brought it
        // unending joy. Oh, wrong were they. Its oiled body, once revered by the masses and believed to house untold
        // amounts of the finest metal, hid a curse that would bring unending pain. It spends its life ceaselessly
        // praying for help. Its plight remains unanswered. Death remains its only salvation.

        // fluid extraction
        ulvRecipe(0, 80).itemInputs(CropsNHItemList.goldfish.get(1))
            .itemOutputs(MaterialLibAPI.getStack(Materials.Mercury, Shapes.nugget, 1))
            .outputChances(1_00)
            .fluidOutputs(MaterialLibAPI.findFluidStack(Materials.FishOil, FluidShapes.fluidGt, 100))
            .addTo(fluidExtractionRecipes);

        // maceration
        ulvRecipe(0, 15).itemInputs(CropsNHItemList.goldfish.get(1))
            .itemOutputs(
                MaterialLibAPI.getStack(Materials.MeatRaw, Shapes.dust, 1),
                MaterialLibAPI.getStack(Materials.Mercury, Shapes.nugget, 1))
            .outputChances(100_00, 1_00)
            .addTo(maceratorRecipes);
    }

    private static void addHempStemRecipes() {
        // Retting the stems in water to detach it from the fibers.
        ulvRecipe(1, 0).itemInputs(CropsNHItemList.hempStem.get(1))
            .itemOutputs(new ItemStack(Items.string, 6, 0))
            .fluidInputs(new FluidStack(FluidRegistry.WATER, 100))
            .addTo(chemicalBathRecipes);

        // macerate the sticks for plant balls (mangled fibers) and hurds for the casings
        ulvRecipe(1, 0).itemInputs(CropsNHItemList.hempStem.get(1))
            .itemOutputs(CropsNHItemList.hempHurd.get(1), ItemList.IC2_PlantballCompressed.get(1L))
            .outputChances(100_00, 25_00)
            .addTo(maceratorRecipes);

        // IF casing recipe
        mvRecipe(5, 0)
            .itemInputs(
                MaterialLibAPI.getStack(Materials.Aluminium, TEBlockShapes.frameGt, 1),
                CropsNHItemList.hempHurd.get(4),
                MaterialLibAPI.getStack(Materials.Quicklime, Shapes.dust, 1))
            .fluidInputs(new FluidStack(FluidRegistry.WATER, 1000))
            .itemOutputs(CropsNHItemList.BrickedAgriculturalCasing.get(1))
            .addTo(assemblerRecipes);
    }

    // region ore conversion helpers

    public static void createOreConversionRecipe(IMaterialLeafVariant variant, Voltage voltage, FluidStack outputFluid,
        TierAcid catalyst) {
        createOreConversionRecipe(variant, voltage, outputFluid, catalyst, -1);
    }

    public static void createOreConversionRecipe(IMaterialLeafVariant variant, Voltage voltage, FluidStack outputFluid,
        TierAcid catalyst, int duration) {
        createOreConversionRecipe(
            variant,
            DEFAULT_ORE_CONVERSION_LEAF_AMOUNT,
            voltage,
            outputFluid,
            catalyst,
            duration);
    }

    public static void createOreConversionRecipe(IMaterialLeafVariant variant, int leafAmount, Voltage voltage,
        FluidStack outputFluid, TierAcid catalyst, int duration) {
        if (variant == null || voltage == null || outputFluid == null) {
            throw new IllegalArgumentException("variant, voltage and outputFluid cannot be null.");
        }
        if (leafAmount <= 0) {
            throw new IllegalArgumentException("leafAmount must be greater than zero.");
        }

        ItemStack[] leaf = new ItemStack[] { variant.get(leafAmount) };
        FluidStack[] acid = catalyst == null ? null : new FluidStack[] { catalyst.get(voltage.getFluidAmount()) };

        createOreConversionRecipe(voltage, duration, leaf, acid, null, null, new FluidStack[] { outputFluid });
    }

    public static void createOreConversionRecipe(IMaterialLeafVariant variant, Voltage voltage, Material ore,
        TierAcid catalyst) {
        createOreConversionRecipe(
            variant,
            DEFAULT_ORE_CONVERSION_LEAF_AMOUNT,
            voltage,
            ore,
            DEFAULT_ORE_CONVERSION_LEAF_AMOUNT,
            catalyst,
            -1);
    }

    public static void createOreConversionRecipe(IMaterialLeafVariant variant, Voltage voltage, Material ore,
        TierAcid catalyst, int purifiedCircuit, int impureCircuit) {
        createOreConversionRecipe(
            variant,
            DEFAULT_ORE_CONVERSION_LEAF_AMOUNT,
            voltage,
            ore,
            DEFAULT_ORE_CONVERSION_LEAF_AMOUNT,
            catalyst,
            -1,
            purifiedCircuit,
            impureCircuit);
    }

    public static void createOreConversionRecipe(IMaterialLeafVariant variant, int amount, Voltage voltage,
        Material ore, TierAcid catalyst, int duration) {
        createOreConversionRecipe(variant, amount, voltage, ore, amount, catalyst, duration);
    }

    public static void createOreConversionRecipe(IMaterialLeafVariant variant, int leafAmount, Voltage voltage,
        Material ore, int oreAmount, TierAcid catalyst, int duration) {
        createOreConversionRecipe(
            variant,
            leafAmount,
            voltage,
            ore,
            oreAmount,
            catalyst,
            duration,
            PURIFIED_RECIPE_CIRCUIT,
            IMPURE_DUST_RECIPE_CIRCUIT);
    }

    public static void createOreConversionRecipe(IMaterialLeafVariant variant, int leafAmount, Voltage voltage,
        Material ore, int oreAmount, TierAcid catalyst, int duration, int purifiedCircuit, int impureCircuit) {
        if (variant == null || voltage == null || ore == null) {
            throw new IllegalArgumentException("variant, voltage and outputFluid cannot be null.");
        }
        if (leafAmount <= 0) {
            throw new IllegalArgumentException("leafAmount must be greater than zero.");
        }
        if (oreAmount <= 0) {
            throw new IllegalArgumentException("oreAmount must be greater than zero.");
        }

        ItemStack leaf = variant.get(leafAmount);
        ItemStack[] purified = new ItemStack[] { MaterialLibAPI.getStack(ore, Shapes.crushedPurified, oreAmount) };
        ItemStack[] impureDust = new ItemStack[] { MaterialLibAPI.getStack(ore, Shapes.dustImpure, oreAmount) };
        FluidStack[] acid = catalyst == null ? null : new FluidStack[] { catalyst.get(voltage.getFluidAmount()) };

        createOreConversionRecipe(
            voltage,
            duration,
            new ItemStack[] { leaf, GTUtility.getIntegratedCircuit(purifiedCircuit) },
            acid,
            purified,
            null,
            null);
        createOreConversionRecipe(
            voltage,
            duration,
            new ItemStack[] { leaf, GTUtility.getIntegratedCircuit(impureCircuit) },
            acid,
            impureDust,
            null,
            null);
    }

    public static void createOreConversionRecipe(IMaterialLeafVariant variant, Voltage voltage, ItemStack ore,
        TierAcid catalyst) {
        createOreConversionRecipe(variant, DEFAULT_ORE_CONVERSION_LEAF_AMOUNT, voltage, ore, catalyst, -1);
    }

    public static void createOreConversionRecipe(IMaterialLeafVariant variant, int leafAmount, Voltage voltage,
        ItemStack ore, TierAcid catalyst, int duration) {
        if (variant == null || voltage == null || ore == null) {
            throw new IllegalArgumentException("variant, voltage and outputFluid cannot be null.");
        }
        if (leafAmount <= 0) {
            throw new IllegalArgumentException("leafAmount must be greater than zero.");
        }

        ItemStack[] leaf = new ItemStack[] { variant.get(leafAmount) };
        ItemStack[] purified = new ItemStack[] { ore };
        FluidStack[] acid = catalyst == null ? null : new FluidStack[] { catalyst.get(voltage.getFluidAmount()) };

        createOreConversionRecipe(voltage, duration, leaf, acid, purified, null, null);
    }

    public static void createOreConversionRecipe(Voltage voltage, int duration, ItemStack[] itemInputs,
        FluidStack[] fluidInputs, ItemStack[] itemOutputs, int[] chances, FluidStack[] fluidOutputs) {
        if (voltage == null || itemInputs == null || itemInputs.length <= 0) {
            throw new IllegalArgumentException("variant, voltage itemInputs cannot be null.");
        }
        if (duration <= 0) {
            duration = voltage.getComplexTime();
        }
        if (fluidInputs != null && fluidInputs.length <= 0) {
            fluidInputs = null;
        }
        if (fluidOutputs != null && fluidOutputs.length <= 0) {
            fluidOutputs = null;
        }
        if (itemOutputs != null) {
            if (itemOutputs.length <= 0) {
                chances = null;
                itemOutputs = null;
            } else if (chances != null) {
                if (chances.length <= 0) {
                    chances = null;
                } else if (chances.length != itemOutputs.length) {
                    throw new IllegalArgumentException(
                        "output chance is doesn't have the right number of entries (" + itemOutputs.length + ")");
                }
            }
        }
        if (itemOutputs == null && fluidOutputs == null) {
            throw new IllegalArgumentException("no output");
        }

        GTRecipeBuilder builder = GTValues.RA.stdBuilder()
            .eut(voltage.getChemicalEnergy())
            .duration(duration)
            .itemInputs(itemInputs);

        if (fluidInputs != null) {
            builder.fluidInputs(fluidInputs);
        }
        if (itemOutputs != null) {
            builder.itemOutputs(itemOutputs);
            if (chances != null) {
                builder.outputChances(chances);
            }
        }
        if (fluidOutputs != null) {
            builder.fluidOutputs(fluidOutputs);
        }

        if (fluidInputs == null && itemOutputs != null && itemInputs.length == 1 && itemOutputs.length == 1) {
            builder.addTo(extractorRecipes);
        } else if (fluidInputs == null && fluidOutputs != null && itemInputs.length == 1 && fluidOutputs.length == 1) {
            builder.addTo(fluidExtractionRecipes);
        } else {
            builder.addTo(hammerRecipes);
        }

    }

    // endregion ore conversion helpers

    // region ore duplication helpers

    public static void createOreDuplicationRecipe(IMaterialLeafVariant variant, Material oreType) {
        createOreDuplicationRecipe(variant, oreType, Voltage.LV, null);
    }

    public static void createOreDuplicationRecipe(ItemStack leaf, Material oreType) {
        createOreDuplicationRecipe(leaf, oreType, Voltage.LV, null);
    }

    public static void createOreDuplicationRecipe(IMaterialLeafVariant variant, Material oreType,
        FluidStack fluidByproduct) {
        createOreDuplicationRecipe(variant, oreType, Voltage.LV, fluidByproduct);
    }

    public static void createOreDuplicationRecipe(IMaterialLeafVariant variant, Material oreType,
        FluidStack fluidByproduct, ItemStack impureDust) {
        if (variant == null || oreType == null) {
            throw new IllegalArgumentException("no argument can be null");
        }
        createOreDuplicationRecipe(
            variant.get(1),
            MaterialLibAPI.getStack(oreType, Shapes.crushed, 1),
            oreType,
            Voltage.LV,
            fluidByproduct,
            impureDust);
    }

    public static void createOreDuplicationRecipe(IMaterialLeafVariant variant, Material oreType, Voltage voltage,
        FluidStack fluidByproduct) {
        if (variant == null || oreType == null) {
            throw new IllegalArgumentException("no argument can be null");
        }
        ItemStack leaf = variant.get(1);
        createOreDuplicationRecipe(leaf, oreType, voltage, fluidByproduct);
    }

    public static void createOreDuplicationRecipe(ItemStack leaf, Material oreType, Voltage voltage,
        FluidStack fluidByproduct) {
        if (leaf == null || oreType == null) {
            throw new IllegalArgumentException("no argument can be null");
        }
        ItemStack crushed = MaterialLibAPI.getStack(oreType, Shapes.crushed, 1);
        createOreDuplicationRecipe(leaf, crushed, oreType, voltage, fluidByproduct);
    }

    public static void createOreDuplicationRecipe(ItemStack leaf, ItemStack crushed, Material oreType, Voltage voltage,
        FluidStack fluidByproduct) {
        createOreDuplicationRecipe(leaf, crushed, oreType, voltage, fluidByproduct, null);
    }

    public static void createOreDuplicationRecipe(ItemStack leaf, ItemStack crushed, Material oreType, Voltage voltage,
        FluidStack fluidByproduct, ItemStack impureDust) {
        if (leaf == null || crushed == null || oreType == null) {
            throw new IllegalArgumentException("no argument can be null");
        }
        ItemStack purified = MaterialLibAPI
            .getStack(oreType, Shapes.crushedPurified, DEFAULT_ORE_DUPLICATION_ORE_AMOUNT);
        if (impureDust == null) {
            impureDust = MaterialLibAPI.getStack(oreType, Shapes.dustImpure, DEFAULT_ORE_DUPLICATION_ORE_AMOUNT);
        }
        if (fluidByproduct == null) fluidByproduct = getOreByproduct(oreType);

        createOreDuplicationRecipe(
            new ItemStack[] { leaf, crushed },
            purified,
            fluidByproduct,
            voltage,
            chemicalReactorRecipes);
        createOreDuplicationRecipe(
            new ItemStack[] { leaf, crushed, GTUtility.getIntegratedCircuit(PURIFIED_RECIPE_CIRCUIT) },
            purified,
            fluidByproduct,
            voltage,
            multiblockChemicalReactorRecipes);
        createOreDuplicationRecipe(
            new ItemStack[] { leaf, crushed, GTUtility.getIntegratedCircuit(IMPURE_DUST_RECIPE_CIRCUIT) },
            impureDust,
            fluidByproduct,
            voltage,
            multiblockChemicalReactorRecipes);
    }

    public static void createOreDuplicationRecipe(ItemStack[] inputs, ItemStack purified, FluidStack byproduct,
        Voltage voltage, IRecipeMap recipeMap) {
        if (inputs == null || purified == null) {
            throw new IllegalArgumentException("inputs and purified can't be null");
        }
        for (int i = 0; i < inputs.length; i++) {
            if (inputs[i] == null) {
                throw new IllegalArgumentException("input #" + i + " is null!");
            }
        }

        // create recipe base
        GTRecipeBuilder builder = GTValues.RA.stdBuilder()
            .eut(voltage.getChemicalEnergy())
            .duration(voltage.getComplexTime())
            .itemInputs(inputs)
            .itemOutputs(purified);

        // add byproduct if one is available
        if (byproduct != null && byproduct != NO_FLUID) {
            builder.fluidOutputs(byproduct);
        }

        // reg water takes longer to wash
        builder.copy()
            .fluidInputs(TierAcid.regWater.get())
            .addTo(recipeMap);

        // distill water is speedy mc-gee
        builder.duration(Math.max(1, builder.getDuration() / 4))
            .fluidInputs(TierAcid.distilWater.get())
            .addTo(recipeMap);
    }

    private static FluidStack getOreByproduct(Material oreType) {
        if (oreType == Materials.Naquadah) return liquid(Materials.EnrichedNaquadahGoo, 2 * INGOTS);
        if (oreType == Materials.NaquadahEnriched) return liquid(Materials.NaquadahGoo, 2 * INGOTS);
        if (oreType == Materials.Naquadria) return liquid(Materials.NaquadriaGoo, 2 * INGOTS);
        List<Material> byProducts = MaterialUtils.oreByProducts(oreType);
        if (byProducts.isEmpty()) return null;
        return MaterialLibAPI.findFluidStack(byProducts.get(0), FluidShapes.fluidMolten, (int) (1 * INGOTS));
    }

    // endregion ore duplication helpers

    private static FluidStack liquid(Material material, int amount) {
        return MaterialLibAPI.getFluidStack(material, FluidShapes.fluidGt, amount);
    }
}
