package dev.slne.surf.odyssey.runtime.paper.hub.north

import dev.slne.surf.odyssey.runtime.paper.common.i18n.odysseyText
import dev.slne.surf.odyssey.runtime.paper.content.Npcs
import dev.slne.surf.odyssey.runtime.paper.content.OdysseyContent
import dev.slne.surf.odyssey.runtime.paper.content.quests.Quests
import dev.slne.surf.odyssey.runtime.paper.hub.common.HubPlugin
import dev.slne.surf.odyssey.runtime.paper.hub.common.region.RegionRegistry
import dev.slne.surf.odyssey.runtime.paper.hub.common.region.shape.shape
import dev.slne.surf.odyssey.runtime.paper.hub.common.travel.Portal
import dev.slne.surf.odyssey.runtime.paper.hub.common.travel.WorldPosition
import dev.slne.surf.odyssey.runtime.paper.progression.ProgressionPlacements
import dev.slne.surf.odyssey.runtime.paper.progression.SpawnPoint
import dev.slne.surf.odyssey.runtime.paper.progression.definition.requirement.Requirements
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextDecoration
import org.bukkit.Material
import org.bukkit.entity.EntityType
import org.bukkit.inventory.ItemStack
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/** Plugin of the North hub world. */
class NorthHubPlugin : HubPlugin() {
    /** Shown to players as "Norden" or "North". */
    override val worldDisplayName: Component = odysseyText("odyssey.hub.world.north")

    /** The progression content of the network. */
    override val content = OdysseyContent

    /** Declares North's regions. */
    override fun RegionRegistry.regions() = northRegions()

    /** Declares North's portals. */
    override fun portals() = northPortals()

    /** Places Olek and Mira. */
    override fun ProgressionPlacements.placements() = northPlacements()
}

/**
 * Places the NPCs of North on the grass outside the regions: Olek at the south shore of the lake `north_lake`,
 * facing the water, and Mira in front of the ruins `north_ruins`, facing them.
 */
fun ProgressionPlacements.northPlacements() {
    npc(Npcs.OLEK, SpawnPoint(426.5, 64.0, 98.5, 0f, 0f))
    npc(Npcs.MIRA, SpawnPoint(516.5, 64.0, 497.5, 0f, 0f))
}

/**
 * Declares the regions of North: three forests, two mines, a lake, the ruins and a wolf area. The ridge mine opens at
 * the third step of the lighthouse questline, the lake yields cod, salmon at night and ink sacs, and wolves drop a
 * bone, leather or nothing. Coordinates are placeholders
 * until the map is in place.
 */
fun RegionRegistry.northRegions() {
    forest("north_forest_spruce") {
        displayName = odysseyText("odyssey.hub.region.north_forest_spruce")
        shape { prism(minY = 60, maxY = 110) { point(100, 100); point(160, 100); point(160, 160); point(100, 160) } }
        breakable(Material.SPRUCE_LOG, Material.SPRUCE_LEAVES)
        regenerateAfter = 3.minutes
    }
    forest("north_forest_birch") {
        displayName = odysseyText("odyssey.hub.region.north_forest_birch")
        shape { prism(minY = 60, maxY = 110) { point(200, 100); point(260, 100); point(260, 160); point(200, 160) } }
        breakable(Material.BIRCH_LOG, Material.BIRCH_LEAVES)
        regenerateAfter = 3.minutes
    }
    forest("north_forest_oak") {
        displayName = odysseyText("odyssey.hub.region.north_forest_oak")
        shape {
            prism(minY = 60, maxY = 110) { point(300, 100); point(370, 100); point(370, 160); point(300, 160) }
            exclude { cuboid(362, 63, 127, 368, 67, 133) }
        }
        breakable(Material.OAK_LOG, Material.OAK_LEAVES)
        regenerateAfter = 3.minutes
    }
    mine("north_mine_ridge") {
        displayName = odysseyText("odyssey.hub.region.north_mine_ridge")
        shape { cuboid(100, 20, 300, 140, 63, 340) }
        breakable(Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE, Material.COAL_ORE)
        regenerateAfter = 5.minutes
        gate = Requirements.questStepReached(Quests.LEUCHTFEUER_ID, 2)
    }
    mine("north_mine_deep") {
        displayName = odysseyText("odyssey.hub.region.north_mine_deep")
        shape { cuboid(200, -40, 300, 240, 12, 340) }
        breakable(Material.DEEPSLATE_GOLD_ORE, Material.DEEPSLATE_DIAMOND_ORE)
        placeholder = Material.DEEPSLATE
        regenerateAfter = 10.minutes
    }
    fishing("north_lake") {
        displayName = odysseyText("odyssey.hub.region.north_lake")
        shape { prism(minY = 50, maxY = 64) { point(400, 100); point(460, 100); point(460, 160); point(400, 160) } }
        fish("frost_trout", weight = 30) { night(); item { ItemStack(Material.SALMON) } }
        fish("lake_perch", weight = 70) { item { ItemStack(Material.COD) } }
        fish("ink_sac", weight = 20) { item { inkSac() } }
    }
    region(NorthRuinsRegion())
    mobSpawn("north_wolves") {
        displayName = odysseyText("odyssey.hub.region.north_wolves")
        shape { cuboid(600, 60, 100, 640, 90, 140) }
        mobs(EntityType.WOLF)
        spawnPoint(610, 64, 110)
        spawnPoint(620, 64, 120)
        spawnPoint(630, 64, 130)
        maxAlive = 4
        respawnInterval = 30.seconds
        drops {
            entry(60) { ItemStack(Material.BONE) }
            entry(30) { ItemStack(Material.LEATHER) }
            nothing(10)
        }
    }
}

/** The portals of North: one back to the lobby. Coordinates are placeholders until the map is in place. */
fun northPortals() = listOf(
    Portal("to_lobby", shape { cuboid(-2, 64, -2, 2, 67, -2) }, "odyssey-hub-lobby", WorldPosition(0.5, 64.0, 0.5, 0f, 0f)),
)

/** Returns one ink sac named "Tintenbeutel" or "Ink Sac", as caught in the lake `north_lake`. */
private fun inkSac(): ItemStack = ItemStack(Material.INK_SAC).apply {
    editMeta { it.customName(odysseyText("odyssey.hub.item.ink_sac").decoration(TextDecoration.ITALIC, false)) }
}
