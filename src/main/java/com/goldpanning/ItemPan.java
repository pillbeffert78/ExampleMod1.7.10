package com.goldpanning;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.List;

public class ItemPan extends Item {

    public ItemPan() {
        setUnlocalizedName("goldPan");
        setTextureName(GoldPanning.MODID + ":gold_pan");
        setMaxStackSize(1);
        setMaxDamage(128);
        setCreativeTab(CreativeTabs.tabTools);
    }

    @Override
    @SideOnly(Side.CLIENT)
    @SuppressWarnings({"unchecked", "rawtypes"})
    public void addInformation(ItemStack stack, EntityPlayer player, List list, boolean advanced) {
        list.add("Right-click a Panning Table");
        list.add("with sand or gravel in your inventory.");
    }
}
