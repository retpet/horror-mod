package ua.denys.props;

import net.minecraft.block.state.IBlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetworkManager;
import net.minecraft.network.play.server.SPacketUpdateTileEntity;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PropTile extends TileEntity {
    String msg = "";
    String code = "745";
    String fuses = "112";
    boolean on, broken;
    int spare;
    ItemStack item = ItemStack.EMPTY;

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("msg")) msg = tag.getString("msg");
        if (tag.hasKey("code")) code = tag.getString("code");
        if (tag.hasKey("fuses")) fuses = tag.getString("fuses");
        on = tag.getBoolean("on");
        spare = tag.getInteger("spare");
        broken = tag.getBoolean("broken");
        item = new ItemStack(tag.getCompoundTag("item"));
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("msg", msg);
        tag.setString("code", code);
        tag.setString("fuses", fuses);
        tag.setBoolean("on", on);
        tag.setInteger("spare", spare);
        tag.setBoolean("broken", broken);
        tag.setTag("item", item.writeToNBT(new NBTTagCompound()));
        return tag;
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }

    @Override
    public NBTTagCompound getUpdateTag() {
        return writeToNBT(new NBTTagCompound());
    }

    @Override
    public SPacketUpdateTileEntity getUpdatePacket() {
        return new SPacketUpdateTileEntity(pos, 0, getUpdateTag());
    }

    @Override
    public void onDataPacket(NetworkManager net, SPacketUpdateTileEntity packet) {
        readFromNBT(packet.getNbtCompound());
    }
}
