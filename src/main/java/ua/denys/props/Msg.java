package ua.denys.props;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.EnumHand;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class Msg implements IMessage {
    // екрани (сервер -> гравець)
    static final int PAD_DOOR = 1, PAD_BLOCK = 2, INTERCOM = 3, FUSES = 4, WIRES = 5, PAPER = 6;
    // дії (гравець -> сервер), 1-3 збігаються з екранами
    static final int FUSE = 4, REPAIR = 5, SAVE_PAPER = 6;

    private int type;
    private BlockPos pos;
    private String data;

    public Msg() {}
    public Msg(int type, BlockPos pos, String data) { this.type = type; this.pos = pos; this.data = data; }

    static void open(EntityPlayer p, int gui, BlockPos pos, String data) {
        HorrorProps.net.sendTo(new Msg(gui, pos, data), (EntityPlayerMP) p);
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(type);
        buf.writeLong(pos.toLong());
        ByteBufUtils.writeUTF8String(buf, data);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        type = buf.readInt();
        pos = BlockPos.fromLong(buf.readLong());
        data = ByteBufUtils.readUTF8String(buf);
    }

    public static class Client implements IMessageHandler<Msg, IMessage> {
        @Override
        public IMessage onMessage(Msg m, MessageContext ctx) {
            HorrorProps.proxy.open(m.type, m.pos, m.data);
            return null;
        }
    }

    public static class Server implements IMessageHandler<Msg, IMessage> {
        @Override
        public IMessage onMessage(Msg m, MessageContext ctx) {
            EntityPlayerMP p = ctx.getServerHandler().player;
            p.getServerWorld().addScheduledTask(() -> handle(p, m));
            return null;
        }
    }

    static void handle(EntityPlayerMP p, Msg m) {
        if (m.type == SAVE_PAPER) {
            ItemStack stack = p.getHeldItem(EnumHand.MAIN_HAND);
            if (!p.isCreative() || !(stack.getItem() instanceof Things.Paper) || m.data.length() > 800) return;
            NBTTagCompound tag = stack.hasTagCompound() ? stack.getTagCompound() : new NBTTagCompound();
            tag.setString("text", m.data);
            stack.setTagCompound(tag);
            return;
        }
        if (!p.world.isBlockLoaded(m.pos) || p.getDistanceSq(m.pos) > 64) return;
        if (m.type == PAD_DOOR) {
            Locks.enterCode(p, m.pos, m.data);
            return;
        }
        TileEntity te = p.world.getTileEntity(m.pos);
        if (!(te instanceof PropTile)) return;
        PropTile tile = (PropTile) te;
        PropBlock block = (PropBlock) te.getBlockType();
        if (m.type == PAD_BLOCK) {
            if (tile.code.equals(m.data)) block.pulse(p.world, m.pos);
            PropBlock.say(p, tile.code.equals(m.data) ? "Відчинено" : "Невірний код");
        } else if (m.type == INTERCOM) {
            Things.ring(p, m.pos, m.data);
        } else if (m.type == FUSE) {
            Things.meter(p, m.pos, tile, m.data);
        } else if (m.type == REPAIR && tile.broken
                && Things.find(p, Things.SCREWDRIVER) >= 0 && Things.find(p, Things.WIRE) >= 0) {
            p.inventory.getStackInSlot(Things.find(p, Things.WIRE)).shrink(1);
            tile.broken = false;
            block.update(p.world, m.pos, tile);
            Things.openMeter(p, m.pos, tile);
        }
    }
}
