package psn.zirconium.utils

import net.fabricmc.loader.api.FabricLoader
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin

class MixinCheck:IMixinConfigPlugin{
    // register new mod requirements for mixins here
    // "class name with path" to listOf("mod id")
    val mixinNameMap = mapOf(
        "psn.zirconium.mixin.RrlsMixin" to listOf("rrls")
    )
    
    fun isLoaded(name:String):Boolean{
        return FabricLoader.getInstance().isModLoaded(name)
    }
    override fun shouldApplyMixin(targetClassName:String?,mixinClassName:String?):Boolean {
        mixinNameMap.getOrDefault(mixinClassName!!,null)?.forEach{
            println("Zcon mixin '$mixinClassName' requires mod '$it'")
            if(!isLoaded(it)) {
                println("- not loaded")
                return false
            }
            else{
                println("- loaded")
            }
            
        }
        return super.shouldApplyMixin(targetClassName,mixinClassName)
    }
}