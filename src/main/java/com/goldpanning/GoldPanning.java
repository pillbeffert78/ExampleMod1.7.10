package com.goldpanning;

import cpw.mods.fml.common.FMLCommonHandler;
import cpw.mods.fml.common.Mod;
import cpw.mods.fml.common.Mod.EventHandler;
import cpw.mods.fml.common.SidedProxy;
import cpw.mods.fml.common.event.FMLInitializationEvent;
import cpw.mods.fml.common.event.FMLPreInitializationEvent;
import cpw.mods.fml.common.network.NetworkRegistry;
import cpw.mods.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import cpw.mods.fml.common.registry.GameRegistry;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.block.Block;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

@Mod(modid = GoldPanning.MODID, name = "Gold Panning", version = "1.0")
public class GoldPanning {
    public static final String MODID = "goldpanning";

    /** How many swishes the mini-game has. */
    public static final int ROUNDS = 4;

    @SidedProxy(clientSide = "com.goldpanning.ClientProxy", serverSide = "com.goldpanning.CommonProxy")
    public static CommonProxy proxy;

    public static SimpleNetworkWrapper network;

    public static Block panningTable;
    public static Item goldPan;

    @EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        panningTable = new BlockPanningTable();
        GameRegistry.registerBlock(panningTable, "panning_table");

        goldPan = new ItemPan();
        GameRegistry.registerItem(goldPan, "gold_pan");

        network = NetworkRegistry.INSTANCE.newSimpleChannel(MODID);
        network.registerMessage(PanResultPacket.Handler.class, PanResultPacket.class, 0, Side.SERVER);

        FMLCommonHandler.instance().bus().register(new PanServerHandler());
    }

    @EventHandler
    public void init(FMLInitializationEvent event) {
        // Panning Table: planks on top, iron + bowl in the middle, stick legs
        GameRegistry.addRecipe(new ItemStack(panningTable),
                "PPP",
                "IBI",
                "S S",
                'P', Blocks.planks,
                'I', Items.iron_ingot,
                'B', Items.bowl,
                'S', Items.stick);

        // Gold Pan: 2 iron ingots + bowl + stick (shapeless)
        GameRegistry.addShapelessRecipe(new ItemStack(goldPan),
                Items.iron_ingot, Items.iron_ingot, Items.bowl, Items.stick);
    }
}
