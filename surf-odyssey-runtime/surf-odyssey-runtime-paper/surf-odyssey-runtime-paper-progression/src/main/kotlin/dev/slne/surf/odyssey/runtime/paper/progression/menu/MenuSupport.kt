@file:Suppress("UnstableApiUsage")

package dev.slne.surf.odyssey.runtime.paper.progression.menu

import com.github.shynixn.mccoroutine.folia.entityDispatcher
import com.github.shynixn.mccoroutine.folia.launch
import dev.slne.surf.api.paper.dialog.noticeDialog
import dev.slne.surf.odyssey.runtime.paper.common.i18n.language
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import dev.slne.surf.odyssey.runtime.paper.progression.ProgressionModule
import org.bukkit.entity.Player

/**
 * Runs [action] in a coroutine on the thread of [player], for menu buttons that call the progression service.
 *
 * @param player the player who clicked
 * @param action the work to do; it may suspend
 */
internal fun launchMenuAction(player: Player, action: suspend () -> Unit) {
    val plugin = ProgressionModule.plugin
    plugin.launch(plugin.entityDispatcher(player)) {
        if (player.isOnline) action()
    }
}

/**
 * Shows [player] a dialog titled with the Odyssey text [titleKey] that only says that the feature is not available
 * right now, in the player's language.
 *
 * @param player the player
 * @param titleKey the key of the title of the dialog that could not be shown
 */
internal fun showUnavailable(player: Player, titleKey: String) {
    val language = player.language()
    player.showDialog(noticeDialog(translate(language, titleKey), translate(language, "odyssey.menu.unavailable")))
}
