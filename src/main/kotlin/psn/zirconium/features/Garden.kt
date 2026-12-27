package psn.zirconium.features

import com.odtheking.odin.clickgui.settings.impl.ActionSetting
import com.odtheking.odin.clickgui.settings.impl.NumberSetting
import com.odtheking.odin.events.MessageEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.events.core.onReceive
import com.odtheking.odin.utils.handlers.schedule
import com.odtheking.odin.utils.modMessage
import com.odtheking.odin.utils.playSoundAtPlayer
import com.odtheking.odin.utils.setTitle
import com.odtheking.odin.utils.skyblock.Island
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
import net.minecraft.sounds.SoundEvents
import psn.zirconium.ZirconiumEntry
import psn.zirconium.utils.DynamicModule
import psn.zirconium.zcon

object Garden : DynamicModule(
    name = "Garden",
    description = "various garden stuff",
    category = ZirconiumEntry.zconCat,
    islands = listOf(Island.Garden)
) {
    private val minTimeChange by NumberSetting("Min Time Change",30,0..120,1,"")
    private val timerRegex = Regex("(Cooldown: )([0-9]+m)? ?([0-9]+s)?")
    private val pestRegex = Regex("^YUCK! [0-9] \uE07F Pest have spawned in Plot - [0-9]+!$")
    private val pestHud by TextHUD(
        "Pest HUD","",
        example = {"3m 24s Until Spawn"},
        line = {if(!subscribed)null else curString}
    )
    private val test by ActionSetting("Test Alert",""){
        announce()
    }
    fun announce(){
        setTitle("SWAP")
        modMessage("Swap Equipment",zcon)
        for(a in 1..5) {
            schedule(a*4){
                playSoundAtPlayer(SoundEvents.ANVIL_LAND,2f,1.5f-0.2f*a)
            }
        }
    }
    private var curString=""
    private var curTime=0
    private var timeDiff=0
    private var spawned=false
    private var announced=true
    private fun processTabList(tabListEntries:List<String>){
        tabListEntries.forEach {
            timerRegex.find(it)?.destructured?.let {(_,mins,secs) ->
                val newMins=mins.substringBefore("m").toIntOrNull()?:0
                val newSecs=secs.substringBefore("s").toIntOrNull()?:0
                val newTime=newMins*60+newSecs
                
                if(spawned){
                    if(newTime>0){
                        curTime=newTime
                        spawned=false
                    }
                }
                else{
                    if(newTime>curTime+minTimeChange){
                        timeDiff=newTime-curTime
                        curTime=newTime
                    }
                    else{
                        curTime=newTime
                    }
                }
                val adjustedTime=curTime-timeDiff
                
                if(adjustedTime>0){
                    val curSec=adjustedTime%60
                    val curMin=adjustedTime/60
                    curString="${curMin}m ${curSec}s Until Spawn"
                    if(announced)announced=false
                }
                else{
                    if(!announced) {
                        announced=true
                        announce()
                    }
                    if(curTime>0){
                        val curSec=curTime%60
                        val curMin=curTime/60
                        curString="READY (${curMin}m ${curSec}s)"
                    }
                    else{
                        curString="READY"
                    }
                }
                
            }
        }
    }
    init {
        onReceive<ClientboundPlayerInfoUpdatePacket> {
            val tabListEntries=entries().mapNotNull{it.displayName?.string}.ifEmpty {return@onReceive}
            processTabList(tabListEntries)
        }
        on<MessageEvent.Chat>{
            if(pestRegex.containsMatchIn(message)){
                spawned=true
                modMessage("spawned!",zcon)
            }
        }
    }
}