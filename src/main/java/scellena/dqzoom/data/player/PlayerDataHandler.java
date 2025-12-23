package scellena.dqzoom.data.player;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.SharedMonsterAttributes;
import net.minecraft.entity.ai.attributes.AttributeModifier;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTBase;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.WorldServer;
import scellena.dqzoom.entities.EntitySkillUtils;
import scellena.dqzoom.network.CPackets.PlayerDataSyncPacket;
import scellena.dqzoom.network.PacketHandler;
import scellena.dqzoom.util.SkillUtils;
import scellena.dqzoom.util.SoundsHandler;
import scellena.dqzoom.util.Utilities;
import scellena.dqzoom.util.dimension.DimensionHelper;

public class PlayerDataHandler {

    public EntityPlayer owner;
    boolean reserveUpdate = true;

    public final int inf = 1000000007;

    public boolean initializedFlag = false;

    public static final int dataVersion = 0;

    public Vec3d zoomDestination = null;
    public int zoomDestinationDimension = 0;
    public long zoomTick = 0;
    public int zoomStage = 0;

    public PlayerDataHandler(){

    }

    public void setOwner(EntityPlayer player){
        owner = player;
        update();
    }

    public NBTTagCompound getNBT(){
        NBTTagCompound nbt = new NBTTagCompound();
        nbt.setInteger("version", dataVersion);

        nbt.setInteger("stage", zoomStage);
        if(zoomDestination != null) {
            nbt.setDouble("x", zoomDestination.x);
            nbt.setDouble("y", zoomDestination.y);
            nbt.setDouble("z", zoomDestination.z);
        }
        nbt.setInteger("dim", zoomDestinationDimension);
        return nbt;
    }

    public void readNBT(NBTBase nbtin){
        if(nbtin instanceof NBTTagCompound){
            NBTTagCompound nbt = (NBTTagCompound) nbtin;
            if(nbt.hasKey("version")) {
                int version = nbt.getInteger("version");

                if(version != dataVersion){
                    adjustVersion(version);
                }

                zoomStage = nbt.getInteger("stage");
                zoomDestination = new Vec3d(nbt.getDouble("x"), nbt.getDouble("y"), nbt.getDouble("z"));
                zoomDestinationDimension = nbt.getInteger("dim");

                initializedFlag = true;
            }else{
                reset();
            }
        }
    }

    //アップデートする
    public void adjustVersion(int oldVersion){
    }

    public void reset(){
        update();
    }

    public void syncCapability(){
        if(owner != null && !owner.world.isRemote){
            PlayerDataSyncPacket packet = new PlayerDataSyncPacket(owner);
            ((WorldServer)(owner.world)).getEntityTracker().getTrackingPlayers(owner).forEach(p -> {
                if(p instanceof EntityPlayerMP){
                    PacketHandler.INSTANCE.sendTo(packet, (EntityPlayerMP) p);
                }
            });
            if(owner instanceof EntityPlayerMP){
                PacketHandler.INSTANCE.sendTo(packet, (EntityPlayerMP) owner);
            }
        }
    }

    public void onTick(){
        if(reserveUpdate){
            if(!owner.isDead && !owner.world.isRemote){
                reserveUpdate = false;
                syncCapability();
            }
        }

        zoomTick--;
        if(owner != null){
            if(zoomTick == 20){
                SkillUtils.playSoundFromServer(owner.world, owner.getPositionVector(), SoundsHandler.SPELL, SoundCategory.PLAYERS, 1, 1);
                SkillUtils.spawnParticleCircle(owner.world, owner.getPositionVector(), EnumParticleTypes.VILLAGER_HAPPY, 1.0);
                SkillUtils.spawnParticleCircle(owner.world, owner.getPositionVector(), EnumParticleTypes.END_ROD, 0.8);
            }
            if(zoomTick == 0){
                SkillUtils.playSoundFromServer(owner.world, owner.getPositionVector(), SoundsHandler.ZOOM, SoundCategory.PLAYERS, 1, 1);
                zoomStage = 1;
                update();
            }
            if(zoomStage == 1 || zoomStage == 2){
                SkillUtils.spawnParticleFromServer(owner.world, owner.getPositionVector().add(0, -2.0, 0), EnumParticleTypes.END_ROD, 20, 0.4, 0.4, 0.4, 0.01);
                SkillUtils.spawnParticleFromServer(owner.world, owner.getPositionVector().add(0, -2.0, 0), EnumParticleTypes.CRIT_MAGIC, 50, 0.4, 0.4, 0.4, 0.01);
            }

            if(zoomStage == 1){
                //ルーラ
                owner.addVelocity(0, (10.0 - owner.motionY) * 0.1, 0);
                if(Utilities.isGround(owner.world, owner.getPositionVector().add(0, 1.8, 0))){
                    SkillUtils.playSoundFromServer(owner.world, owner.getPositionVector(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 1, 0.5F);
                    owner.attackEntityFrom(new DamageSource("hit_ceiling"), 2);
                    zoomStage = 3;
                }
            }

            if(zoomStage == 1 && owner.getPositionVector().y >= 320) {
                if(zoomDestination != null) {
                    if(owner.dimension != zoomDestinationDimension) {
                        for (int i = 255; i >= 0; i--) {
                            Vec3d vec = new Vec3d(zoomDestination.x, i, zoomDestination.z);
                            if (Utilities.isGround(owner.world, vec) || i == 0) {
                                DimensionHelper.placePlayerOnFixedCoordinate(owner, zoomDestinationDimension, vec.add(0, 40, 0));
                                break;
                            }
                        }
                    }else if(zoomDestinationDimension == 1){
                        DimensionHelper.placePlayerOnFixedCoordinate(owner, zoomDestinationDimension, zoomDestination.add(0, 40 + Math.max(64 - zoomDestination.y, 0), 0));
                    }else{
                        DimensionHelper.placePlayerOnFixedCoordinate(owner, zoomDestinationDimension, zoomDestination.add(0, 40, 0));
                    }
                    owner.addVelocity(0, owner.motionY * -1, 0);
                    zoomStage = 2;
                }else{
                    zoomStage = 0;
                }
                update();
            }

            if(zoomStage == 2){
                for(int i=255; i>=0; i--){
                    Vec3d vec = new Vec3d(zoomDestination.x, i, zoomDestination.z);
                    if(Utilities.isGround(owner.world, vec) || i == 0){
                        SkillUtils.spawnParticleCircle(owner.world, vec.add(0, 1, 0), EnumParticleTypes.VILLAGER_HAPPY, 1.0);
                        SkillUtils.spawnParticleCircle(owner.world, vec.add(0, 1, 0), EnumParticleTypes.END_ROD, 0.8);
                        if(vec.distanceTo(owner.getPositionVector()) < 8) {
                            owner.addVelocity(0, - 0.10 - owner.motionY * 0.85, 0);
                            owner.fallDistance = 0;
                        }
                        break;
                    }
                }
            }

            if(zoomStage >= 2 && (owner.onGround || owner.getPositionVector().y < 0)){
                zoomStage = 0;
            }
        }
    }

    public void update(){
        reserveUpdate = true;
    }

}
