package dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view

import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.paper.builder.LoreBuilder
import dev.slne.surf.api.paper.builder.buildLore
import dev.slne.surf.api.paper.builder.displayName
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconColor
import dev.slne.surf.api.paper.inventory.framework.view.icon.ViewIconType
import dev.slne.surf.api.paper.inventory.framework.view.icon.viewIcon
import dev.slne.surf.odyssey.runtime.paper.common.i18n.splitLines
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import me.devnatan.inventoryframework.context.Context
import net.kyori.adventure.text.Component
import org.bukkit.Sound
import org.bukkit.entity.Player

fun Context.playGeneralClickSound() {
    player.playSound(true) {
        type(Sound.UI_BUTTON_CLICK)
    }
}

fun Context.playNoSound() {
    player.playNoSound()
}

fun Player.playNoSound() {
    playSound(true) {
        type(Sound.ENTITY_VILLAGER_NO)
    }
}

fun Context.playYesSound() {
    player.playYesSound()
}

fun Player.playYesSound() {
    playSound(true) {
        type(Sound.ENTITY_VILLAGER_YES)
    }
}

/**
 * Adds the Odyssey text [key], rendered in [language], as lore: one lore line per line of the text. With [padded]
 * an empty line is added before and after the text, as the menu items of Odyssey show it.
 */
fun LoreBuilder.loreLines(
    language: String,
    key: String,
    vararg placeholders: Pair<String, Any?>,
    padded: Boolean = true,
) = loreLines(translate(language, key, *placeholders), padded)

/** Adds [text] as lore, one lore line per line of [text]; with [padded] surrounded by empty lines. */
fun LoreBuilder.loreLines(text: Component, padded: Boolean = true) {
    if (padded) emptyLine()
    text.splitLines().forEach { part -> line { append(part) } }
    if (padded) emptyLine()
}

/** The icon that returns to the previous menu, labelled in [language]. */
fun backItem(language: String) = viewIcon(ViewIconType.CROSS, ViewIconColor.RED) {
    displayName { append(translate(language, "odyssey.menu.back")) }
    buildLore { loreLines(language, "odyssey.menu.back.lore") }
}

/** The icon that closes the menu, labelled in [language]. */
fun closeItem(language: String) = viewIcon(ViewIconType.CROSS, ViewIconColor.RED) {
    displayName { append(translate(language, "odyssey.menu.close")) }
    buildLore { loreLines(language, "odyssey.menu.close.lore") }
}
