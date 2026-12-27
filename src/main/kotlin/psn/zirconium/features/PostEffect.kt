package psn.zirconium.features

import com.github.stivais.commodore.Commodore
import com.github.stivais.commodore.utils.GreedyString
import com.odtheking.odin.clickgui.settings.impl.ActionSetting
import com.odtheking.odin.clickgui.settings.impl.BooleanSetting
import com.odtheking.odin.clickgui.settings.impl.ListSetting
import com.odtheking.odin.events.LevelEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.handlers.schedule
import com.odtheking.odin.utils.modMessage
import net.minecraft.resources.Identifier
import psn.zirconium.ZirconiumEntry
import psn.zirconium.utils.onCommand
import psn.zirconium.zcon

object PostEffect : Module(
    name = "Post Effects",
    description = "super secret!",
    category = ZirconiumEntry.zconCat
) {
    //TODO readd save
    val currentActive by ListSetting("Current Active",mutableListOf<String>())
    
    val reapply by BooleanSetting("Reapply",false,"reapply posteffects on world change")
    //val save by BooleanSetting("Save Changes To Reapply",false,"saves modifications to your active posteffects to the reapply list")
    val saveCur by ActionSetting("Save Current",""){
        currentActive.clear()
        currentActive.addAll(getActive())
        //config?.save()
    }
    
    val randomize by BooleanSetting("Random",false,"adds a random posteffect on world change")
    val random by ActionSetting("Add Random",""){
        add(getAvailable().random())
    }
    
    val debug by BooleanSetting("Debug Messages",false,"")
    
    
    
    
    
    
    init {
        onCommand { postEffectCommand }
        on<LevelEvent.Load>{
            schedule(1,true){
                if(reapply)addAll(currentActive)
                if(randomize)add(getAvailable().random())
            }
        }
    }
    
    fun set(post:String){
        if(!getAvailable().contains(post)){
            if(debug)modMessage("Posteffect $post does not exist",zcon)
            if(debug)modMessage("for a full list of avalable effects, run /posteffects list",zcon)
        }
        val identifier=parsePostEffect(post)?:return
        mc.player?.setActivePostEffects(listOf(identifier))
//        if(save){
//            currentActive.clear()
//            currentActive.add(post)
//            config?.save()
//        }
        if(debug)modMessage("Set posteffect to $post",zcon)
    }
    fun add(post:String){
        if(!getAvailable().contains(post)){
            if(debug)modMessage("Posteffect $post does not exist",zcon)
            if(debug)modMessage("for a full list of avalable effects, run /posteffects list",zcon)
        }
        val identifier=parsePostEffect(post)?:return
        mc.player?.activePostEffects?.add(identifier)
//        if(save){
//            currentActive.add(post)
//            config?.save()
//        }
        if(debug)modMessage("Added posteffect $post",zcon)
    }
    fun addAll(posts:List<String>){
        posts.forEach{ add(it) }
    }
    fun remove(post:String){
        if(!getAvailable().contains(post)){
            if(debug)modMessage("Posteffect $post does not exist",zcon)
            if(debug)modMessage("for a full list of avalable effects, run /posteffects list",zcon)
        }
        val identifier=parsePostEffect(post)?:return
        mc.player?.activePostEffects?.remove(identifier)
//        if(save){
//            currentActive.remove(post)
//            config?.save()
//        }
        if(debug)modMessage("Removed posteffect $post",zcon)
    }
    fun clear(){
        mc.player?.setActivePostEffects(listOf())
//        if(save){
//            currentActive.clear()
//            config?.save()
//        }
        if(debug)modMessage("Cleared posteffects",zcon)
    }
    
    fun getAvailable():List<String>{
        return mc.shaderManager.availablePostEffects.map{it.toLanguageKey().replace('.',':')}.toList()
    }
    fun getActive():List<String>{
        return mc.player?.activePostEffects?.map{it.toLanguageKey().replace('.',':')}?.toList()?:listOf()
    }
    fun parsePostEffect(post:String):Identifier?{
        val identifier=Identifier.tryParse(post)
        if(identifier==null){
            if(debug)modMessage("Couldent find posteffect $post",zcon)
        }
        return identifier
    }
    
    
    
    val postEffectCommand=Commodore("posteffects"){
        runs{
            modMessage("Adds or removes posteffects",zcon)
        }
        literal("list").executable{
            runs{
                modMessage("Avalable posteffects:",zcon)
                getAvailable().forEach {
                    modMessage(it,"")
                }
            }
        }
        literal("set").executable{
            param("posteffect")
            runs{
                postEffect:GreedyString -> set(postEffect.string)
                
            }
        }
        literal("add").executable{
            param("posteffect")
            runs{
                postEffect:GreedyString -> add(postEffect.string)
            }
        }
        literal("remove").executable{
            param("posteffect")
            runs{
                postEffect:GreedyString -> remove(postEffect.string)
            }
        }
        literal("clear").executable{
            runs{
                clear()
            }
        }
    }
}