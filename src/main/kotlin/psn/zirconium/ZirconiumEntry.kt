package psn.zirconium

import com.odtheking.odin.clickgui.ClickGUI
import com.odtheking.odin.clickgui.ui.Panel
import com.odtheking.odin.config.ModuleConfig
import com.odtheking.odin.events.core.EventBus
import com.odtheking.odin.features.Category
import com.odtheking.odin.features.ModuleManager
import com.odtheking.odin.features.impl.render.ClickGUIModule
import com.odtheking.odin.features.impl.render.ClickGUIModule.PanelData
import com.odtheking.odin.utils.modMessage
import net.fabricmc.api.ClientModInitializer
import net.minecraft.network.Connection
import psn.zirconium.features.*
import psn.zirconium.utils.LocationCheck
import psn.zirconium.utils.UpdateCheck

object ZirconiumEntry: ClientModInitializer {
    val modules by lazy {
        listOf(
            CustomCommands,
            Garden,
            MiscFeatures,
            GuiHighlight,
            //StaticWaypoints,
            HeldItemRender,
            //MouseLock,
            Lag,
            HideArmor,
            DropUtils,
            ChatRules,
            ChatUtils,
            PacketChecker,
            Zoom,
            FastFuse,
            CryptAlert,
            //Rift,
            //Timers,
            BersCone,
            Scatha,
            PostEffect,
            Mining,
        )
    }
    override fun onInitializeClient() {
        println("Zirconium has entered the chat")
        ModuleManager.registerModules(ModuleConfig("Zirconium.json"),*modules.filter{it !is AsyncSave}.toTypedArray())
        modules.filter{it is AsyncSave}.forEach{ModuleManager.registerModules((it as AsyncSave).configUnique,it)}
        listOf(
            UpdateCheck(),
            LocationCheck,
        ).forEach{EventBus.subscribe(it)}
    }
    val zconCat=Category.custom("Zirconium",860,10)
    @JvmStatic var connection: Connection?=null
    val zconClickGUI: ClickGUI by lazy {
        ClickGUI(modules.groupBy { it.category }.map { (category, modules) ->
            val data=ClickGUIModule.panelSetting.getOrPut(category.name) { PanelData(category.x, category.y) }
            Panel(category, modules, data)
        })
    }
    val combinedClickGUI: ClickGUI by lazy {
        ClickGUI(ModuleManager.modules.values.groupBy { it.category }.map { (category, modules) ->
            val data=ClickGUIModule.panelSetting.getOrPut(category.name) { PanelData(category.x, category.y) }
            Panel(category, modules, data)
        })
    }
}
fun modMessageJava(msg:String){
    modMessage(msg,zcon)
}
interface AsyncSave {
    val configUnique:ModuleConfig
}
const val zcon="§4Zcon §8»§r "
