package dev.slne.surf.odyssey.runtime.paper.progression.station

import dev.slne.surf.api.paper.builder.buildItem
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.dsl.onItemClick
import dev.slne.surf.api.paper.inventory.framework.dsl.onItemRender
import dev.slne.surf.api.paper.inventory.framework.dsl.openForPlayer
import dev.slne.surf.api.paper.inventory.framework.dsl.slot
import dev.slne.surf.api.paper.inventory.framework.dsl.withItem
import dev.slne.surf.api.paper.inventory.framework.modifyConfig
import dev.slne.surf.api.paper.inventory.framework.open
import dev.slne.surf.api.paper.inventory.framework.titleBuilder
import dev.slne.surf.api.paper.inventory.framework.view.AbstractSurfView
import dev.slne.surf.api.paper.inventory.framework.view.containerDefaults
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.blockRow
import dev.slne.surf.api.paper.inventory.framework.view.onFirstRender
import dev.slne.surf.api.paper.inventory.framework.view.onOpen
import dev.slne.surf.api.paper.inventory.framework.view.settings
import dev.slne.surf.api.paper.inventory.framework.view.settings.ViewRows
import dev.slne.surf.api.paper.inventory.framework.view.state.get
import dev.slne.surf.api.paper.inventory.framework.view.state.initialState
import dev.slne.surf.api.paper.inventory.framework.view.surfView
import dev.slne.surf.odyssey.runtime.paper.common.i18n.language
import dev.slne.surf.odyssey.runtime.paper.common.i18n.localized
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.closeItem
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.loreLines
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playGeneralClickSound
import dev.slne.surf.odyssey.runtime.paper.progression.Progression
import dev.slne.surf.odyssey.runtime.paper.progression.ProgressionMessages
import dev.slne.surf.odyssey.runtime.paper.progression.ProgressionMode
import dev.slne.surf.odyssey.runtime.paper.progression.definition.station.StationDefinition
import org.bukkit.Material
import org.bukkit.entity.Player

/**
 * The menu of one station kind, passed as the initial data and named after it. The first two rows show the open jobs
 * of the viewer at stations of this kind, the soonest ready first: clicking a finished job collects exactly the job
 * its item showed and opens the menu again, clicking a running job or a job that is no longer open refreshes the
 * menu. The button in the bottom row opens the recipe
 * browser of the station.
 */
val stationView: AbstractSurfView = surfView("Station") {
    val stationState = initialState<StationDefinition>()

    settings {
        rows(ViewRows.THREE)
        navigateBackOnOutsideClick(false)
    }

    containerDefaults {
        blockRow(3)
    }

    onOpen {
        val station = stationState[this]
        val title = station.displayName.localized(player)
        modifyConfig { titleBuilder { append(title) } }
    }

    onFirstRender {
        val station = stationState[this]
        val language = player.language()

        for (index in 0 until JOB_SLOTS) {
            slot(index) {
                onItemRender {
                    item = StationJobs.jobsAt(player, station).getOrNull(index)
                        ?.let { StationJobs.itemOf(it, player.language()) }
                }
                onItemClick {
                    val shown = StationJobs.shownJobId(clickOrigin.currentItem) ?: return@onItemClick
                    playGeneralClickSound()
                    val open = StationJobs.find(StationJobs.jobsAt(player, station), shown)
                    if (open == null) {
                        update()
                        return@onItemClick
                    }
                    if (CraftPlanner.isReady(open.job, Progression.runtime.clock.instant())) {
                        StationJobs.collect(player, open) { collector -> StationView.open(collector, station) }
                    } else {
                        update()
                    }
                }
            }
        }

        slot(3, 1) {
            withItem(closeItem(language))
            onItemClick {
                playGeneralClickSound()
                closeForPlayer()
            }
        }

        slot(3, 5) {
            withItem(recipesItem(language))
            onItemClick {
                playGeneralClickSound()
                openForPlayer(recipeBrowserView, station)
            }
        }
    }
}

/** How many open jobs the station menu shows: the slots of the first two rows. */
private const val JOB_SLOTS = 18

/** Returns the button that opens the recipe browser, in [language]. */
private fun recipesItem(language: String) = buildItem(Material.BOOK) {
    displayName { append(translate(language, "odyssey.station.recipes")) }
    buildLore { loreLines(language, "odyssey.station.recipes.lore") }
}

/** Opens station menus. */
object StationView {
    /**
     * Opens the menu of [station] for [player]. Nothing opens on servers that do not run
     * [ProgressionMode.FULL]; while the player's progression is not available the player is told so.
     */
    fun open(player: Player, station: StationDefinition) {
        if (!canUse(player)) return
        stationView.open(player, station)
    }

    /**
     * Returns whether [player] can use stations now: the engine runs [ProgressionMode.FULL] and the player's
     * progression is available. When only the progression is missing, the player is told that stations are not
     * available.
     */
    fun canUse(player: Player): Boolean {
        val runtime = Progression.runtimeOrNull ?: return false
        if (runtime.mode != ProgressionMode.FULL) return false
        if (!runtime.store.isAvailableFor(player.uniqueId)) {
            ProgressionMessages.unavailable(player)
            return false
        }
        return true
    }
}
