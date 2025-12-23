package scellena.dqzoom.events.handler;

import net.minecraft.command.CommandTP;
import net.minecraft.command.ICommandSender;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.event.CommandEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import scellena.dqzoom.data.player.PlayerCapabilityProvider;
import scellena.dqzoom.data.player.PlayerDataHandler;

import java.util.Arrays;

public class DamageEventHandler {

    @SubscribeEvent
    public void onDamage(LivingHurtEvent event){
        EntityLivingBase target = event.getEntityLiving();
        if(target instanceof EntityPlayer){
            PlayerDataHandler data = PlayerCapabilityProvider.getPlayerData(target);
            if(data.zoomStage != 0 && !event.getSource().getDamageType().equals("hit_ceiling")){
                event.setCanceled(true);
            }
        }
    }

}
