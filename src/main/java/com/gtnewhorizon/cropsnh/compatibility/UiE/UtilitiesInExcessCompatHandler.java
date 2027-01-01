package com.gtnewhorizon.cropsnh.compatibility.UiE;

import net.minecraft.item.Item;
import net.minecraft.tileentity.TileEntity;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.oredict.OreDictionary;

import com.fouristhenumber.utilitiesinexcess.common.events.WateringCanEvent;
import com.gtnewhorizon.cropsnh.api.ICropStickTile;
import com.gtnewhorizon.cropsnh.blocks.BlockCropSticks;
import com.gtnewhorizon.cropsnh.utility.ModUtils;

import cpw.mods.fml.common.Optional;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

public class UtilitiesInExcessCompatHandler {

    @Optional.Method(modid = ModUtils.ModIDs.UtilitiesInExcess)
    public static void onRegisterEventHandlers() {
        if (!ModUtils.UtilitiesInExcess.isModLoaded()) return;
        MinecraftForge.EVENT_BUS.register(new WateringCanHandler());
    }

    @Optional.Method(modid = ModUtils.ModIDs.UtilitiesInExcess)
    public static void postInit() {
        if (!ModUtils.UtilitiesInExcess.isModLoaded()) return;

        allowCropStickInteraction("watering_can_basic");
        allowCropStickInteraction("watering_can_advanced");
        allowCropStickInteraction("watering_can_elite");
    }

    private static void allowCropStickInteraction(String itemName) {
        Item wateringCan = ModUtils.UtilitiesInExcess.getItemAllowNull(itemName);
        if (wateringCan != null) {
            BlockCropSticks.BLOCK_INTERACTION_WITH.add(wateringCan, OreDictionary.WILDCARD_VALUE);
        }
    }

    public static class WateringCanHandler {

        @Optional.Method(modid = ModUtils.ModIDs.UtilitiesInExcess)
        @SubscribeEvent
        public void onWateringCanEvent(WateringCanEvent event) {
            if (event.world.isRemote) return;

            int x = event.wateredBlock.getX();
            int y = event.wateredBlock.getY();
            int z = event.wateredBlock.getZ();
            TileEntity tileEntity = event.world.getTileEntity(x, y, z);
            if (tileEntity instanceof ICropStickTile cropStick) {
                cropStick.addWater(10, 99, 100, false);
            }
        }
    }
}
