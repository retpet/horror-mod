package ua.denys.props;

import net.minecraft.block.Block;
import net.minecraft.block.BlockDoor;
import net.minecraft.client.renderer.block.statemap.StateMap;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.item.Item;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.ModelRegistryEvent;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.fml.relauncher.Side;

@Mod(modid = HorrorProps.ID, name = "Horror Props", version = "1.0")
@Mod.EventBusSubscriber(modid = HorrorProps.ID)
public class HorrorProps {
    public static final String ID = "horrorprops";

    @Mod.Instance(ID)
    public static HorrorProps instance;

    public static SimpleNetworkWrapper net;

    public static final CreativeTabs TAB = new CreativeTabs(ID) {
        @Override
        public ItemStack getTabIconItem() {
            return new ItemStack(KEY);
        }
    };

    public static final Item KEY = new Item().setRegistryName(ID, "key")
            .setUnlocalizedName(ID + ".key").setMaxStackSize(1).setCreativeTab(TAB);

    private static final PropBlock[] BLOCKS = {
        new PropBlock("clock", 2, 2, 14, 14, 14, 16),
        new PropBlock("phone", 3, 0, 4, 13, 7, 13),
        new PropBlock("meter", 3, 2, 12, 13, 15, 16),
        new PropBlock("rug", 0, 0, 0, 16, 1, 16),
        new PropBlock("photo", 3, 3, 15, 13, 13, 16),
        new PropBlock("keypad", 4, 4, 14, 12, 13, 16),
        new PropBlock("intercom", 4, 2, 14, 12, 15, 16),
        new PropBlock("register", 2, 0, 3, 14, 9, 13),
        new PropBlock("counter", 0, 0, 0, 16, 14, 16)
    };

    @SidedProxy(clientSide = "ua.denys.props.ClientProxy", serverSide = "ua.denys.props.CommonProxy")
    public static CommonProxy proxy;

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        GameRegistry.registerTileEntity(PropTile.class, new ResourceLocation(ID, "prop"));
        net = NetworkRegistry.INSTANCE.newSimpleChannel(ID);
        net.registerMessage(Msg.Server.class, Msg.class, 0, Side.SERVER);
        net.registerMessage(Msg.Client.class, Msg.class, 1, Side.CLIENT);
        proxy.init();
    }

    @SubscribeEvent
    public static void blocks(RegistryEvent.Register<Block> event) {
        event.getRegistry().registerAll(BLOCKS);
        event.getRegistry().registerAll(Things.DOORS);
    }

    @SubscribeEvent
    public static void items(RegistryEvent.Register<Item> event) {
        event.getRegistry().register(KEY);
        event.getRegistry().registerAll(Things.ITEMS);
        for (PropBlock block : BLOCKS) {
            event.getRegistry().register(new ItemBlock(block).setRegistryName(block.getRegistryName()));
        }
    }

    @Mod.EventBusSubscriber(modid = ID, value = Side.CLIENT)
    public static class Models {
        @SubscribeEvent
        public static void models(ModelRegistryEvent event) {
            model(KEY);
            for (Item item : Things.ITEMS) model(item);
            for (Block door : Things.DOORS) {
                ModelLoader.setCustomStateMapper(door, new StateMap.Builder().ignore(BlockDoor.POWERED).build());
            }
            for (PropBlock block : BLOCKS) model(Item.getItemFromBlock(block));
        }

        private static void model(Item item) {
            ModelLoader.setCustomModelResourceLocation(item, 0,
                    new ModelResourceLocation(item.getRegistryName(), "inventory"));
        }
    }
}
