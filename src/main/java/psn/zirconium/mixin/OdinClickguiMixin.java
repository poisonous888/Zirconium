package psn.zirconium.mixin;
import com.odtheking.odin.OdinMod;
import com.odtheking.odin.clickgui.ClickGUI;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import psn.zirconium.ZirconiumEntry;
import psn.zirconium.features.MiscFeatures;

// i never wanted it to come to this ...
@Mixin(value = OdinMod.class, remap = false)
public class OdinClickguiMixin{
    @Inject(method = {"getClickGUI"}, at = @At(value = "HEAD"), cancellable=true)
    private void combinedConfig(CallbackInfoReturnable<ClickGUI> cir) {
        if(MiscFeatures.getOverrideOdin()) cir.setReturnValue(ZirconiumEntry.INSTANCE.getCombinedClickGUI());
    }
}
