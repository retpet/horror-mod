package ua.denys.props;

import net.minecraft.block.BlockDoor;
import net.minecraft.block.material.Material;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumHand;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

@Mod.EventBusSubscriber(modid = HorrorProps.ID)
public class Locks extends WorldSavedData {
    private static final String NAME = "horrorprops_locks";
    private NBTTagCompound doors = new NBTTagCompound();

    public Locks(String name) { super(name); }

    @Override
    public void readFromNBT(NBTTagCompound tag) { doors = tag.getCompoundTag("doors"); }

    @Override
    public NBTTagCompound writeToNBT(NBTTagCompound tag) {
        tag.setTag("doors", doors);
        return tag;
    }

    private static Locks get(World world) {
        Locks data = (Locks) world.getPerWorldStorage().getOrLoadData(Locks.class, NAME);
        if (data == null) {
            data = new Locks(NAME);
            world.getPerWorldStorage().setData(NAME, data);
        }
        return data;
    }

    /** Нижня половина дверей або null, якщо це не двері. */
    private static BlockPos base(World world, BlockPos pos) {
        IBlockState state = world.getBlockState(pos);
        if (!(state.getBlock() instanceof BlockDoor)) return null;
        return state.getValue(BlockDoor.HALF) == BlockDoor.EnumDoorHalf.UPPER ? pos.down() : pos.toImmutable();
    }

    private static NBTTagCompound lock(World world, BlockPos base) {
        Locks data = get(world);
        String k = Long.toString(base.toLong());
        return data.doors.hasKey(k) ? data.doors.getCompoundTag(k) : null;
    }

    private static void toggle(World world, BlockPos base) {
        IBlockState state = world.getBlockState(base);
        ((BlockDoor) state.getBlock()).toggleDoor(world, base, !state.getValue(BlockDoor.OPEN));
    }

    private static void sound(World world, BlockPos pos, float pitch) {
        world.playSound(null, pos, SoundEvents.BLOCK_IRON_TRAPDOOR_CLOSE, SoundCategory.BLOCKS, 0.7F, pitch);
    }

    private static void set(World world, NBTTagCompound lock, BlockPos pos, boolean locked) {
        lock.setBoolean("locked", locked);
        if (locked && world.getBlockState(pos).getValue(BlockDoor.OPEN)) toggle(world, pos);
        get(world).markDirty();
        sound(world, pos, locked ? 0.8F : 1.4F);
    }

    static void unlock(World world, BlockPos pos) {
        BlockPos base = base(world, pos);
        if (base == null) return;
        NBTTagCompound lock = lock(world, base);
        if (lock != null && lock.getBoolean("locked")) {
            set(world, lock, base, false);
            if (!world.getBlockState(base).getValue(BlockDoor.OPEN)) toggle(world, base);
        }
    }

    static void enterCode(EntityPlayer player, BlockPos base, String code) {
        NBTTagCompound lock = lock(player.world, base);
        if (lock == null || !lock.getString("type").equals("code") || code.isEmpty()) return;
        if (lock.getString("secret").isEmpty()) {
            // пароль задається лише один раз
            lock.setString("secret", code);
            set(player.world, lock, base, true);
            PropBlock.say(player, "Пароль збережено. Замкнено.");
        } else if (lock.getString("secret").equals(code)) {
            set(player.world, lock, base, false);
            PropBlock.say(player, "Відімкнено");
        } else {
            sound(player.world, base, 0.5F);
            PropBlock.say(player, "Невірний код");
        }
    }

    @SubscribeEvent
    public static void onClick(PlayerInteractEvent.RightClickBlock event) {
        World world = event.getWorld();
        if (world.isRemote) return;
        BlockPos base = base(world, event.getPos());
        if (base == null) return;
        NBTTagCompound lock = lock(world, base);
        ItemStack held = event.getItemStack();
        boolean installing = held.getItem() == Things.LOCK_KEY || held.getItem() == Things.LOCK_CODE;
        boolean iron = world.getBlockState(base).getMaterial() == Material.IRON;
        if (lock == null && !installing) return;

        // вирішує замок, а не звичайне відкривання
        boolean vanilla = lock != null && !lock.getBoolean("locked") && !installing && !iron
                && !event.getEntityPlayer().isSneaking()
                && !(lock.getString("type").equals("code") && lock.getString("secret").isEmpty());
        if (vanilla) return;
        event.setCanceled(true);
        event.setCancellationResult(EnumActionResult.SUCCESS);
        if (event.getHand() == EnumHand.MAIN_HAND) use(world, base, lock, held, event.getEntityPlayer());
        for (BlockPos p : new BlockPos[] {base, base.up()}) {
            IBlockState s = world.getBlockState(p);
            world.notifyBlockUpdate(p, s, s, 2);
        }
    }

    private static void use(World world, BlockPos base, NBTTagCompound lock, ItemStack held, EntityPlayer player) {
        if (lock == null) {
            lock = new NBTTagCompound();
            if (held.getItem() == Things.LOCK_KEY) {
                String secret = held.hasDisplayName() ? held.getDisplayName() : "Замок " + (1000 + world.rand.nextInt(9000));
                lock.setString("type", "key");
                lock.setString("secret", secret);
                lock.setBoolean("locked", true);
                for (int i = 0; i < 3; i++) {
                    Things.give(player, new ItemStack(HorrorProps.KEY).setStackDisplayName(secret));
                }
                if (world.getBlockState(base).getValue(BlockDoor.OPEN)) toggle(world, base);
                PropBlock.say(player, "Замок встановлено, ти отримав 3 ключі: " + secret);
            } else {
                lock.setString("type", "code");
                Msg.open(player, Msg.PAD_DOOR, base, "new");
            }
            get(world).doors.setTag(Long.toString(base.toLong()), lock);
            get(world).markDirty();
            held.shrink(1);
            return;
        }
        boolean key = lock.getString("type").equals("key");
        boolean rightKey = key && held.getItem() == HorrorProps.KEY
                && held.getDisplayName().equals(lock.getString("secret"));

        if (!key && lock.getString("secret").isEmpty()) {
            Msg.open(player, Msg.PAD_DOOR, base, "new");
        } else if (lock.getBoolean("locked")) {
            if (rightKey) {
                set(world, lock, base, false);
                PropBlock.say(player, "Відімкнено");
            } else if (held.getItem() == Things.LOCKPICK) {
                int roll = world.rand.nextInt(100);
                sound(world, base, 1.8F);
                if (roll < 25) {
                    set(world, lock, base, false);
                    PropBlock.say(player, "Клац! Замок піддався.");
                } else if (roll < 45) {
                    held.shrink(1);
                    PropBlock.say(player, "Відмичка зламалася");
                } else {
                    PropBlock.say(player, "Ще трохи...");
                }
            } else if (!key) {
                Msg.open(player, Msg.PAD_DOOR, base, "");
            } else {
                sound(world, base, 0.5F);
                PropBlock.say(player, "Замкнено. Потрібен ключ.");
            }
        } else if (player.isSneaking() && (!key || rightKey)) {
            if (world.getBlockState(base).getValue(BlockDoor.OPEN)) toggle(world, base);
            set(world, lock, base, true);
            PropBlock.say(player, "Замкнено");
        } else {
            toggle(world, base);
        }
    }

    @SubscribeEvent
    public static void onBreak(BlockEvent.BreakEvent event) {
        World world = event.getWorld();
        BlockPos base = base(world, event.getPos());
        if (base == null || lock(world, base) == null) return;
        if (event.getPlayer().isCreative()) {
            get(world).doors.removeTag(Long.toString(base.toLong()));
            get(world).markDirty();
        } else {
            event.setCanceled(true);
        }
    }
}
