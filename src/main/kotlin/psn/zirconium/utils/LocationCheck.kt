package psn.zirconium.utils

import com.odtheking.odin.events.LocationChangeEvent
import com.odtheking.odin.events.core.EventBus
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Category
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.modMessage
import com.odtheking.odin.utils.skyblock.Island
import com.odtheking.odin.utils.skyblock.LocationUtils
import psn.zirconium.features.MiscFeatures
import psn.zirconium.zcon

object LocationCheck {
    private val dynCache=mutableMapOf<Dyn,List<Island>>()
    fun registerDynamic(dyn:Dyn,islands:List<Island>){
        dynCache[dyn]=islands
        println("REGESTERED DYNAMIC THING $dyn WITH ISLANDS $islands")
    }
    init {
        on<LocationChangeEvent> {
            if(!MiscFeatures.dynamicLoading){
                dynCache.keys.forEach{
                    trySetSubbedStatus(it,true)
                }
                return@on
            }
            dynCache.forEach{
                trySetSubbedStatus(it.key,it.value.contains(LocationUtils.currentArea))
            }
        }
    }
    private fun trySetSubbedStatus(obj:Dyn,on:Boolean){
        if(on&&obj.isActive()){
            EventBus.subscribe(obj)
            obj.subscribed=true
            obj.getLoadedMessage()?.let{modMessage(it,zcon)}
        }
        else{
            EventBus.unsubscribe(obj)
            obj.subscribed=false
        }
    }
}
interface Dyn{
    fun isActive():Boolean
    fun getLoadedMessage():String?
    var subscribed:Boolean
}
abstract class DynamicObject:Dyn{
    //constructor(vararg islands:Island):this(islands.toList())
    override fun isActive()=true
    override var subscribed=false
    fun register(islands:List<Island>)=LocationCheck.registerDynamic(this,islands)
}
abstract class DynamicModule(
    name:String,
    description:String,
    category:Category,
    val islands:List<Island>
):Dyn,Module(
    name = name,
    description = description,
    category = category
){
    override fun isActive()=enabled
    override fun getLoadedMessage()="Loaded $name module"
    override var subscribed=false
    init {
        LocationCheck.registerDynamic(this,islands)
    }
}
