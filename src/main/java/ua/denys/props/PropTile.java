package ua.denys.props;

import net.minecraft.block.state.IBlockState;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class PropTile extends TileEntity {
    String msg = "";
    String code = "745";
    String key = "Підвал";

    @Override
    public void readFromNBT(NBTTagCompound tag) {
        super.readFromNBT(tag);
        if (tag.hasKey("msg")) msg = tag.getString("msg");
        if (tag.hasKey("code")) code = tag.getString("code");
        if (tag.hasKey("key")) key = tag.getString("key");
    }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        super.writeToNBT(tag);
        tag.setString("msg", msg);
        tag.setString("code", code);
        tag.setString("key", key);
        return tag;
    }

    @Override
    public boolean shouldRefresh(World world, BlockPos pos, IBlockState oldState, IBlockState newState) {
        return oldState.getBlock() != newState.getBlock();
    }
}
