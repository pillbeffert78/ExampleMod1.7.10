package com.goldpanning;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public class BlockPanningTable extends Block {

    @SideOnly(Side.CLIENT)
    private IIcon iconTop;
    @SideOnly(Side.CLIENT)
    private IIcon iconSide;

    public BlockPanningTable() {
        super(Material.wood);
        setHardness(2.0F);
        setResistance(5.0F);
        setStepSound(Block.soundTypeWood);
        setBlockName("panningTable");
        setCreativeTab(CreativeTabs.tabDecorations);
        // a bit shorter than a full block, like a table
        setBlockBounds(0.0F, 0.0F, 0.0F, 1.0F, 0.875F, 1.0F);
    }

    @Override
    public boolean isOpaqueCube() {
        return false;
    }

    @Override
    public boolean renderAsNormalBlock() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerBlockIcons(IIconRegister reg) {
        iconTop = reg.registerIcon(GoldPanning.MODID + ":panning_table_top");
        iconSide = reg.registerIcon(GoldPanning.MODID + ":panning_table_side");
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(int side, int meta) {
        return side == 1 ? iconTop : iconSide;
    }

    @Override
    public boolean onBlockActivated(World world, int x, int y, int z, EntityPlayer player,
                                    int side, float hitX, float hitY, float hitZ) {
        // The mini-game runs on the client. The server re-checks everything
        // when the result comes back (see PanServerHandler).
        if (world.isRemote) {
            if (PanLogic.canStart(player)) {
                GoldPanning.proxy.openPanningGui(x, y, z);
            } else {
                player.addChatMessage(new ChatComponentText(EnumChatFormatting.YELLOW
                        + "Hold a shovel or Gold Pan with sand/gravel in your inventory, "
                        + "or hold sand/gravel with a water bucket in your inventory."));
            }
        }
        return true;
    }
}
