@file:Suppress("UnstableApiUsage")

package dev.slne.surf.odyssey.runtime.paper.common.menu.home.view

import dev.slne.surf.api.paper.inventory.framework.dsl.onItemClick
import dev.slne.surf.api.paper.inventory.framework.dsl.openForPlayer
import dev.slne.surf.api.paper.inventory.framework.modifyConfig
import dev.slne.surf.api.paper.inventory.framework.view.layoutTarget
import dev.slne.surf.api.paper.inventory.framework.view.onFirstRender
import dev.slne.surf.api.paper.inventory.framework.view.onOpen
import dev.slne.surf.api.paper.inventory.framework.view.paginatedSurfView
import dev.slne.surf.api.paper.inventory.framework.view.pagination.AbstractPaginatedSurfView
import dev.slne.surf.api.paper.inventory.framework.view.pagination.pagination
import dev.slne.surf.api.paper.inventory.framework.view.settings
import dev.slne.surf.api.paper.inventory.framework.view.settings.PaginationViewRows
import dev.slne.surf.odyssey.runtime.paper.common.i18n.language
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.createHomeItem
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.backItem
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playGeneralClickSound
import dev.slne.surf.odyssey.runtime.paper.common.player.cachedPlayerOrFail

val homeListView: AbstractPaginatedSurfView = paginatedSurfView("Meine Homes") { // German fallback, translated in onOpen
    settings {
        paginationViewRows(PaginationViewRows.THREE)
    }

    layoutTarget('H')

    onOpen {
        val title = player.translate("odyssey.home.menu.list-title")
        modifyConfig { title(title) }
    }

    pagination {
        lazySource { context -> context.player.cachedPlayerOrFail().homes.sortedBy { it.name.lowercase() } }
        elementFactory { context, builder, _, home ->
            with(builder) {
                withItem(createHomeItem(home, context.player.translate("odyssey.home.menu.open-hint")))

                onItemClick {
                    playGeneralClickSound()
                    openForPlayer(homeDetailView, home)
                }
            }
        }
    }

    onFirstRender {
        slot(4, 1, backItem(player.language())).onClick { click ->
            playGeneralClickSound()

            click.openForPlayer(homeView)
        }
    }
}
