package dev.slne.surf.odyssey.runtime.paper.common.i18n

import dev.slne.surf.core.api.i18n.SurfTranslationsApi
import dev.slne.surf.core.api.i18n.TranslationRegistration
import net.kyori.adventure.audience.Audience
import net.kyori.adventure.key.Key
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.ComponentLike
import net.kyori.adventure.text.TextComponent
import net.kyori.adventure.text.TranslatableComponent
import net.kyori.adventure.text.TranslationArgument
import net.kyori.adventure.text.format.Style
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import net.kyori.adventure.text.event.HoverEvent
import net.kyori.adventure.translation.GlobalTranslator
import net.kyori.adventure.translation.Translator
import org.bukkit.plugin.Plugin
import java.text.MessageFormat
import java.util.*

/**
 * The player texts of Odyssey: the namespace `odyssey` of surf-core's translations.
 *
 * The texts live in `i18n/odyssey/de.yml` and `en.yml` of every Odyssey plugin jar. Messages are rendered with
 * [translate] and [sendTranslated] in the receiver's language. Content definitions (quests, NPCs, items, titles)
 * hold [Component.translatable] components with an `odyssey.` key, see [odysseyText]; they are resolved with
 * [localized] where the receiving player is known, and by a [GlobalTranslator] source everywhere else.
 */
object OdysseyTranslations {
    /** The namespace of every Odyssey text key. */
    const val NAMESPACE = "odyssey"

    private const val KEY_PREFIX = "$NAMESPACE."

    /**
     * Registers the Odyssey texts of [plugin]'s jar with surf-core and adds the [GlobalTranslator] source that
     * resolves Odyssey keys left in components sent to players.
     */
    fun register(plugin: Plugin) {
        when (val result = SurfTranslationsApi.registerTranslations(NAMESPACE, plugin.javaClass.classLoader)) {
            is TranslationRegistration.Registered ->
                result.warnings.forEach { plugin.logger.warning("Translation problem: $it") }

            else -> plugin.logger.severe("Translations of $NAMESPACE not registered: $result")
        }

        GlobalTranslator.translator().removeSource(GlobalSource)
        GlobalTranslator.translator().addSource(GlobalSource)
    }

    /** Removes the [GlobalTranslator] source added by [register]. */
    fun unregister() {
        GlobalTranslator.translator().removeSource(GlobalSource)
    }

    /** Whether [key] belongs to the Odyssey namespace. */
    internal fun isOdysseyKey(key: String): Boolean = key.startsWith(KEY_PREFIX)

    /**
     * Resolves Odyssey keys in components that reach a player without being localized first, in the language of
     * the player's client (`de_*` is German, everything else English).
     */
    private object GlobalSource : Translator {
        private val name = Key.key(NAMESPACE, "texts")

        /** The key this source is registered under. */
        override fun name(): Key = name

        /** Never answers with a message format; Odyssey texts are resolved as components. */
        override fun translate(key: String, locale: Locale): MessageFormat? = null

        /** [component] rendered in the language of [locale] if its key is an Odyssey key, else `null`. */
        override fun translate(component: TranslatableComponent, locale: Locale): Component? {
            if (!isOdysseyKey(component.key())) return null
            val language = if (locale.language == "de") "de" else "en"
            return component.localized(language)
        }
    }
}

/**
 * This component split at its line breaks, one component per line, each part keeping the style it had in the
 * whole text. Used for texts that span several lines of item lore.
 */
fun Component.splitLines(): List<Component> {
    val lines = mutableListOf(mutableListOf<Component>())

    fun walk(component: Component, inherited: Style) {
        val style = component.style().merge(inherited, Style.Merge.Strategy.IF_ABSENT_ON_TARGET)
        if (component is TextComponent) {
            component.content().split('\n').forEachIndexed { index, part ->
                if (index > 0) lines += mutableListOf<Component>()
                if (part.isNotEmpty()) lines.last() += Component.text(part, style)
            }
        } else {
            lines.last() += component.children(emptyList()).style(style)
        }
        component.children().forEach { walk(it, style) }
    }

    walk(this, Style.empty())
    return lines.map { parts -> if (parts.size == 1) parts.single() else Component.empty().children(parts) }
}

/**
 * A text of a content definition or of an item: the Odyssey [key] with [placeholders], resolved in each receiver's
 * language. A placeholder value is a component, a number, a boolean or any other value, which is used as text.
 */
fun odysseyText(key: String, vararg placeholders: Pair<String, Any>): Component =
    Component.translatable().key(key).arguments(placeholders.flatMap { (name, value) ->
        listOf(TranslationArgument.component(Component.text(name)), argumentOf(value))
    }).build()

/** The translation argument that carries the placeholder [value] of [odysseyText]. */
private fun argumentOf(value: Any): TranslationArgument = when (value) {
    is ComponentLike -> TranslationArgument.component(value)
    is Number -> TranslationArgument.numeric(value)
    is Boolean -> TranslationArgument.bool(value)
    else -> TranslationArgument.component(Component.text(value.toString()))
}

/**
 * The placeholders [odysseyText] stored in the arguments of [component]: each name followed by its value. An
 * unstyled text without children is passed as a string, so it takes the colour around it; other components are
 * resolved in [language].
 */
private fun placeholdersOf(component: TranslatableComponent, language: String): Array<Pair<String, Any?>> =
    component.arguments().chunked(2).filter { it.size == 2 }.map { (name, value) ->
        val text = PlainTextComponentSerializer.plainText().serialize(name.asComponent())
        val raw = value.value()
        val resolved = when {
            raw is TextComponent && raw.style().isEmpty && raw.children().isEmpty() -> raw.content()
            raw is Component -> raw.localized(language)
            else -> raw
        }
        text to resolved
    }.toTypedArray()

/** The language of this audience: its surf-core setting, else its client's language; German for consoles. */
fun Audience.language(): String = SurfTranslationsApi.language(this)

/** The Odyssey text [key] rendered in this audience's language with [placeholders]. */
fun Audience.translate(key: String, vararg placeholders: Pair<String, Any?>): Component =
    SurfTranslationsApi.translate(this, key, *placeholders)

/** Sends the Odyssey text [key] rendered in this audience's language with [placeholders]. */
fun Audience.sendTranslated(key: String, vararg placeholders: Pair<String, Any?>) =
    SurfTranslationsApi.sendTranslated(this, key, *placeholders)

/** The Odyssey text [key] rendered in [language] with [placeholders]. */
fun translate(language: String, key: String, vararg placeholders: Pair<String, Any?>): Component =
    SurfTranslationsApi.translate(language, key, *placeholders)

/** The Odyssey text [key] rendered in [language] as plain text, for places that take a string. */
fun translatePlain(language: String, key: String, vararg placeholders: Pair<String, Any?>): String =
    PlainTextComponentSerializer.plainText().serialize(translate(language, key, *placeholders))

/** This component with every Odyssey key in it (see [odysseyText]) resolved in the language of [audience]. */
fun Component.localized(audience: Audience): Component = localized(audience.language())

/**
 * This component with every Odyssey key in it, its children and its hover text resolved in [language].
 *
 * A resolved key keeps the style of its translatable component as the fallback style of the text, so colours set
 * around a content text still apply where the text sets none.
 */
fun Component.localized(language: String): Component {
    val localizedChildren = children().map { it.localized(language) }
    val resolved = if (this is TranslatableComponent && OdysseyTranslations.isOdysseyKey(key())) {
        Component.text().style(style())
            .append(SurfTranslationsApi.translate(language, key(), *placeholdersOf(this, language)))
            .append(localizedChildren)
            .build()
    } else {
        children(localizedChildren)
    }

    val hover = resolved.hoverEvent() ?: return resolved
    if (hover.action() != HoverEvent.Action.SHOW_TEXT) return resolved
    return resolved.hoverEvent(HoverEvent.showText((hover.value() as Component).localized(language)))
}
