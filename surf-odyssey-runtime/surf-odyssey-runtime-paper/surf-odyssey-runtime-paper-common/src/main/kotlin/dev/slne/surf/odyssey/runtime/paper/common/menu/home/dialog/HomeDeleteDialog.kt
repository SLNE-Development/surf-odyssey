@file:Suppress("UnstableApiUsage")

package dev.slne.surf.odyssey.runtime.paper.common.menu.home.dialog

import dev.slne.surf.api.paper.dialog.base
import dev.slne.surf.api.paper.dialog.dialog
import dev.slne.surf.api.paper.dialog.type
import dev.slne.surf.api.paper.inventory.framework.open
import dev.slne.surf.odyssey.core.common.home.Home
import dev.slne.surf.odyssey.runtime.paper.common.i18n.sendTranslated
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.launchHomeAction
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.onOwnThread
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.requirePermission
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.view.homeDetailView
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.view.homeListView
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playNoSound
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playYesSound
import dev.slne.surf.odyssey.runtime.paper.common.utils.OdysseyBasePermissionRegistry
import io.papermc.paper.dialog.Dialog

/** Asks the player to confirm deleting a home before it is deleted. */
object HomeDeleteDialog {
    /** Builds the confirmation for deleting [home], in [language]. */
    fun open(language: String, home: Home): Dialog = dialog {
        base {
            title(translate(language, "odyssey.home.delete.title"))
            body {
                plainMessage(translate(language, "odyssey.home.delete.question", "home" to home.name))
            }
        }

        type {
            confirmation {
                yes {
                    label(translate(language, "odyssey.home.delete.confirm"))
                    action {
                        playerCallback { player ->
                            if (!player.requirePermission(OdysseyBasePermissionRegistry.HOME_DELETE)) {
                                return@playerCallback
                            }

                            player.launchHomeAction("odyssey.home.delete-failed") {
                                home.delete()

                                player.onOwnThread {
                                    player.playYesSound()
                                    player.sendTranslated("odyssey.home.deleted", "home" to home.name)

                                    homeListView.open(player)
                                }
                            }
                        }
                    }
                }

                no {
                    label(translate(language, "odyssey.home.dialog.cancel"))
                    action {
                        playerCallback { player ->
                            player.playNoSound()
                            homeDetailView.open(player, home)
                        }
                    }
                }
            }
        }
    }
}
