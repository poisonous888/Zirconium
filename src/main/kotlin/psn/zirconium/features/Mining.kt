package psn.zirconium.features

import com.odtheking.odin.clickgui.settings.impl.ActionSetting
import com.odtheking.odin.clickgui.settings.impl.BooleanSetting
import com.odtheking.odin.events.LocationChangeEvent
import com.odtheking.odin.events.MessageEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.events.core.onReceive
import com.odtheking.odin.features.Module
import com.odtheking.odin.utils.alert
import com.odtheking.odin.utils.handlers.schedule
import com.odtheking.odin.utils.modMessage
import com.odtheking.odin.utils.noControlCodes
import com.odtheking.odin.utils.sendCommand
import com.odtheking.odin.utils.skyblock.Island
import com.odtheking.odin.utils.skyblock.LocationUtils
import net.minecraft.network.chat.Component
import net.minecraft.network.protocol.game.ClientboundPlayerInfoUpdatePacket
import psn.zirconium.ZirconiumEntry
import psn.zirconium.utils.DynamicObject

object Mining : Module(
    name = "Mining",
    description = "ability stuff, shaft announce",
    category = ZirconiumEntry.zconCat,
) {
    val abilityAlert by BooleanSetting("Ability Alert",true,"exactly what it sounds like")
    val shaftAnnounce by BooleanSetting("Announce Shaft",false,"")
    val corpseCoords by BooleanSetting("Corpse Coords",false,"sends your coordinates when you open a corpse")
    
    val pickReg=Regex("(Mining Speed Boost|Pickobulus|Tunnel Vision|Maniac Miner|Gemstone Infusion|Sheer Force) is now available!")
    val pickEndReg=Regex("Your (Mining Speed Boost|Tunnel Vision|Maniac Miner|Gemstone Infusion|Sheer Force) has expired!")
    val corpseClickedReg=Regex("(LAPIS|UMBER|TUNGSTEN) CORPSE LOOT!")
    val corpseTabReg=Regex("(Lapis|Umber|Tungsten): NOT LOOTED")
    val mineshaftScoreboardReg=Regex("\\d\\d?/\\d\\d?/\\d\\d [a-zA-Z\\d]+ ([A-Z_\\d]+)")
    
    var dirty=false
    var lapis=0
    var umber=0
    var tung=0
    
    val t by ActionSetting("testtsts","") {
        modMessage(getScoreboardText())
        modMessage(getScoreboardText().map {it.getString(100)})
    }
    
    init {
        CorpseCoordsObj.register(listOf(Island.Mineshaft))
        on<MessageEvent.Chat>{
            if(abilityAlert){
                if(pickReg.containsMatchIn(message)) alert("§4Ability")
                if(pickEndReg.containsMatchIn(message)) alert("§aAbility Over")
            }
        }
        on<LocationChangeEvent>{
            if(!LocationUtils.isCurrentArea(Island.Mineshaft))return@on
            lapis=0
            umber=0
            tung=0
            dirty=true
        }
    }
    object CorpseCoordsObj:DynamicObject(){
        override fun isActive():Boolean=enabled
        override fun getLoadedMessage()="Entered Mineshaft"
        init {
            on<MessageEvent.Chat>{
                if(corpseCoords) corpseClickedReg.find(message)?.destructured?.let{ (type)->
                    val p=mc.player?.position()
                    sendCommand("pc ${type.lowercase()} @ x:${p?.x?.toInt()}, y:${p?.y?.toInt()}, z:${p?.z?.toInt()}")
                }
            }
            onReceive<ClientboundPlayerInfoUpdatePacket> {
                if(!shaftAnnounce)return@onReceive
                val tabListEntries=entries().mapNotNull{it.displayName?.string}.ifEmpty {return@onReceive}
                processTabList(tabListEntries)
            }
        }
    }
    private fun processTabList(tabListEntries:List<String>){
        tabListEntries.forEach {
            corpseTabReg.find(it)?.destructured?.let {(type) ->
                when(type){
                    "Lapis"->lapis++
                    "Umber"->umber++
                    "Tungsten"->tung++
                }
                modMessage("L$lapis U$umber T$tung")
                if(dirty){
                    dirty=false
                    scheduleSend()
                }
            }
        }
    }
    private fun scheduleSend(){
        schedule(5,true){
            var type="Unknown"
            getScoreboardText().forEach{
                mineshaftScoreboardReg.find(it.getString(100).noControlCodes)?.destructured?.let{(t)->
                    type=t
                }
            }
            sendCommand("pc Mineshaft $type ${if(lapis>0)"${lapis}l " else ""}${if(umber>0) "${umber}u " else ""}${if(tung>0) "${tung}t " else ""}")
        }
    }
    fun getScoreboardText():List<Component>{
        val scoreboard=mc.connection?.scoreboard()?:return listOf()
        val lines=mutableListOf<Component>()
        scoreboard.trackedPlayers.forEach {player ->
            val player=scoreboard.getPlayerTeam(player.scoreboardName)
            player?.displayName?.let{lines.add(it)}
            player?.playerPrefix?.let{lines.add(it)}
            player?.playerSuffix?.let{lines.add(it)}
        }
        return lines
    }
}
