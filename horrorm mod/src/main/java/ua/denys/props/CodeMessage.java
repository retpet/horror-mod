package ua.denys.props;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.fml.common.network.ByteBufUtils;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class CodeMessage implements IMessage {
    private BlockPos pos;
    private String code;

    public CodeMessage() {}
    public CodeMessage(BlockPos pos, String code) { this.pos = pos; this.code = code; }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeLong(pos.toLong());
        ByteBufUtils.writeUTF8String(buf, code);
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        pos = BlockPos.fromLong(buf.readLong());
        code = ByteBufUtils.readUTF8String(buf);
    }

    public static class Handler implements IMessageHandler<CodeMessage, IMessage> {
        @Override
        public IMessage onMessage(CodeMessage m, MessageContext ctx) {
            EntityPlayerMP player = ctx.getServerHandler().player;
            player.getServerWorld().addScheduledTask(() -> {
                if (!player.world.isBlockLoaded(m.pos) || player.getDistanceSq(m.pos) > 64) return;
                TileEntity te = player.world.getTileEntity(m.pos);
                if (!(te instanceof PropTile) || !(te.getBlockType() instanceof PropBlock)) return;
                PropTile tile = (PropTile) te;
                if (tile.code.equals(m.code)) {
                    PropBlock.say(player, tile.msg.isEmpty() ? "Відчинено" : tile.msg);
                    ((PropBlock) te.getBlockType()).activate(player.world, m.pos);
                } else {
                    PropBlock.say(player, "Невірний код");
                }
            });
            return null;
        }
    }
}
