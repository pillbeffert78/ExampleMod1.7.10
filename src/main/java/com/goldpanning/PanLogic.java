package com.goldpanning;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemSpade;
import net.minecraft.item.ItemStack;

/** Shared rules for "can this player pan right now" and "pay the cost". */
public class PanLogic {

    public static boolean isMedia(ItemStack s) {
        if (s == null) return false;
        Item i = s.getItem();
        return i == Item.getItemFromBlock(Blocks.gravel) || i == Item.getItemFromBlock(Blocks.sand);
    }

    public static boolean isTool(ItemStack s) {
        return s != null && (s.getItem() instanceof ItemSpade || s.getItem() == GoldPanning.goldPan);
    }

    /** Slot of the first sand/gravel stack in the main inventory, or -1. */
    public static int findMedia(EntityPlayer p) {
        ItemStack[] inv = p.inventory.mainInventory;
        for (int i = 0; i < inv.length; i++) {
            if (isMedia(inv[i])) return i;
        }
        return -1;
    }

    public static boolean hasWaterBucket(EntityPlayer p) {
        ItemStack[] inv = p.inventory.mainInventory;
        for (int i = 0; i < inv.length; i++) {
            if (inv[i] != null && inv[i].getItem() == Items.water_bucket) return true;
        }
        return false;
    }

    /**
     * Method A: hold a shovel or Gold Pan, sand/gravel somewhere in the inventory.
     * Method B: hold sand/gravel, water bucket somewhere in the inventory.
     */
    public static boolean canStart(EntityPlayer p) {
        ItemStack held = p.getHeldItem();
        if (held == null) return false;
        if (isTool(held)) return findMedia(p) >= 0;
        if (isMedia(held)) return hasWaterBucket(p);
        return false;
    }

    /** Takes one sand/gravel (and a point of tool durability for method A). Server side. */
    public static boolean consume(EntityPlayer p) {
        ItemStack held = p.getHeldItem();
        if (held == null) return false;

        if (isTool(held)) {
            int slot = findMedia(p);
            if (slot < 0) return false;
            ItemStack media = p.inventory.mainInventory[slot];
            if (--media.stackSize <= 0) {
                p.inventory.mainInventory[slot] = null;
            }
            held.damageItem(1, p);
            if (held.stackSize <= 0) {
                p.inventory.setInventorySlotContents(p.inventory.currentItem, null);
            }
            return true;
        }

        if (isMedia(held) && hasWaterBucket(p)) {
            if (--held.stackSize <= 0) {
                p.inventory.setInventorySlotContents(p.inventory.currentItem, null);
            }
            return true;
        }
        return false;
    }
}
