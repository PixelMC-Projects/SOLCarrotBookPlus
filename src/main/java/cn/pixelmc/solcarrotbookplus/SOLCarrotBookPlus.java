package cn.pixelmc.solcarrotbookplus;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod(SOLCarrotBookPlus.MOD_ID)
public final class SOLCarrotBookPlus {
    public static final String MOD_ID = "solcarrotbookplus";

    public SOLCarrotBookPlus() {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            MinecraftForge.EVENT_BUS.register(FoodBookClientHandler.class);
        }
    }
}
