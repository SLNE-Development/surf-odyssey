package dev.slne.surf.odyssey.runtime.paper.hub.north

import dev.slne.surf.odyssey.runtime.paper.common.i18n.odysseyText
import dev.slne.surf.odyssey.runtime.paper.common.i18n.sendTranslated
import dev.slne.surf.odyssey.runtime.paper.hub.common.region.Region
import dev.slne.surf.odyssey.runtime.paper.hub.common.region.shape.shape
import org.bukkit.entity.Player

/** The ruins of North, a region only this world has; it greets players who enter. */
class NorthRuinsRegion : Region(
    "north_ruins",
    odysseyText("odyssey.hub.region.north_ruins"),
    shape { cuboid(500, 60, 500, 540, 90, 540) },
) {
    /** Greets [player] on entering. */
    override fun onEnter(player: Player) {
        player.sendTranslated("odyssey.hub.region.north_ruins.enter")
    }
}
