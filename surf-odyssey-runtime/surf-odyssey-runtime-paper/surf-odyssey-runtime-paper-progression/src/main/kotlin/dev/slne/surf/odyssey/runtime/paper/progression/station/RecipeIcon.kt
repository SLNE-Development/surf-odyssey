package dev.slne.surf.odyssey.runtime.paper.progression.station

import dev.slne.surf.odyssey.runtime.paper.common.i18n.translatePlain
import dev.slne.surf.odyssey.runtime.paper.progression.definition.item.CustomItemRef
import dev.slne.surf.odyssey.runtime.paper.progression.definition.item.ItemRef
import dev.slne.surf.odyssey.runtime.paper.progression.definition.item.MaterialRef
import dev.slne.surf.odyssey.runtime.paper.progression.definition.recipe.RecipeDefinition
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.serializer.plain.PlainTextComponentSerializer
import org.bukkit.Material
import kotlin.time.Duration

/**
 * One lore line of a [RecipeIcon].
 *
 * @property text the line as plain text
 */
sealed interface RecipeLoreLine {
    val text: String

    /**
     * A line of fixed text.
     *
     * @property text the line
     * @property kind how the line is styled
     */
    data class Plain(override val text: String, val kind: LineKind) : RecipeLoreLine

    /**
     * A line whose text is translated into the viewer's language.
     *
     * @property key the translation key of the line
     * @property kind how the line is styled
     */
    data class Translated(val key: String, val kind: LineKind) : RecipeLoreLine {
        /** The translation key of the line. */
        override val text: String
            get() = key
    }

    /**
     * The crafting time of the recipe.
     *
     * @property duration how long one craft takes; zero for an instant recipe
     */
    data class DurationLine(val duration: Duration) : RecipeLoreLine {
        /** The duration in ISO-8601 form, such as `PT1M30S`. */
        override val text: String
            get() = duration.toIsoString()
    }

    /**
     * An ingredient of the recipe with the amount one craft consumes.
     *
     * @property amount how many one craft consumes
     * @property name the name of the ingredient item
     * @property enough whether the player carries at least [amount]
     */
    data class IngredientLine(val amount: Int, val name: Component, val enough: Boolean) : RecipeLoreLine {
        /** The line as plain text, such as `2× Reis`. */
        override val text: String
            get() = "$amount× ${PlainTextComponentSerializer.plainText().serialize(name)}"
    }

    /** How a [Plain] line is styled. */
    enum class LineKind {
        /** A section heading. */
        HEADING,

        /** An empty separator line. */
        EMPTY,

        /** A value, such as the crafting time. */
        VALUE,

        /** A hint about what a click does. */
        HINT,

        /** A placeholder line of a locked recipe. */
        LOCKED
    }
}

/**
 * The description of one recipe in the recipe browser, from which the browser builds the item.
 *
 * @property name the item name as plain text
 * @property material the item material
 * @property amount the stack size shown
 * @property lore the lore lines
 * @property unlocked whether the icon shows an unlocked recipe
 */
data class RecipeIcon(
    val name: String,
    val material: Material,
    val amount: Int,
    val lore: List<RecipeLoreLine>,
    val unlocked: Boolean,
) {
    /** The lore lines as plain text. */
    val loreLines: List<String>
        get() = lore.map { it.text }

    /** Creates recipe icons. */
    companion object {
        /** The name and every lore line of a locked recipe. */
        const val LOCKED_TEXT = "???"

        /**
         * Describes a recipe the player has not unlocked: a gray dye named [LOCKED_TEXT] with one [LOCKED_TEXT] line
         * per lore line an unlocked recipe has for ingredients and duration, and nothing else.
         *
         * @param recipe the locked recipe
         */
        fun locked(recipe: RecipeDefinition): RecipeIcon = RecipeIcon(
            name = LOCKED_TEXT,
            material = Material.GRAY_DYE,
            amount = 1,
            lore = List(recipe.ingredients.size + 1) {
                RecipeLoreLine.Plain(LOCKED_TEXT, RecipeLoreLine.LineKind.LOCKED)
            },
            unlocked = false,
        )

        /**
         * Describes a recipe the player has unlocked: the result item with the result amount and a lore listing
         * every ingredient, the crafting time and the click actions. Crafting as often as possible is only offered
         * for instant recipes.
         *
         * @param recipe the unlocked recipe
         * @param inventoryCounts the carried amount of each item by [CraftPlanner.countKey]
         */
        fun unlocked(recipe: RecipeDefinition, inventoryCounts: Map<String, Int>): RecipeIcon {
            val lore = buildList {
                add(RecipeLoreLine.Translated("odyssey.recipe.ingredients", RecipeLoreLine.LineKind.HEADING))
                recipe.ingredients.forEach { ingredient ->
                    val carried = inventoryCounts[CraftPlanner.countKey(ingredient.item)] ?: 0
                    add(RecipeLoreLine.IngredientLine(ingredient.amount, ingredient.item.displayName, carried >= ingredient.amount))
                }
                add(RecipeLoreLine.Plain("", RecipeLoreLine.LineKind.EMPTY))
                add(RecipeLoreLine.DurationLine(recipe.duration))
                add(RecipeLoreLine.Translated("odyssey.recipe.click", RecipeLoreLine.LineKind.HINT))
                if (recipe.duration == Duration.ZERO) {
                    add(RecipeLoreLine.Translated("odyssey.recipe.shift-click", RecipeLoreLine.LineKind.HINT))
                }
            }
            return RecipeIcon(
                name = PlainTextComponentSerializer.plainText().serialize(recipe.result.displayName),
                material = materialOf(recipe.result),
                amount = recipe.resultAmount,
                lore = lore,
                unlocked = true,
            )
        }

        /** Returns the base material of [ref]. */
        private fun materialOf(ref: ItemRef): Material = when (ref) {
            is CustomItemRef -> ref.item.material
            is MaterialRef -> ref.material
        }
    }
}

/** Writes durations for players, such as `1 Std 5 Min 30 s`. */
object DurationText {
    /** The translation key of a number of hours. */
    const val HOURS = "odyssey.duration.hours"

    /** The translation key of a number of minutes. */
    const val MINUTES = "odyssey.duration.minutes"

    /** The translation key of a number of seconds. */
    const val SECONDS = "odyssey.duration.seconds"

    /**
     * Formats [duration] in [language] in hours, minutes and seconds, leaving out parts that are zero. Fractions of a
     * second are rounded up, so a running time is never shown as over early.
     *
     * @return the text, zero seconds for a zero or negative duration
     */
    fun format(duration: Duration, language: String): String =
        format(duration) { key, value -> translatePlain(language, key, "value" to value) }

    /**
     * Formats [duration] like [format] in a language, writing each part with [part] from the key of its unit
     * ([HOURS], [MINUTES] or [SECONDS]) and its value.
     */
    internal fun format(duration: Duration, part: (key: String, value: Long) -> String): String {
        val millis = duration.inWholeMilliseconds
        if (millis <= 0) return part(SECONDS, 0)
        val totalSeconds = (millis + 999) / 1000
        val hours = totalSeconds / 3600
        val minutes = totalSeconds % 3600 / 60
        val seconds = totalSeconds % 60
        return buildList {
            if (hours > 0) add(part(HOURS, hours))
            if (minutes > 0) add(part(MINUTES, minutes))
            if (seconds > 0) add(part(SECONDS, seconds))
        }.joinToString(" ")
    }
}
