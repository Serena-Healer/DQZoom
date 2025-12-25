package scellena.dqzoom.util;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import scellena.dqzoom.DQZoom;

@SideOnly(Side.CLIENT)
public class SoundsHandler {

    public static SoundEvent SPELL;
    public static SoundEvent ZOOM;

    public static void init(){
        SPELL = registerSound("spell");
        ZOOM = registerSound("zoom");
    }

    public static SoundEvent registerSound(String name){
        ResourceLocation location = new ResourceLocation(DQZoom.MOD_ID,name);
        SoundEvent event = new SoundEvent(location);
        event.setRegistryName(location);
        ForgeRegistries.SOUND_EVENTS.register(event);
        return event;
    }

}
