@file:Suppress("UnstableApiUsage")

package dev.slne.surf.odyssey.runtime.paper.progression.menu

import dev.slne.surf.api.core.messages.builder.SurfComponentBuilder
import dev.slne.surf.api.paper.dialog.base
import dev.slne.surf.api.paper.dialog.builder.actionButton
import dev.slne.surf.api.paper.dialog.dialog
import dev.slne.surf.api.paper.dialog.type
import dev.slne.surf.odyssey.runtime.paper.common.i18n.language
import dev.slne.surf.odyssey.runtime.paper.common.i18n.localized
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translatePlain
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playNoSound
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playYesSound
import dev.slne.surf.odyssey.runtime.paper.progression.Progression
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.QuestDefinition
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.QuestType
import dev.slne.surf.odyssey.runtime.paper.progression.quest.QuestEngine
import io.papermc.paper.dialog.Dialog
import io.papermc.paper.registry.data.dialog.ActionButton
import org.bukkit.entity.Player
import java.time.Duration

/**
 * The quest book: the active quests of the player with their current step and counts, the recurring quests of the
 * current periods with their remaining time, and the completed quests. Each active quest can be tracked, and
 * abandonable ones can be abandoned after a confirmation. The dialog is built for each show, in the player's
 * language.
 */
object QuestBookDialog {
    /** The width of the text blocks of the dialog. */
    private const val TEXT_WIDTH = 300

    /** The key of the title of the dialog. */
    private const val TITLE = "odyssey.quest-book.title"

    /**
     * Shows the quest book to [player], or a notice that it is not available while the progression service or the
     * player's state is not.
     */
    fun show(player: Player) {
        val runtime = Progression.runtimeOrNull
        val progression = runtime?.store?.get(player.uniqueId)
        if (runtime == null || progression == null || !runtime.store.isAvailableFor(player.uniqueId)) {
            showUnavailable(player, TITLE)
            return
        }
        val book = QuestBookEntries.build(runtime.registry, progression.state, runtime.clock.instant())
        player.showDialog(build(player.language(), book))
    }

    /** Builds the quest book dialog showing [book] in [language]. */
    private fun build(language: String, book: QuestBookSections): Dialog = dialog {
        base {
            title(translate(language, TITLE))
            body {
                plainMessage(TEXT_WIDTH) { activeSection(language, book.active) }
                plainMessage(TEXT_WIDTH) { recurringSection(language, book.recurring) }
                plainMessage(TEXT_WIDTH) { completedSection(language, book) }
            }
        }
        val buttons = book.active.flatMap { buttonsOf(language, it) }
        val close = translate(language, "odyssey.quest-book.close")
        type {
            if (buttons.isEmpty()) {
                notice { label(close) }
            } else {
                multiAction(buttons) {
                    columns(2)
                    exitAction { label(close) }
                }
            }
        }
    }

    /** Builds the track button of [entry] unless it is tracked, and its abandon button if it is abandonable. */
    private fun buttonsOf(language: String, entry: ActiveQuestEntry): List<ActionButton> = buildList {
        val title = entry.quest.title.localized(language)
        if (!entry.tracked) {
            add(actionButton {
                label(translate(language, "odyssey.quest-book.track", "quest" to title))
                action { playerCallback { player -> track(player, entry.quest) } }
            })
        }
        if (entry.abandonable) {
            add(actionButton {
                label(translate(language, "odyssey.quest-book.abandon", "quest" to title))
                action { playerCallback { player -> player.showDialog(confirmAbandon(language, entry.quest)) } }
            })
        }
    }

    /** Builds the dialog that asks in [language] whether [quest] should really be abandoned. */
    private fun confirmAbandon(language: String, quest: QuestDefinition): Dialog = dialog {
        base {
            title(translate(language, "odyssey.quest-book.abandon.title"))
            body {
                plainMessage(
                    translate(language, "odyssey.quest-book.abandon.question", "quest" to quest.title.localized(language)),
                    TEXT_WIDTH
                )
            }
        }
        type {
            confirmation {
                yes {
                    label(translate(language, "odyssey.quest-book.abandon.confirm"))
                    action { playerCallback { player -> abandon(player, quest) } }
                }
                no {
                    label(translate(language, "odyssey.quest-book.abandon.back"))
                    action {
                        playerCallback { player ->
                            player.playNoSound()
                            show(player)
                        }
                    }
                }
            }
        }
    }

    /** Tracks [quest] for [player] and shows the quest book again. */
    private fun track(player: Player, quest: QuestDefinition) = launchMenuAction(player) {
        QuestEngine.track(player, quest)
        player.playYesSound()
        show(player)
    }

    /** Abandons [quest] for [player] and shows the quest book again. */
    private fun abandon(player: Player, quest: QuestDefinition) = launchMenuAction(player) {
        if (QuestEngine.abandon(player, quest)) player.playYesSound() else player.playNoSound()
        show(player)
    }

    /** Appends the section of the active quests in [language]. */
    private fun SurfComponentBuilder.activeSection(language: String, active: List<ActiveQuestEntry>) {
        append(translate(language, "odyssey.quest-book.active"))
        if (active.isEmpty()) {
            appendNewline()
            append(translate(language, "odyssey.quest-book.active.empty"))
        }
        active.forEach { entry ->
            appendNewline()
            typeLabel(language, entry.quest.type)
            appendSpace()
            append(entry.quest.title.localized(language))
            if (entry.tracked) append(translate(language, "odyssey.quest-book.tracked"))
            val step = entry.quest.steps[entry.progress.step]
            appendNewline()
            spacer("  ")
            append(step.description.localized(language))
            entry.progress.counts.forEachIndexed { index, count ->
                spacer(" · ")
                variableValue("$count/${step.objectives[index].amount}")
            }
        }
    }

    /** Appends the section of the recurring quests in [language]. */
    private fun SurfComponentBuilder.recurringSection(language: String, recurring: List<RecurringQuestEntry>) {
        append(translate(language, "odyssey.quest-book.recurring"))
        if (recurring.isEmpty()) {
            appendNewline()
            append(translate(language, "odyssey.quest-book.recurring.empty"))
        }
        recurring.forEach { entry ->
            appendNewline()
            typeLabel(language, entry.quest.type)
            appendSpace()
            append(entry.quest.title.localized(language))
            spacer(" · ")
            append(
                translate(
                    language,
                    when (entry.status) {
                        RecurringStatus.OPEN -> "odyssey.quest-book.status.open"
                        RecurringStatus.ACTIVE -> "odyssey.quest-book.status.active"
                        RecurringStatus.COMPLETED -> "odyssey.quest-book.status.completed"
                    }
                )
            )
            append(translate(language, "odyssey.quest-book.remaining", "time" to formatRemaining(language, entry.remaining)))
        }
    }

    /** Appends the section of the completed quests in [language]. */
    private fun SurfComponentBuilder.completedSection(language: String, book: QuestBookSections) {
        append(translate(language, "odyssey.quest-book.completed", "count" to book.completedCount))
        book.recentlyCompleted.forEach { quest ->
            appendNewline()
            typeLabel(language, quest.type)
            appendSpace()
            append(quest.title.localized(language))
        }
    }

    /** Appends the name of [type] in [language], in the color of its kind. */
    private fun SurfComponentBuilder.typeLabel(language: String, type: QuestType) {
        append(translate(language, "odyssey.quest.type.${type.name.lowercase()}"))
    }

    /**
     * Formats [remaining] in [language] as days and hours, or hours and minutes below one day, for example
     * `14 Std. 5 Min.`.
     */
    private fun formatRemaining(language: String, remaining: Duration): String {
        val minutes = remaining.toMinutes().coerceAtLeast(0)
        val days = minutes / (24 * 60)
        val hours = minutes / 60 % 24
        return when {
            days > 0 -> translatePlain(language, "odyssey.time.days-hours", "days" to days, "hours" to hours)
            hours > 0 -> translatePlain(language, "odyssey.time.hours-minutes", "hours" to hours, "minutes" to minutes % 60)
            else -> translatePlain(language, "odyssey.time.minutes", "minutes" to minutes % 60)
        }
    }
}
