package dev.slne.surf.odyssey.runtime.paper.content.quests

import dev.slne.surf.odyssey.runtime.paper.common.i18n.odysseyText
import dev.slne.surf.odyssey.runtime.paper.progression.definition.dialog.AnswerKind
import dev.slne.surf.odyssey.runtime.paper.progression.definition.dialog.DialogNodeBuilder
import dev.slne.surf.odyssey.runtime.paper.progression.definition.dialog.NodeAction
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.QuestDefinition

/** The quests of the Odyssey content. */
object Quests {
    /** ID of the lighthouse questline, usable before the quest itself is defined. */
    const val LEUCHTFEUER_ID: String = "leuchtfeuer"

    /** The main questline "Das erloschene Leuchtfeuer", given by Brina. */
    val LEUCHTFEUER: QuestDefinition = leuchtfeuer()

    /** The side quest "Das erste Gericht", given by Koch Anselm. */
    val KOCH_FIRST_DISH: QuestDefinition = kochFirstDish()

    /** All quests in the order they are registered: the one-time quests, then the [RecurringQuests]. */
    val all: List<QuestDefinition> = listOf(LEUCHTFEUER, KOCH_FIRST_DISH) + RecurringQuests.all
}

/** The translation keys of the hover texts that answers share. */
internal object Hints {
    /** Asks the NPC for more. */
    const val ASK = "odyssey.content.hint.ask"

    /** Accepts the quest. */
    const val ACCEPT = "odyssey.content.hint.accept"

    /** Goes on with the conversation. */
    const val CONTINUE = "odyssey.content.hint.continue"

    /** Completes the step. */
    const val COMPLETE = "odyssey.content.hint.complete"

    /** Hands in items. */
    const val HAND_IN = "odyssey.content.hint.hand-in"

    /** Goes back to the node before. */
    const val BACK = "odyssey.content.hint.back"

    /** Opens the station of the NPC. */
    const val OPEN_STATION = "odyssey.content.hint.open-station"
}

/**
 * Returns the translation key [suffix] of the quest [questId], such as `odyssey.content.quest.<questId>.title`.
 */
internal fun questKey(questId: String, suffix: String): String = "odyssey.content.quest.$questId.$suffix"

/**
 * Adds an answer.
 *
 * @param lineKey the translation key of the answer line
 * @param hintKey the translation key of the hover text of the answer, usually one of [Hints]
 * @param action what happens when the answer is picked
 * @param kind how the answer is presented
 */
internal fun DialogNodeBuilder.reply(
    lineKey: String,
    hintKey: String,
    action: NodeAction,
    kind: AnswerKind = AnswerKind.NORMAL,
) {
    answer(odysseyText(lineKey), odysseyText(hintKey), action, kind)
}

/**
 * Adds an answer that ends the conversation.
 *
 * @param lineKey the translation key of the answer line
 */
internal fun DialogNodeBuilder.leave(lineKey: String) {
    answer(odysseyText(lineKey), odysseyText("odyssey.conversation.leave"), NodeAction.Close, AnswerKind.LEAVE)
}

/**
 * Sets the narrated text of the node.
 *
 * @param key the translation key of the text
 */
internal fun DialogNodeBuilder.say(key: String) {
    text = odysseyText(key)
}
