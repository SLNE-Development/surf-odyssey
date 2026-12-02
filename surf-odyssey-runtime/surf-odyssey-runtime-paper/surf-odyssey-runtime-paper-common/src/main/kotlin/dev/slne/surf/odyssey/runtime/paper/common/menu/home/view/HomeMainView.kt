package dev.slne.surf.odyssey.runtime.paper.common.menu.home.view

import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.dsl.onItemClick
import dev.slne.surf.api.paper.inventory.framework.dsl.openForPlayer
import dev.slne.surf.api.paper.inventory.framework.dsl.slot
import dev.slne.surf.api.paper.inventory.framework.modifyConfig
import dev.slne.surf.api.paper.inventory.framework.view.*
import dev.slne.surf.api.paper.inventory.framework.view.container.dsl.blockRow
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconColor
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconType
import dev.slne.surf.api.paper.inventory.framework.view.icon.viewIcon
import dev.slne.surf.api.paper.inventory.framework.view.settings.ViewRows
import dev.slne.surf.odyssey.runtime.paper.common.i18n.language
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.dialog.HomeDialog
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.requirePermission
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.loreLines
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playGeneralClickSound
import dev.slne.surf.odyssey.runtime.paper.common.utils.OdysseyBasePermissionRegistry

val homeView: AbstractSurfView = surfView("Homes") { // German fallback, translated in onOpen
    settings {
        rows(ViewRows.THREE)
        navigateBackOnOutsideClick(false)
    }

    containerDefaults {
        blockRow(1)
        blockRow(2, exemptColumns = intArrayOf())
        blockRow(3)
    }

    onOpen {
        val title = player.translate("odyssey.home.menu.title")
        modifyConfig { title(title) }
    }

    onFirstRender {
        val language = player.language()

        slot(2, 2) {
            withItem(homeListItem(language))

            onItemClick {
                if (!player.requirePermission(OdysseyBasePermissionRegistry.HOME_LIST)) return@onItemClick

                playGeneralClickSound()
                openForPlayer(homeListView)
            }
        }
        slot(2, 8) {
            withItem(homeCreateItem(language))

            onItemClick {
                if (!player.requirePermission(OdysseyBasePermissionRegistry.HOME_CREATE)) return@onItemClick

                playGeneralClickSound()
                closeForPlayer()
                player.showDialog(HomeDialog.open(language))
            }
        }
    }
}

/** The icon that lists the homes, labelled in [language]. */
private fun homeListItem(language: String) = viewIcon(ViewIconType.HOME, ViewIconColor.WHITE) {
    displayName { append(translate(language, "odyssey.home.menu.list")) }
    buildLore { loreLines(language, "odyssey.home.menu.list.lore") }
}

/** The icon that creates a home, labelled in [language]. */
private fun homeCreateItem(language: String) = viewIcon(ViewIconType.PLUS, ViewIconColor.GREEN) {
    displayName { append(translate(language, "odyssey.home.menu.create")) }
    buildLore { loreLines(language, "odyssey.home.menu.create.lore") }
}
