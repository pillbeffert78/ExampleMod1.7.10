package com.goldpanning;

import cpw.mods.fml.common.network.simpleimpl.IMessage;
import cpw.mods.fml.common.network.simpleimpl.IMessageHandler;
import cpw.mods.fml.common.network.simpleimpl.MessageContext;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;

/** Client -> server: "I finished the mini-game at this table with this many perfect/good/missed swishes". */
public class PanResultPacket implements IMessage {
    public int x, y, z;
    public int perfect, good, miss;

    public PanResultPacket() {
    }

    public PanResultPacket(int x, int y, int z, int perfect, int good, int miss) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.perfect = perfect;
        this.good = good;
        this.miss = miss;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        x = buf.readInt();
        y = buf.readInt();
        z = buf.readInt();
        perfect = buf.readByte();
        good = buf.readByte();
        miss = buf.readByte();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(x);
        buf.writeInt(y);
        buf.writeInt(z);
        buf.writeByte(perfect);
        buf.writeByte(good);
        buf.writeByte(miss);
    }

    public static class Handler implements IMessageHandler<PanResultPacket, IMessage> {
        @Override
        public IMessage onMessage(PanResultPacket m, MessageContext ctx) {
            // Network thread: just queue it, the server tick handles it safely.
            EntityPlayerMP player = ctx.getServerHandler().playerEntity;
            PanServerHandler.JOBS.add(new PanServerHandler.Job(player, m.x, m.y, m.z, m.perfect, m.good, m.miss));
            return null;
        }
    }
}
