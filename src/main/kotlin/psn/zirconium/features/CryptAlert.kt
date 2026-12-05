package psn.zirconium.features

import com.odtheking.odin.events.RoomEnterEvent
import com.odtheking.odin.events.core.on
import com.odtheking.odin.features.Module
import com.odtheking.odin.features.impl.dungeon.map.DungeonScan
import com.odtheking.odin.utils.skyblock.dungeon.DungeonUtils
import psn.zirconium.ZirconiumEntry

object CryptAlert : Module(
    name = "Crypt Alert",
    description = "warns you when there are 75+ crypts in the current dungeon",
    category =ZirconiumEntry.zconCat
) {
    private val hud by TextHUD("Hud","",
        example = {"Crypts: 19/75"},
        line = {"Crypts: ${DungeonUtils.cryptCount}/$total"}
    )
    var total=0
    init {
        on<RoomEnterEvent>{
            total=0
            for(room in DungeonScan.rooms){
                total+=room.data?.crypts?:0
            }
        }
    }
}