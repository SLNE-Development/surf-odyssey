package dev.slne.surf.odyssey.runtime.paper.common.menu.home.dialog

import dev.slne.surf.api.paper.inventory.framework.open
import dev.slne.surf.odyssey.core.common.home.Home
import dev.slne.surf.odyssey.runtime.paper.common.dialog.DialogSchema
import dev.slne.surf.odyssey.runtime.paper.common.dialog.inputDialog
import dev.slne.surf.odyssey.runtime.paper.common.i18n.odysseyText
import dev.slne.surf.odyssey.runtime.paper.common.i18n.sendTranslated
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.launchHomeAction
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.onOwnThread
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.requirePermission
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.view.homeDetailView
import dev.slne.surf.odyssey.runtime.paper.common.menu.home.view.homeView
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playNoSound
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playYesSound
import dev.slne.surf.odyssey.runtime.paper.common.player.cachedPlayer
import dev.slne.surf.odyssey.runtime.paper.common.utils.OdysseyBasePermissionRegistry
import io.papermc.paper.dialog.Dialog
import org.bukkit.entity.Player

object HomeDialogSchema : DialogSchema() {
    val name by string(odysseyText("odyssey.home.dialog.name")) {
        trim()
        nonEmpty("odyssey.home.dialog.name-empty")
        max(16, "odyssey.home.dialog.name-too-long")
    }

    val description by string(odysseyText("odyssey.home.dialog.description")) {
        multiline(maxLines = 10, height = 300)
        trim()
        max(500, "odyssey.home.dialog.description-too-long")
    }
}

/** Creates a home at the player's position, or edits the name and description of an existing one. */
object HomeDialog {
    /**
     * Builds the dialog in [language]; a null [home] creates a new home at the player's position when submitted.
     */
    fun open(language: String, home: Home? = null): Dialog = inputDialog(HomeDialogSchema, language) {
        title(translate(language, if (home == null) "odyssey.home.dialog.create-title" else "odyssey.home.dialog.edit-title"))

        initial(HomeDialogSchema.name, home?.name)
        initial(HomeDialogSchema.description, home?.description)

        validate { player, values ->
            val name = values[HomeDialogSchema.name]

            if (player.cachedPlayer()?.hasHomeNamed(name, except = home) == true) {
                mapOf(HomeDialogSchema.name to "odyssey.home.dialog.name-taken")
            } else {
                emptyMap()
            }
        }

        submit(translate(language, if (home == null) "odyssey.home.dialog.create" else "odyssey.home.dialog.save")) { player, values ->
            val permission = if (home == null) {
                OdysseyBasePermissionRegistry.HOME_CREATE
            } else {
                OdysseyBasePermissionRegistry.HOME_EDIT
            }

            if (!player.requirePermission(permission)) return@submit

            val name = values[HomeDialogSchema.name]
            val description = values[HomeDialogSchema.description]

            if (home == null) {
                createHome(player, name, description)
            } else {
                editHome(player, home, name, description)
            }
        }

        cancel(translate(language, "odyssey.home.dialog.cancel")) { player ->
            player.playNoSound()

            if (home == null) {
                homeView.open(player)
            } else {
                homeDetailView.open(player, home)
            }
        }
    }

    private fun createHome(player: Player, name: String, description: String) {
        // Read on the callback thread, before the coroutine leaves it
        val location = player.location

        val home = Home(
            ownerUuid = player.uniqueId,
            worldUuid = location.world.uid,
            name = name,
            description = description,
            x = location.x,
            y = location.y,
            z = location.z,
            yaw = location.yaw,
            pitch = location.pitch
        )

        player.launchHomeAction("odyssey.home.create-failed") {
            home.save()

            player.onOwnThread {
                player.playYesSound()
                player.sendTranslated("odyssey.home.created", "home" to home.name)

                homeDetailView.open(player, home)
            }
        }
    }

    private fun editHome(player: Player, home: Home, name: String, description: String) {
        player.launchHomeAction("odyssey.home.save-failed") {
            val edited = home.edit {
                this.name = name
                this.description = description
            }

            player.onOwnThread {
                player.playYesSound()
                player.sendTranslated("odyssey.home.saved", "home" to edited.name)

                homeDetailView.open(player, edited)
            }
        }
    }
}
