package psn.zirconium.features

import com.github.stivais.commodore.Commodore
import com.odtheking.odin.OdinMod
import com.odtheking.odin.clickgui.settings.RenderableSetting.Companion.withDependency
import com.odtheking.odin.clickgui.settings.impl.*
import com.odtheking.odin.events.core.onReceive
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.Colors
import net.minecraft.client.renderer.fog.FogData
import net.minecraft.network.protocol.common.ClientboundResourcePackPushPacket
import net.minecraft.network.protocol.common.ServerboundResourcePackPacket
import net.minecraft.world.effect.MobEffects
import psn.zirconium.ZirconiumEntry
import psn.zirconium.utils.onCommand

object MiscFeatures : Module(
    name = "Misc Features",
    description = "Random small stuff that dosent need a dedicated module",
    category = ZirconiumEntry.zconCat
) {
    val updateNotif by BooleanSetting("Update Notification",true,"reminds you to update")
    
    val loadCat by DropdownSetting("Load",desc="")
    private val noPackPush by BooleanSetting("No Server Packs",false,"disables servers downloading and forcing a resource pack").withDependency { loadCat }
    private val noRequiredPacks by BooleanSetting("No Required Packs",false,"you can remove any resource pack you want, just dont remove the minecraft pack ;}").withDependency { loadCat }
    @JvmStatic val noLoadingScreen by BooleanSetting("No Loading Screen",false,"disables the loading screen ").withDependency { loadCat }
    val dynamicLoading by BooleanSetting("Dynamic Module Loading",true,"dynamically loads island specific modules").withDependency { loadCat }
    @JvmStatic val overrideOdin by BooleanSetting("Merge Config",true,"makes zcon show in odin's config").withDependency { loadCat }
    @JvmStatic val canRemovePacks get()= noRequiredPacks&&loaded
    var loaded=false
    
    val gameCat by DropdownSetting("Gameplay",desc="")
    @JvmStatic val closeSign by BooleanSetting("Close Sign On Enter", false,"closes Sign GUI's When The Enter Key Is Pressed").withDependency { gameCat }
    @JvmStatic val noRawInput by BooleanSetting("Disable Raw Input", false,"disabled raw input, making mouse movement respect acceleration").withDependency { gameCat }
    @JvmStatic val invertHotbarScroll by BooleanSetting("Invert Hotbar Scroll", false,"flips the scrolling direction of the hotbar with the scroll wheel").withDependency { gameCat }
    @JvmStatic val noMicroSlop by BooleanSetting("No Microslop",false,"cleans up the title and pause menu").withDependency { gameCat }
    @JvmStatic val titleText by StringSetting("Title Text","Hello World!",desc="cleans up the title and pause menu", placeholder = "").withDependency { gameCat && noMicroSlop }
//    private val trimCommandOnFail by BooleanSetting("Trim commands on fail",false,"when a command fails, removes the last character and tries again until it succeeds or the command is empty")
//    private val maxTrim by NumberSetting("Max Trim",1,1,10,1,"").withDependency { trimCommandOnFail }
//    private val trimCmdDelay by NumberSetting("Trim Delay",5,0,20,1,"").withDependency { trimCommandOnFail }
//    private val comFailReg=Regex("^Unknown command\\. Type \"/help\" for help\\. \\('([a-zA-Z0-9 ]+)'\\)$")
    
    val fogSkyCat by DropdownSetting("Sky and Fog",desc="")
    @JvmStatic val customFog by BooleanSetting("Custom Fog",false,"").withDependency { fogSkyCat }
    @JvmStatic val customFogLimit by BooleanSetting("Max Fog Distance",false,"").withDependency { fogSkyCat && customFog }
    private val fogLimit by NumberSetting("Fog Distance",50f,0..200,1,"").withDependency { fogSkyCat && customFog && customFogLimit }
    private val skyColor by ColorSetting("Sky Color",Colors.MINECRAFT_AQUA,false,"").withDependency { fogSkyCat }
    @JvmStatic val noSky by BooleanSetting("No Sky Effects",false,"").withDependency { fogSkyCat }
    @JvmStatic val fullBright by BooleanSetting("Fullbright",false,"").withDependency { fogSkyCat }
    @JvmStatic val lightColor by ColorSetting("Light Color",Colors.WHITE,false,"").withDependency { fogSkyCat&&fullBright }
    
    val fogData=FogData()
    @JvmStatic fun newFogData():FogData{
        fogData.color.set(skyColor.redFloat,skyColor.greenFloat,skyColor.blueFloat,1f)
        val dist=when{
            mc.player?.hasEffect(MobEffects.BLINDNESS)==true->5f
            mc.player?.hasEffect(MobEffects.DARKNESS)==true->15f
            customFogLimit->fogLimit
            else->69420f
        }
        fogData.environmentalStart = dist
        fogData.environmentalEnd = 0f
        fogData.renderDistanceStart = dist
        fogData.renderDistanceEnd = 0f
        fogData.skyEnd = 100f
        fogData.cloudEnd = 100f
        return fogData
    }
    
    val visualCat by DropdownSetting("Visual",desc="")
    @JvmStatic val diagonalWalk by BooleanSetting("Diagonal Backwards Walk",false,"1.8.9 backwards walking").withDependency { visualCat }
    @JvmStatic val customCapePhysics by BooleanSetting("Cape Physics",false,"1.8.9 adjacent cape physics").withDependency { visualCat }
    @JvmStatic val noRecipeBook by BooleanSetting("No Recipe Book",false,"removes recipe book from inv").withDependency { visualCat }
    @JvmStatic val noPotionEffects by BooleanSetting("No Potion Effects",false,"removes the potion effect display from the inventory and the main hud").withDependency { visualCat }
    @JvmStatic val noBreakParticles by BooleanSetting("No Block Break Particles",false,"removes the particles when breaking blocks").withDependency { visualCat }
    
    init {
        onCommand {
            Commodore("zcon","zirconium"){
                runs {
                    mc.schedule {
                        mc.setScreenAndShow(
                            if(overrideOdin) ZirconiumEntry.combinedClickGUI
                            else ZirconiumEntry.zconClickGUI
                        )
                    }
                }
            }
        }
        onReceive<ClientboundResourcePackPushPacket>{
            if(!noPackPush)return@onReceive
            val connection=mc.player?.connection?.connection?:ZirconiumEntry.connection
            if(connection==null){
                OdinMod.logger.error("Zcon: Unable To Reciprocate Resource Pack Packet: Connection Is Null")
                return@onReceive
            }
            connection.send(
                    ServerboundResourcePackPacket(id,ServerboundResourcePackPacket.Action.ACCEPTED)
            )
            connection.send(
                ServerboundResourcePackPacket(id,ServerboundResourcePackPacket.Action.DOWNLOADED)
            )
            connection.send(
                ServerboundResourcePackPacket(id,ServerboundResourcePackPacket.Action.SUCCESSFULLY_LOADED)
            )
            it.cancel()
        }
    }
//    private object CmdFailCheck{
//        var timeout=0
//        init {
//            on<ChatPacketEvent>{
//                val cmd=comFailReg.find(value)?.groups[1]?.value?.dropLast(1)?:return@on
//                schedule(trimCmdDelay,true){sendCommand(cmd)}
//                timeout=trimCmdDelay
//            }
//            on<TickEvent.Server>{
//                if(timeout==-1)EventBus.unsubscribe(this)
//                timeout--
//            }
//        }
//    }
}
