package psn.zirconium.features

import com.odtheking.odin.clickgui.settings.RenderableSetting.Companion.withDependency
import com.odtheking.odin.clickgui.settings.impl.*
import com.odtheking.odin.events.TickEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.modMessage
import psn.zirconium.ZirconiumEntry
import psn.zirconium.zcon

object ChatUtils: Module(
    name = "Chat Utils",
    description = "Copy Chat, Compact Chat, Etc",
    category = ZirconiumEntry.zconCat
) {
    @JvmStatic val timestamp by BooleanSetting("Include Time",false,"")
    @JvmStatic val noClear by BooleanSetting("Dont Clear Chat",false,"")
    @JvmStatic val infLines by BooleanSetting("No Chat Limit",false,"")
    @JvmStatic val noResetScroll by BooleanSetting("Dont Reset Scroll",false,"")
    
    init{
        on<TickEvent.End>{
            modMessage("sent",zcon)
        }
    }
    
    //--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//
    
    private val copycat by DropdownSetting("Copy", desc = "")
    @JvmStatic val copyChat by BooleanSetting("Copy Chat",false,"Copy hovered chat message to clipboard when you click it").withDependency { copycat }
    @JvmStatic val msgOnCopy by BooleanSetting("Message On Copy",false,"").withDependency { copycat }
    @JvmStatic val copyModifier by SelectorSetting("Copy Chat Modifier",Modifier.CONTROL,"").withDependency { copycat }
    @JvmStatic val formatRegex=Regex("§.")
    enum class Modifier{
        CONTROL,
        SHIFT,
        ALT,
        NONE
    }
    
    //--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//--//
    
    private val compactcat by DropdownSetting("Compact", desc = "")
    @JvmStatic val compact by BooleanSetting("Compact Chat",false,"").withDependency { compactcat }
    @JvmStatic val compactNumbers by BooleanSetting("Compact Numbers",false,"").withDependency { compactcat }
    @JvmStatic val numberRegex=Regex("[0-9.,]+")
    @JvmStatic val hideBlank by BooleanSetting("Hide Blank",false,"").withDependency { compactcat }
    @JvmStatic val separators by SelectorSetting("Separator Mode",Seperator.ALL,"").withDependency { compactcat }
    enum class Seperator{
        HIDE,
        COMPACT,
        ALL
    }
    private val advancedCat by DropdownSetting("Advanced Compact Settings",desc="")
    @JvmStatic val debug by BooleanSetting("Debug Messages",false,"").withDependency { advancedCat }
    @JvmStatic val cleanCutoff by NumberSetting("Clean Up Buffer Trigger",200,10..1000,10,"").withDependency { advancedCat }
    @JvmStatic val purgeCutoff by NumberSetting("Purge Buffer Trigger",40,2..200,1,"").withDependency { advancedCat }
    private val testAmt by NumberSetting("Test Exponent",0,0..10,1,"").withDependency { advancedCat }
    private val test by ActionSetting("Perform Test",""){
        for(i in 1..Math.powExact(10,testAmt)){
            modMessage(i,zcon)
        }
    }.withDependency { advancedCat }
    @JvmStatic fun logDebug(str:String,size:Int,newSize:Int){
        if(debug)modMessage("$str | $size -> $newSize",zcon)
    }
}