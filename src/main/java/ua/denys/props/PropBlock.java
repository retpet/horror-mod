package ua.denys.props;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockHorizontal;
import net.minecraft.block.material.Material;
import net.minecraft.block.properties.PropertyBool;
import net.minecraft.block.state.BlockFaceShape;
import net.minecraft.block.state.BlockStateContainer;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.IBlockAccess;
import net.minecraft.world.World;

public class PropBlock extends BlockHorizontal {
    public static final PropertyBool POWERED = PropertyBool.create("powered");
    private final String name;
    private final double x1, y1, z1, x2, y2, z2;

    public PropBlock(String name, int x1, int y1, int z1, int x2, int y2, int z2) {
        super(Material.WOOD);
        this.name = name;
        this.x1 = x1 / 16.0; this.y1 = y1 / 16.0; this.z1 = z1 / 16.0;
        this.x2 = x2 / 16.0; this.y2 = y2 / 16.0; this.z2 = z2 / 16.0;
        setRegistryName(HorrorProps.ID, name);
        setUnlocalizedName(HorrorProps.ID + "." + name);
        setCreativeTab(HorrorProps.TAB);
        setHardness(1.0F);
        setDefaultState(blockState.getBaseState()
                .withProperty(FACING, EnumFacing.NORTH).withProperty(POWERED, false));
    }

    @Override
    protected BlockStateContainer createBlockState() {
        return new BlockStateContainer(this, FACING, POWERED);
    }

    @Override
    public IBlockState getStateFromMeta(int meta) {
        return getDefaultState().withProperty(FACING, EnumFacing.getHorizontal(meta & 3))
                .withProperty(POWERED, (meta & 4) != 0);
    }

    @Override
    public int getMetaFromState(IBlockState state) {
        return state.getValue(FACING).getHorizontalIndex() | (state.getValue(POWERED) ? 4 : 0);
    }

    @Override
    public IBlockState getStateForPlacement(World world, BlockPos pos, EnumFacing side, float hx,
            float hy, float hz, int meta, EntityLivingBase placer, EnumHand hand) {
        return getDefaultState().withProperty(FACING, placer.getHorizontalFacing().getOpposite());
    }

    @Override
    public AxisAlignedBB getBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        switch (state.getValue(FACING)) {
            case EAST:  return new AxisAlignedBB(1 - z2, y1, x1, 1 - z1, y2, x2);
            case SOUTH: return new AxisAlignedBB(1 - x2, y1, 1 - z2, 1 - x1, y2, 1 - z1);
            case WEST:  return new AxisAlignedBB(z1, y1, 1 - x2, z2, y2, 1 - x1);
            default:    return new AxisAlignedBB(x1, y1, z1, x2, y2, z2);
        }
    }

    @Override
    public AxisAlignedBB getCollisionBoundingBox(IBlockState state, IBlockAccess world, BlockPos pos) {
        boolean solid = name.equals("phone") || name.equals("counter") || name.equals("register");
        return solid ? getBoundingBox(state, world, pos) : NULL_AABB;
    }

    @Override public boolean isOpaqueCube(IBlockState state) { return false; }
    @Override public boolean isFullCube(IBlockState state) { return false; }

    public BlockFaceShape getBlockFaceShape(IBlockAccess world, IBlockState state, BlockPos pos, EnumFacing face) {
        return BlockFaceShape.UNDEFINED;
    }

    @Override public boolean hasTileEntity(IBlockState state) { return true; }
    @Override public TileEntity createTileEntity(World world, IBlockState state) { return new PropTile(); }

    @Override
    public boolean onBlockActivated(World world, BlockPos pos, IBlockState state, EntityPlayer player,
            EnumHand hand, EnumFacing side, float hx, float hy, float hz) {
        if (name.equals("rug")) return false;
        if (world.isRemote || hand != EnumHand.MAIN_HAND) return true;
        TileEntity te = world.getTileEntity(pos);
        if (!(te instanceof PropTile)) return true;
        PropTile tile = (PropTile) te;
        ItemStack held = player.getHeldItem(hand);

        if (name.equals("keypad")) {
            Msg.open(player, Msg.PAD_BLOCK, pos, "");
        } else if (name.equals("intercom")) {
            Msg.open(player, Msg.INTERCOM, pos, "");
        } else if (name.equals("meter")) {
            if (tile.broken) Msg.open(player, Msg.WIRES, pos, "");
            else Msg.open(player, Msg.FUSES, pos, (tile.fuseA ? "1" : "0") + (tile.fuseB ? "1" : "0"));
        } else if (name.equals("counter")) {
            if (tile.item.isEmpty() && !held.isEmpty()) {
                tile.item = held.splitStack(1);
            } else if (!tile.item.isEmpty() && held.isEmpty()) {
                player.setHeldItem(hand, tile.item);
                tile.item = ItemStack.EMPTY;
            }
            tile.markDirty();
            world.notifyBlockUpdate(pos, state, state, 3);
        } else if (name.equals("register")) {
            Things.sell(player, held);
        } else if (name.equals("phone") && Things.answer(player)) {
            return true;
        } else {
            if (!tile.msg.isEmpty()) say(player, tile.msg);
            pulse(world, pos);
        }
        return true;
    }

    @Override
    public void breakBlock(World world, BlockPos pos, IBlockState state) {
        TileEntity te = world.getTileEntity(pos);
        if (te instanceof PropTile && !((PropTile) te).item.isEmpty()) {
            spawnAsEntity(world, pos, ((PropTile) te).item);
        }
        super.breakBlock(world, pos, state);
    }

    static void say(EntityPlayer player, String text) {
        player.sendStatusMessage(new TextComponentString(text), true);
    }

    /** Редстоун-сигнал на 2 секунди. */
    void pulse(World world, BlockPos pos) {
        power(world, pos, true);
        world.scheduleUpdate(pos, this, 40);
    }

    /** Щиток дає сигнал, поки ввімкнені обидва запобіжники. */
    void update(World world, BlockPos pos, PropTile tile) {
        if (tile.broken) { tile.fuseA = false; tile.fuseB = false; }
        tile.markDirty();
        power(world, pos, tile.fuseA && tile.fuseB);
    }

    private void power(World world, BlockPos pos, boolean on) {
        IBlockState state = world.getBlockState(pos);
        world.setBlockState(pos, state.withProperty(POWERED, on), 3);
        world.notifyNeighborsOfStateChange(pos, this, false);
        // сигнал і крізь блок за щитком
        world.notifyNeighborsOfStateChange(pos.offset(state.getValue(FACING).getOpposite()), this, false);
        world.playSound(null, pos, SoundEvents.BLOCK_LEVER_CLICK, SoundCategory.BLOCKS, 1F, 0.7F);
    }

    @Override
    public void updateTick(World world, BlockPos pos, IBlockState state, Random rand) {
        if (state.getValue(POWERED)) {
            if (!name.equals("meter")) power(world, pos, false);
        }
    }

    @Override
    public int getStrongPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return state.getValue(POWERED) && side == state.getValue(FACING) ? 15 : 0;
    }

    @Override public boolean canProvidePower(IBlockState state) { return true; }

    @Override
    public int getWeakPower(IBlockState state, IBlockAccess world, BlockPos pos, EnumFacing side) {
        return state.getValue(POWERED) ? 15 : 0;
    }
}
