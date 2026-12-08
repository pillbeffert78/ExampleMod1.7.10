package com.goldpanning;

import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.item.EntityXPOrb;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.EnumChatFormatting;
import net.minecraft.world.World;

import java.util.Random;

/** All the loot tables and funny events live here. Easy to tweak. */
public class PanRewards {

    private static final String[] SILLY_SOUNDS = {
            "mob.cat.meow", "mob.chicken.say", "random.burp", "mob.pig.say", "mob.villager.haggle"
    };
    private static final String[] SILLY_TEXT = {
            "The table meowed at you. Nobody knows why.",
            "The table clucked like a chicken.",
            "The table burped. Rude.",
            "The table oinked.",
            "The table muttered something in villager."
    };

    public static void give(World w, int x, int y, int z, EntityPlayer p, int perfect, int good, int miss) {
        Random r = w.rand;
        float q = (perfect * 2.0F + good) / (GoldPanning.ROUNDS * 2.0F); // 0.0 .. 1.0
        double ox = x + 0.5D, oy = y + 1.0D, oz = z + 0.5D;

        if (miss >= 3) {
            fail(w, p, r, ox, oy, oz);
            return;
        }

        float roll = r.nextFloat();
        float rare = 0.04F + 0.08F * q;     // 4% .. 12%
        float ingot = 0.12F + 0.23F * q;    // 12% .. 35%
        float iron = 0.10F;                 // 10%
        float junk = 0.20F - 0.12F * q;     // 20% .. 8%
        // the rest is gold nuggets (the common result)

        float c = rare;
        if (roll < c) {
            rareEvent(w, p, r, ox, oy, oz);
            return;
        }
        c += ingot;
        if (roll < c) {
            int n = 1 + ((q >= 0.75F && r.nextBoolean()) ? 1 : 0);
            w.playSoundEffect(ox, oy, oz, "random.orb", 0.8F, 1.0F);
            pop(w, ox, oy, oz, new ItemStack(Items.gold_ingot, n), p);
            say(p, EnumChatFormatting.GOLD, "Shiny! A gold ingot" + (n > 1 ? " (two!)" : "") + "!");
            return;
        }
        c += iron;
        if (roll < c) {
            w.playSoundEffect(ox, oy, oz, "random.pop", 0.6F, 0.8F);
            pop(w, ox, oy, oz, new ItemStack(Items.iron_ingot, 1), p);
            say(p, EnumChatFormatting.GRAY, "Meh, just some iron. Still useful.");
            return;
        }
        c += junk;
        if (roll < c) {
            junk(w, p, r, ox, oy, oz);
            return;
        }

        int n = 1 + r.nextInt(3) + perfect; // 1 .. 7
        w.playSoundEffect(ox, oy, oz, "random.pop", 0.7F, 1.2F);
        pop(w, ox, oy, oz, new ItemStack(Items.gold_nugget, n), p);
        say(p, EnumChatFormatting.YELLOW, "Found " + n + " gold nugget" + (n == 1 ? "" : "s") + "!");
    }

    // ------------------------------------------------------------------

    private static void junk(World w, EntityPlayer p, Random r, double ox, double oy, double oz) {
        ItemStack s;
        String msg;
        switch (r.nextInt(6)) {
            case 0:
                s = new ItemStack(Items.flint);
                msg = "A piece of flint. Sparks of joy.";
                break;
            case 1:
                s = new ItemStack(Items.clay_ball);
                msg = "A blob of clay. Not gold.";
                break;
            case 2:
                s = new ItemStack(Items.stick);
                msg = "A stick. Classic.";
                break;
            case 3:
                s = new ItemStack(Items.bone);
                msg = "A bone?! Who was panning here before you?";
                break;
            case 4:
                s = new ItemStack(Blocks.dirt);
                msg = "Dirt. You panned dirt.";
                break;
            default:
                s = new ItemStack(Items.rotten_flesh);
                msg = "Rotten flesh. Smells awful.";
                break;
        }
        w.playSoundEffect(ox, oy, oz, "random.pop", 0.5F, 0.7F);
        pop(w, ox, oy, oz, s, p);
        say(p, EnumChatFormatting.GRAY, msg);
    }

    private static void fail(World w, EntityPlayer p, Random r, double ox, double oy, double oz) {
        switch (r.nextInt(3)) {
            case 0: // slip, you get the gravel back
                w.playSoundEffect(ox, oy, oz, "random.splash", 1.0F, 1.0F);
                pop(w, ox, oy, oz, new ItemStack(Blocks.gravel), p);
                say(p, EnumChatFormatting.RED, "The pan slipped and everything splashed out!");
                break;
            case 1: // pan flips and throws gravel at you
                w.playSoundEffect(ox, oy, oz, "mob.villager.no", 1.0F, 1.0F);
                int n = 3 + r.nextInt(3);
                for (int i = 0; i < n; i++) {
                    throwAt(w, ox, oy, oz, new ItemStack(Blocks.gravel), p, r);
                }
                say(p, EnumChatFormatting.RED, "The pan flipped and threw gravel at you!");
                break;
            default:
                w.playSoundEffect(ox, oy, oz, "random.burp", 1.0F, 0.8F);
                pop(w, ox, oy, oz, new ItemStack(Blocks.dirt, 1 + r.nextInt(2)), p);
                say(p, EnumChatFormatting.RED, "Nothing but mud. Terrible swishing.");
                break;
        }
    }

    private static void rareEvent(World w, EntityPlayer p, Random r, double ox, double oy, double oz) {
        switch (r.nextInt(5)) {
            case 0: { // jackpot
                int n = 3 + r.nextInt(3);
                w.playSoundEffect(ox, oy, oz, "random.levelup", 1.0F, 1.0F);
                pop(w, ox, oy, oz, new ItemStack(Items.gold_ingot, n), p);
                w.spawnEntityInWorld(new EntityXPOrb(w, ox, oy, oz, 8));
                say(p, EnumChatFormatting.GOLD, "JACKPOT!!! " + n + " gold ingots!");
                break;
            }
            case 1: { // pan flips, gravel everywhere, a little gold hidden inside
                w.playSoundEffect(ox, oy, oz, "mob.villager.no", 1.0F, 1.3F);
                int n = 4 + r.nextInt(5);
                for (int i = 0; i < n; i++) {
                    throwAt(w, ox, oy, oz, new ItemStack(Blocks.gravel), p, r);
                }
                pop(w, ox, oy, oz, new ItemStack(Items.gold_nugget, 2 + r.nextInt(3)), p);
                say(p, EnumChatFormatting.AQUA, "The pan FLIPPED and launched gravel everywhere! (Some gold came along.)");
                break;
            }
            case 2: { // baby zombie pops out
                w.playSoundEffect(ox, oy, oz, "mob.zombie.say", 1.0F, 1.8F);
                EntityZombie z = new EntityZombie(w);
                z.setChild(true);
                z.setLocationAndAngles(ox, oy, oz, r.nextFloat() * 360.0F, 0.0F);
                z.setAttackTarget(p);
                w.spawnEntityInWorld(z);
                pop(w, ox, oy, oz, new ItemStack(Items.gold_nugget, 2 + r.nextInt(3)), p);
                say(p, EnumChatFormatting.GREEN, "A baby zombie popped out of the pan!");
                break;
            }
            case 3: { // silly sound
                int i = r.nextInt(SILLY_SOUNDS.length);
                w.playSoundEffect(ox, oy, oz, SILLY_SOUNDS[i], 1.2F, 1.0F);
                pop(w, ox, oy, oz, new ItemStack(Items.gold_ingot, 1 + r.nextInt(2)), p);
                say(p, EnumChatFormatting.LIGHT_PURPLE, SILLY_TEXT[i]);
                break;
            }
            default: { // gold fountain
                w.playSoundEffect(ox, oy, oz, "fireworks.launch", 1.0F, 1.0F);
                int n = 6 + r.nextInt(5);
                for (int i = 0; i < n; i++) {
                    spawn(w, ox, oy, oz, new ItemStack(Items.gold_nugget),
                            (r.nextDouble() - 0.5D) * 0.5D, 0.45D + r.nextDouble() * 0.3D, (r.nextDouble() - 0.5D) * 0.5D);
                }
                say(p, EnumChatFormatting.GOLD, "GOLD FOUNTAIN! It's raining nuggets!");
                break;
            }
        }
    }

    // ------------------------------------------------------------------

    private static void say(EntityPlayer p, EnumChatFormatting color, String msg) {
        p.addChatMessage(new ChatComponentText(color + msg));
    }

    /** Item hops out of the table gently toward the player. */
    private static void pop(World w, double x, double y, double z, ItemStack s, EntityPlayer p) {
        double dx = p.posX - x, dz = p.posZ - z;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.001D) len = 1.0D;
        spawn(w, x, y, z, s, dx / len * 0.12D, 0.25D, dz / len * 0.12D);
    }

    /** Item flies hard toward the player with some randomness. */
    private static void throwAt(World w, double x, double y, double z, ItemStack s, EntityPlayer p, Random r) {
        double dx = p.posX - x, dz = p.posZ - z;
        double len = Math.sqrt(dx * dx + dz * dz);
        if (len < 0.001D) len = 1.0D;
        spawn(w, x, y, z, s,
                dx / len * 0.35D + (r.nextDouble() - 0.5D) * 0.25D,
                0.3D + r.nextDouble() * 0.25D,
                dz / len * 0.35D + (r.nextDouble() - 0.5D) * 0.25D);
    }

    private static void spawn(World w, double x, double y, double z, ItemStack s, double mx, double my, double mz) {
        EntityItem e = new EntityItem(w, x, y, z, s);
        e.motionX = mx;
        e.motionY = my;
        e.motionZ = mz;
        e.delayBeforeCanPickup = 10;
        w.spawnEntityInWorld(e);
    }
}
