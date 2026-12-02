@file:Suppress("UnstableApiUsage")

package dev.slne.surf.odyssey.runtime.paper.progression.menu

import dev.slne.surf.api.core.messages.Colors
import dev.slne.surf.api.paper.dialog.base
import dev.slne.surf.api.paper.dialog.dialog
import dev.slne.surf.api.paper.dialog.type
import dev.slne.surf.odyssey.runtime.paper.common.i18n.language
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import io.papermc.paper.dialog.Dialog
import io.papermc.paper.registry.RegistryAccess
import io.papermc.paper.registry.RegistryKey
import io.papermc.paper.registry.TypedKey
import io.papermc.paper.registry.data.dialog.DialogBase
import io.papermc.paper.registry.data.dialog.DialogRegistryEntry
import io.papermc.paper.registry.keys.DialogKeys
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.format.TextColor
import org.bukkit.entity.Player

/**
 * The static "Odyssey" dialog with the buttons to open the quests, choose a title and open the pickup box.
 *
 * The dialog is registered in the dialog registry under [KEY] and added to the quick actions of the client. Its
 * buttons send the custom click ids [OPEN_QUESTS], [OPEN_TITLES] and [OPEN_PICKUP], which the server answers with
 * the player's own dialog or view.
 */
object OdysseyMenuDialog {
    /** The key of the dialog in the dialog registry. */
    val KEY: Key = Key.key("odyssey", "menu")

    /** The typed registry key of the dialog. */
    val TYPED_KEY: TypedKey<Dialog> = DialogKeys.create(KEY)

    /** Custom click id of the button that opens the quest book. */
    val OPEN_QUESTS: Key = Key.key("odyssey", "open_quests")

    /** Custom click id of the button that opens the title selection. */
    val OPEN_TITLES: Key = Key.key("odyssey", "open_titles")

    /** Custom click id of the button that opens the pickup box. */
    val OPEN_PICKUP: Key = Key.key("odyssey", "open_pickup")

    /**
     * Fills [builder] with the title and the buttons of the registered dialog. It is built before the texts of the
     * plugin are loaded, so its texts are translatable components with the German text as fallback; the server
     * resolves them in the language of each player's client where it renders them. The buttons only send custom
     * click ids, so the dialog stays usable for every player and every show.
     */
    fun configure(builder: DialogRegistryEntry.Builder) = configure(builder) { key, fallback, color ->
        Component.translatable(key, fallback).color(color)
    }

    /** Fills [builder] with the title and the buttons of the dialog, its texts rendered in [language]. */
    private fun configure(builder: DialogRegistryEntry.Builder, language: String) =
        configure(builder) { key, _, _ -> translate(language, key) }

    /**
     * Fills [builder] with the title and the buttons of the dialog; [text] makes the text of each key from the key,
     * its German fallback and its color.
     */
    private fun configure(
        builder: DialogRegistryEntry.Builder,
        text: (key: String, fallback: String, color: TextColor?) -> Component,
    ) {
        builder.base {
            title { primary("Odyssey") }
            externalTitle { primary("Odyssey") }
            afterAction(DialogBase.DialogAfterAction.CLOSE)
        }
        builder.type {
            multiAction {
                columns(1)
                action {
                    label { append(text("odyssey.menu.quests", "Quests öffnen", null)) }
                    tooltip {
                        append(text("odyssey.menu.quests.tooltip", "Deine Quests und ihr Fortschritt", Colors.SPACER))
                    }
                    action { customClick(OPEN_QUESTS) }
                }
                action {
                    label { append(text("odyssey.menu.titles", "Titel wählen", null)) }
                    tooltip {
                        append(text("odyssey.menu.titles.tooltip", "Wähle den Titel neben deinem Namen", Colors.SPACER))
                    }
                    action { customClick(OPEN_TITLES) }
                }
                action {
                    label { append(text("odyssey.menu.pickup", "Abholfach", null)) }
                    tooltip {
                        append(text("odyssey.menu.pickup.tooltip", "Gegenstände, die auf dich warten", Colors.SPACER))
                    }
                    action { customClick(OPEN_PICKUP) }
                }
                exitAction { label { append(text("odyssey.menu.close-dialog", "Schließen", Colors.SPACER)) } }
            }
        }
    }

    /**
     * Returns the registered dialog, or a dialog with the same content built on the spot when the registry does not
     * hold it.
     */
    fun dialog(): Dialog =
        RegistryAccess.registryAccess().getRegistry(RegistryKey.DIALOG).get(TYPED_KEY) ?: dialog { configure(this) }

    /** Shows the dialog to [player], in the player's language. */
    fun show(player: Player) {
        val language = player.language()
        player.showDialog(dialog { configure(this, language) })
    }
}
