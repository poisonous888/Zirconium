package psn.zirconium.mixin;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import psn.zirconium.features.MiscFeatures;

@Mixin(value=FogRenderer.class, priority=1)
public abstract class FogRendererMixin{
    @Inject(method="setupFog",at=@At("HEAD"), cancellable=true)
    private void customFogSky(Camera camera,int renderDistanceInChunks,DeltaTracker deltaTracker,float darkenWorldAmount,ClientLevel level,CallbackInfoReturnable<FogData> cir){
        if(MiscFeatures.getCustomFog())cir.setReturnValue(MiscFeatures.newFogData());
    }
    
    
//    @Inject(method="computeFogColor",at=@At(value="HEAD"), cancellable=true)
//    private static void fogAndSkyColor(Camera camera, float partialTicks, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f dest, CallbackInfo ci){
//        if(!MiscFeatures.getCustomSkyColor())return;
//        final var col=MiscFeatures.getSkyColor();
//        dest.set(col.getRedFloat(),col.getGreenFloat(),col.getBlueFloat(), 1f);
//        ci.cancel();
//    }

}

//@Mixin(Camera.class)
//public abstract class FogCameraMixin{
//    @Inject(method="getFluidInCamera",at=@At("HEAD"), cancellable=true)
//    private static void noFog(CallbackInfoReturnable<FogType> cir){
//        if(!MiscFeatures.getNoLiquidFog())return;
//        cir.setReturnValue(FogType.NONE);
//    }
//}
