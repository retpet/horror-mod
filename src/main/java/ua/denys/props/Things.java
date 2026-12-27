package ua.denys.props;

import java.util.Random;
import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.Item;
import net.minecraft.item.ItemDoor;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;

public class Things {
    public static class PropDoor extends BlockDoor {
        Item item;

        PropDoor(String name, Material material) {
            super(material);
            setRegistryName(HorrorProps.ID, name);
            setUnlocalizedName(HorrorProps.ID + "." + name);
            setHardness(3.0F);
        }

        @Override
        public ItemStack getItem(World world, BlockPos pos, IBlockState state) {
            return new ItemStack(item);
        }

        @Override
        public Item getItemDropped(IBlockState state, Random rand, int fortune) {
            return state.getValue(HALF) == EnumDoorHalf.UPPER ? Items.AIR : item;
        }
    }

    static final Block[] DOORS = {
        new PropDoor("entrance_door", Material.IRON), new PropDoor("flat_door", Material.WOOD)
    };

    private static <T extends Item> T setup(T item, String name) {
        item.setRegistryName(HorrorProps.ID, name);
        item.setUnlocalizedName(HorrorProps.ID + "." + name);
        item.setCreativeTab(HorrorProps.TAB);
        return item;
    }

    private static Item door(int i) {
        PropDoor block = (PropDoor) DOORS[i];
        block.item = setup(new ItemDoor(block), block.getRegistryName().getResourcePath());
        return block.item;
    }

    static final Item LOCK_KEY = setup(new Item(), "lock_key");
    static final Item LOCK_CODE = setup(new Item(), "lock_code");
    static final Item LOCKPICK = setup(new Item(), "lockpick").setMaxStackSize(16);
    static final Item FUSE = setup(new Item(), "fuse").setMaxStackSize(16);
    static final Item WIRE = setup(new Item(), "wire").setMaxStackSize(16);
    static final Item SCREWDRIVER = setup(new Item(), "screwdriver").setMaxStackSize(1);
    static final Item RFID = setup(new Item(), "rfid_key").setMaxStackSize(1);
    static final Item CARD = setup(new Item(), "card").setMaxStackSize(1);
    static final Item CANDY = setup(new ItemFood(2, false), "candy");

    static final Item[] ITEMS = {
        LOCK_KEY, LOCK_CODE, LOCKPICK, CANDY, FUSE, WIRE, SCREWDRIVER, RFID, CARD, door(0), door(1),
        setup(new Remote(), "remote"),
        setup(new Paper("МІСЬКІ НОВИНИ|"), "newspaper"),
        setup(new Paper("ЗНИК ЕЛЕКТРИК!|Віктор вийшов на виклик|до будинку номер сім|і не повернувся додому.|Сусіди кажуть: він утік.|Але гроші на місці.|Голова будинку мовчить.|Хто чув стукіт у підвалі?|Дзвоніть до редакції."), "newspaper_1993")
    };

    public static class Paper extends Item {
        private final String start;

        Paper(String start) { this.start = start; setMaxStackSize(1); }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (!world.isRemote && hand == EnumHand.MAIN_HAND) {
                NBTTagCompound tag = stack.getTagCompound();
                String text = tag != null && tag.hasKey("text") ? tag.getString("text") : start;
                Msg.open(player, Msg.PAPER, player.getPosition(), (player.isCreative() ? "1" : "0") + text);
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
    }

    /** Пульт ведучого: присядь і клацни по щитку, потім клацай у повітря. */
    public static class Remote extends Item {
        Remote() { setMaxStackSize(1); }

        @Override
        public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand,
                EnumFacing side, float x, float y, float z) {
            TileEntity te = world.getTileEntity(pos);
            if (!(te instanceof PropTile)) return EnumActionResult.PASS;
            if (!world.isRemote) {
                NBTTagCompound tag = new NBTTagCompound();
                tag.setLong("meter", pos.toLong());
                player.getHeldItem(hand).setTagCompound(tag);
                PropBlock.say(player, "Пульт прив'язано до щитка");
            }
            return EnumActionResult.SUCCESS;
        }

        @Override
        public ActionResult<ItemStack> onItemRightClick(World world, EntityPlayer player, EnumHand hand) {
            ItemStack stack = player.getHeldItem(hand);
            if (!world.isRemote && stack.hasTagCompound()) {
                BlockPos pos = BlockPos.fromLong(stack.getTagCompound().getLong("meter"));
                TileEntity te = world.isBlockLoaded(pos) ? world.getTileEntity(pos) : null;
                if (te instanceof PropTile && te.getBlockType() instanceof PropBlock) {
                    ((PropTile) te).broken = true;
                    char[] f = ((PropTile) te).fuses.toCharArray();
                    f[world.rand.nextInt(3)] = '2';
                    ((PropTile) te).fuses = new String(f);
                    ((PropBlock) te.getBlockType()).update(world, pos, (PropTile) te);
                    PropBlock.say(player, "Щиток зламано");
                } else {
                    PropBlock.say(player, "Щиток задалеко або його прибрали");
                }
            }
            return new ActionResult<>(EnumActionResult.SUCCESS, stack);
        }
    }

    static int find(EntityPlayer p, Item item) {
        for (int i = 0; i < 36; i++) {
            if (p.inventory.getStackInSlot(i).getItem() == item) return i;
        }
        return -1;
    }

    static void openMeter(EntityPlayer p, BlockPos pos, PropTile t) {
        Msg.open(p, Msg.FUSES, pos, t.fuses + (t.on ? "1" : "0") + (t.broken ? "1" : "0") + t.spare);
    }

    static void meter(EntityPlayer p, BlockPos pos, PropTile t, String action) {
        int colon = action.indexOf(':');
        int slot = colon < 0 ? -1 : Integer.parseInt(action.substring(colon + 1));
        ItemStack held = slot >= 0 && slot < 36 ? p.inventory.getStackInSlot(slot) : ItemStack.EMPTY;
        if (action.equals("w")) {
            t.on = !t.on;
        } else if (action.startsWith("p")) {
            if (held.getItem() == FUSE && t.spare < 16) {
                held.shrink(1);
                t.spare++;
            } else if (t.spare > 0) {
                t.spare--;
                give(p, new ItemStack(FUSE));
            }
        } else if (action.startsWith("s")) {
            int i = action.charAt(1) - '0';
            if (i < 0 || i > 2) return;
            char[] f = t.fuses.toCharArray();
            if (f[i] == '0') {
                if (held.getItem() != FUSE) {
                    PropBlock.say(p, "Спершу вибери запобіжник в інвентарі");
                    return;
                }
                held.shrink(1);
                f[i] = '1';
            } else {
                if (t.on) {
                    PropBlock.say(p, "Спершу вимкни живлення!");
                    return;
                }
                if (f[i] == '1') give(p, new ItemStack(FUSE));
                f[i] = '0';
            }
            t.fuses = new String(f);
        }
        ((PropBlock) t.getBlockType()).update(p.world, pos, t);
        openMeter(p, pos, t);
    }

    static void give(EntityPlayer player, ItemStack stack) {
        if (!player.inventory.addItemStackToInventory(stack)) player.dropItem(stack, false);
    }

    static void sell(EntityPlayer player, ItemStack held) {
        if (held.getItem() == Items.EMERALD && held.getCount() >= 5) {
            held.shrink(5);
            give(player, new ItemStack(CANDY, 3));
            PropBlock.say(player, "Ось твої цукерки!");
        } else if (held.getItem() == Items.GLASS_BOTTLE) {
            held.shrink(1);
            give(player, new ItemStack(Items.EMERALD));
            PropBlock.say(player, "Пляшку прийнято: +1");
        } else {
            PropBlock.say(player, "Цукерки: 5 смарагдів. Пляшка: 1 смарагд.");
            return;
        }
        player.world.playSound(null, player.getPosition(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.BLOCKS, 1F, 1F);
    }

    private static BlockPos ringAt;
    private static World ringWorld;
    private static long ringUntil;

    static void ring(EntityPlayerMP caller, BlockPos pos, String number) {
        if (number.equals("rfid")) {
            if (find(caller, RFID) < 0 && find(caller, CARD) < 0) {
                PropBlock.say(caller, "Потрібен домофонний ключ");
                return;
            }
            for (BlockPos door : BlockPos.getAllInBox(pos.add(-5, -3, -5), pos.add(5, 3, 5))) {
                Locks.unlock(caller.world, door);
            }
            PropBlock.say(caller, "Пік! Відчинено");
            return;
        }
        if (!number.equals("13")) {
            PropBlock.say(caller, "Ніхто не відповідає...");
            return;
        }
        ringAt = pos;
        ringWorld = caller.world;
        ringUntil = caller.world.getTotalWorldTime() + 600;
        for (EntityPlayerMP p : caller.getServer().getPlayerList().getPlayers()) {
            PropBlock.say(p, "Дзвонить домофон! Візьми слухавку телефону.");
            p.world.playSound(null, p.getPosition(), SoundEvents.BLOCK_NOTE_BELL, SoundCategory.BLOCKS, 1F, 1F);
        }
    }

    /** Телефон відповідає на домофон і відмикає двері поруч із ним. */
    static boolean answer(EntityPlayer player) {
        if (player.world != ringWorld || player.world.getTotalWorldTime() > ringUntil) return false;
        ringUntil = 0;
        for (BlockPos p : BlockPos.getAllInBox(ringAt.add(-5, -3, -5), ringAt.add(5, 3, 5))) {
            Locks.unlock(player.world, p);
        }
        PropBlock.say(player, "Ти відчинив двері під'їзду");
        return true;
    }
}
