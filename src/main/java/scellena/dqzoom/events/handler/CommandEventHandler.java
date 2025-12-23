package scellena.dqzoom.events.handler;

import net.minecraft.command.CommandException;
import net.minecraft.command.CommandTP;
import net.minecraft.command.ICommandSender;
import net.minecraft.command.server.CommandTeleport;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import scellena.dqzoom.data.player.PlayerCapabilityProvider;
import scellena.dqzoom.data.player.PlayerDataHandler;

import java.util.Arrays;

public class CommandEventHandler {

    @SubscribeEvent
    public void onCommand(CommandEvent event){
        ICommandSender sender = event.getSender();
        System.out.println(event.getCommand().getName() + " " + Arrays.toString(event.getParameters()) + " " + event.getSender());
        if(sender instanceof EntityPlayer){
            EntityPlayer player = (EntityPlayer) sender;
            Vec3d vec = null;
            int dimension = player.dimension;
            try {
                if (event.getCommand().getName().equals("jtp")) {
                    vec = new Vec3d(Double.parseDouble(event.getParameters()[0]), Double.parseDouble(event.getParameters()[1]), Double.parseDouble(event.getParameters()[2]));
                    if(event.getParameters().length >= 4) dimension = Integer.parseInt(event.getParameters()[3]);
                }else if(event.getCommand() instanceof CommandTP && event.getParameters().length == 3){
                    vec = new Vec3d(Double.parseDouble(event.getParameters()[0]), Double.parseDouble(event.getParameters()[1]), Double.parseDouble(event.getParameters()[2]));
                }
                if(vec != null) {
                    PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(player);
                    data.zoomTick = 21;
                    data.zoomDestination = vec;
                    data.zoomDestinationDimension = dimension;
                    player.sendMessage(new TextComponentTranslation("zoom.cast", player.getDisplayName()));
                    event.setCanceled(true);
                }
            }catch (NumberFormatException e){
            }
        }
    }

    public boolean shouldActivateZoomFromCommand(EntityPlayer player){
        return !player.isCreative() && !player.isSpectator();
    }

}
