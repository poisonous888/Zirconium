package psn.zirconium.mixin;

import org.redlance.dima_dencep.mods.rrls.config.HideType;
import org.redlance.dima_dencep.mods.rrls.config.impl.FallbackConfigImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(FallbackConfigImpl.class)
public class RrlsMixin{
    @Inject(method="hideType",at=@At("HEAD"), cancellable=true)
    private void hideOnStartToo(CallbackInfoReturnable<HideType> cir){
        cir.setReturnValue(HideType.ALL);
    }
}