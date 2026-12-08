package com.goldpanning;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.world.World;

import java.util.HashMap;
import java.util.Map;
import java.util.Queue;
import java.util.UUID;
import java.util.concurrent.ConcurrentLinkedQueue;

/** Server side: checks a finished mini-game and hands out the loot. */
public class PanServerHandler {

    public static class Job {
        final EntityPlayerMP player;
        final int x, y, z, perfect, good, miss;

        public Job(EntityPlayerMP player, int x, int y, int z, int perfect, int good, int miss) {
            this.player = player;
            this.x = x;
            this.y = y;
            this.z = z;
            this.perfect = perfect;
            this.good = good;
            this.miss = miss;
        }
    }

    public static final Queue<Job> JOBS = new ConcurrentLinkedQueue<Job>();

    /** A full game takes a few seconds; anything faster than this is not a real game. */
    private static final long MIN_MS_BETWEEN_GAMES = 2000L;

    private final Map<UUID, Long> lastGame = new HashMap<UUID, Long>();

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Job job;
        while ((job = JOBS.poll()) != null) {
            process(job);
        }
    }

    private void process(Job j) {
        EntityPlayerMP p = j.player;
        if (p == null || p.isDead) return;
        World w = p.worldObj;

        // sanity checks so a weird packet can't hand out free loot
        if (j.perfect < 0 || j.good < 0 || j.miss < 0) return;
        if (j.perfect + j.good + j.miss != GoldPanning.ROUNDS) return;

        if (!w.blockExists(j.x, j.y, j.z)) return;
        if (w.getBlock(j.x, j.y, j.z) != GoldPanning.panningTable) return;

        double dx = p.posX - (j.x + 0.5D);
        double dy = p.posY - (j.y + 0.5D);
        double dz = p.posZ - (j.z + 0.5D);
        if (dx * dx + dy * dy + dz * dz > 64.0D) return; // must be within 8 blocks

        long now = System.currentTimeMillis();
        Long last = lastGame.get(p.getUniqueID());
        if (last != null && now - last < MIN_MS_BETWEEN_GAMES) return;

        if (!PanLogic.consume(p)) return;
        lastGame.put(p.getUniqueID(), now);

        PanRewards.give(w, j.x, j.y, j.z, p, j.perfect, j.good, j.miss);
    }
}
