package scellena.dqzoom.blocks.fluids;

import net.minecraft.entity.Entity;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fluids.Fluid;
import scellena.dqzoom.DQZoom;

import java.awt.*;

public abstract class CustomFluidBase extends Fluid {
    public CustomFluidBase(String fluidName, Color color) {
        super(fluidName, new ResourceLocation(DQZoom.MOD_ID, "block/fluids/" + fluidName + "_still"), new ResourceLocation(DQZoom.MOD_ID, "block/fluids/" + fluidName + "_flow"), color);
    }

    public void onEnter(Entity entity){

    }
}
