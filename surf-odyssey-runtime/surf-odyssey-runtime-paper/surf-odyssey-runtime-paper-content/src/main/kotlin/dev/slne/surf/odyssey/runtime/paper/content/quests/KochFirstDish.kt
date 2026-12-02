package dev.slne.surf.odyssey.runtime.paper.content.quests

import dev.slne.surf.odyssey.runtime.paper.common.i18n.odysseyText
import dev.slne.surf.odyssey.runtime.paper.content.Items
import dev.slne.surf.odyssey.runtime.paper.content.Npcs
import dev.slne.surf.odyssey.runtime.paper.content.Recipes
import dev.slne.surf.odyssey.runtime.paper.progression.definition.dialog.AnswerKind
import dev.slne.surf.odyssey.runtime.paper.progression.definition.dialog.NodeAction
import dev.slne.surf.odyssey.runtime.paper.progression.definition.item.ref
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.QuestDefinition
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.QuestType
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.quest
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.ItemReward

/** The ID of the side quest of Koch Anselm. */
private const val ID = "koch_first_dish"

/** Returns the translation key [suffix] of the side quest of Koch Anselm. */
private fun key(suffix: String): String = questKey(ID, suffix)

/**
 * Defines the side quest of Koch Anselm: cook one fish soup at the cooking station and turn it in at him for
 * 3 sushi. His nodes can open the cooking station directly.
 */
internal fun kochFirstDish(): QuestDefinition = quest(ID, QuestType.SIDE, Npcs.KOCH) {
    title = odysseyText(key("title"))
    description = odysseyText(key("description"))
    offerNode = "k1"

    step(1, Npcs.KOCH, "k3") {
        description = odysseyText(key("step1"))
        craft(Recipes.FISH_SOUP, 1)
    }

    reward(ItemReward(Items.SUSHI.ref, 3))

    node("k1", Npcs.KOCH) {
        say(key("k1.text"))
        reply(key("k1.reply1"), Hints.ACCEPT, NodeAction.AcceptQuest("k2"), AnswerKind.ACCEPT)
        leave(key("k1.leave"))
    }
    node("k2", Npcs.KOCH) {
        mood = "happy"
        say(key("k2.text"))
        reply(key("to-station"), Hints.OPEN_STATION, NodeAction.OpenStation)
        leave(key("k2.leave"))
    }
    node("k3", Npcs.KOCH) {
        say(key("k3.text"))
        reply(key("k3.reply1"), Hints.COMPLETE, NodeAction.TurnIn("k4"))
        reply(key("to-station"), Hints.OPEN_STATION, NodeAction.OpenStation)
        leave(key("k3.leave"))
    }
    node("k4", Npcs.KOCH) {
        mood = "happy"
        say(key("k4.text"))
        leave(key("k4.leave"))
    }
}
