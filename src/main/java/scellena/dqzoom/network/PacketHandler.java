package scellena.dqzoom.network;

import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;
import scellena.dqzoom.Confiance5th;
import scellena.dqzoom.network.CPackets.*;

public class PacketHandler {

    public static SimpleNetworkWrapper INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(Confiance5th.MOD_ID);
    static int id = 0;

    public static void initPackets() {
        //クライアント側
        INSTANCE.registerMessage(PlayerDataSyncPacket.PacketSyncHandler.class, PlayerDataSyncPacket.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(EntityDataSyncPacket.PacketSyncHandler.class, EntityDataSyncPacket.class, id++, Side.CLIENT);
        INSTANCE.registerMessage(WorldDataSyncPacket.PacketSyncHandler.class, WorldDataSyncPacket.class, id++, Side.CLIENT);

        //サーバー側
    }

}