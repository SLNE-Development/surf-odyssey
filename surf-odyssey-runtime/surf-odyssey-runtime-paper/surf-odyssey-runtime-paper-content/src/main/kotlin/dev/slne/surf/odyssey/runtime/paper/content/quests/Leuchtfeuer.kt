package dev.slne.surf.odyssey.runtime.paper.content.quests

import dev.slne.surf.odyssey.runtime.paper.common.i18n.odysseyText
import dev.slne.surf.odyssey.runtime.paper.content.Items
import dev.slne.surf.odyssey.runtime.paper.content.Npcs
import dev.slne.surf.odyssey.runtime.paper.content.Recipes
import dev.slne.surf.odyssey.runtime.paper.content.Titles
import dev.slne.surf.odyssey.runtime.paper.content.Tools
import dev.slne.surf.odyssey.runtime.paper.progression.definition.dialog.AnswerKind
import dev.slne.surf.odyssey.runtime.paper.progression.definition.dialog.NodeAction
import dev.slne.surf.odyssey.runtime.paper.progression.definition.item.ref
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.QuestDefinition
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.QuestType
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.quest
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.CurrencyReward
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.RecipeReward
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.TitleReward
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.ToolReward
import org.bukkit.Material

/** Returns the translation key [suffix] of the lighthouse questline. */
private fun key(suffix: String): String = questKey(Quests.LEUCHTFEUER_ID, suffix)

/**
 * Defines the lighthouse questline, offered by Brina in four steps:
 *
 * 1. talk to Olek at the pier,
 * 2. catch 5 salmon in the region `north_lake` and turn them in at Olek, which unlocks the bait worm recipe,
 * 3. bring Mira 12 ink sacs,
 * 4. bring Ysa 3 lamp oil.
 *
 * Completing it grants the title "Hüter des Leuchtfeuers", the drill bit recipe, the harbour rod and 200 coins.
 * Every step whose objective is already met offers an answer that turns it in directly, so a conversation that ended
 * early can be picked up again.
 */
internal fun leuchtfeuer(): QuestDefinition = quest(Quests.LEUCHTFEUER_ID, QuestType.MAIN, Npcs.BRINA) {
    title = odysseyText(key("title"))
    description = odysseyText(key("description"))
    offerNode = "b1"

    step(1, Npcs.OLEK, "o1") {
        description = odysseyText(key("step1"))
        talkTo(Npcs.OLEK, "o1")
    }
    step(1, Npcs.OLEK, "o5") {
        description = odysseyText(key("step2"))
        fish(5, material = Material.SALMON, regionId = "north_lake")
        reward(RecipeReward(Recipes.BAIT_WORM))
    }
    step(1, Npcs.MIRA, "m1") {
        description = odysseyText(key("step3"))
        deliver(Material.INK_SAC.ref, 12, Npcs.MIRA)
    }
    step(1, Npcs.YSA, "y1") {
        description = odysseyText(key("step4"))
        deliver(Items.LANTERN_OIL.ref, 3, Npcs.YSA)
    }

    reward(TitleReward(Titles.LIGHTKEEPER))
    reward(RecipeReward(Recipes.DRILL_BIT))
    reward(ToolReward(Tools.HARBOR_ROD))
    reward(CurrencyReward("coins", 200.0))

    node("b1", Npcs.BRINA) {
        mood = "worried"
        say(key("b1.text"))
        reply(key("b1.reply1"), Hints.ASK, NodeAction.Goto("b2"))
        reply(key("b1.reply2"), Hints.ACCEPT, NodeAction.AcceptQuest("b3"), AnswerKind.ACCEPT)
        leave(key("b1.leave"))
    }
    node("b2", Npcs.BRINA) {
        mood = "worried"
        say(key("b2.text"))
        reply(key("b2.reply1"), Hints.ACCEPT, NodeAction.AcceptQuest("b3"), AnswerKind.ACCEPT)
        reply(key("b2.reply2"), Hints.BACK, NodeAction.Goto("b1"))
    }
    node("b3", Npcs.BRINA) {
        mood = "happy"
        say(key("b3.text"))
        leave(key("b3.leave"))
    }

    node("o1", Npcs.OLEK) {
        say(key("o1.text"))
        reply(key("o1.reply1"), Hints.ASK, NodeAction.CompleteTalk("o2"))
        reply(key("o1.reply2"), Hints.ASK, NodeAction.Goto("o3"))
        reply(key("o1.reply3"), Hints.CONTINUE, NodeAction.TurnIn("o4"))
        leave(key("o1.leave"))
    }
    node("o3", Npcs.OLEK) {
        say(key("o3.text"))
        reply(key("o3.reply1"), Hints.ASK, NodeAction.CompleteTalk("o2"))
    }
    node("o2", Npcs.OLEK) {
        say(key("o2.text"))
        reply(key("o2.reply1"), Hints.CONTINUE, NodeAction.TurnIn("o4"))
    }
    node("o4", Npcs.OLEK) {
        say(key("o4.text"))
        leave(key("o4.leave"))
    }
    node("o5", Npcs.OLEK) {
        say(key("o5.text"))
        reply(key("o5.reply1"), Hints.COMPLETE, NodeAction.TurnIn("o6"))
        leave(key("o5.leave"))
    }
    node("o6", Npcs.OLEK) {
        mood = "happy"
        say(key("o6.text"))
        leave(key("o6.leave"))
    }

    node("m1", Npcs.MIRA) {
        mood = "thinking"
        say(key("m1.text"))
        reply(key("m1.reply1"), Hints.ASK, NodeAction.Goto("m2"))
        reply(key("m1.reply2"), Hints.CONTINUE, NodeAction.TurnIn("m4"))
        leave(key("m1.leave"))
    }
    node("m2", Npcs.MIRA) {
        meta = odysseyText(key("m2.meta"))
        say(key("m2.text"))
        reply(key("m2.reply1"), Hints.HAND_IN, NodeAction.DeliverItems("m3"))
        leave(key("m2.leave"))
    }
    node("m3", Npcs.MIRA) {
        mood = "thinking"
        say(key("m3.text"))
        reply(key("m3.reply1"), Hints.CONTINUE, NodeAction.TurnIn("m4"))
    }
    node("m4", Npcs.MIRA) {
        say(key("m4.text"))
        leave(key("m4.leave"))
    }

    node("y1", Npcs.YSA) {
        mood = "mystic"
        say(key("y1.text"))
        reply(key("y1.reply1"), Hints.HAND_IN, NodeAction.DeliverItems("y3"))
        reply(key("y1.reply2"), Hints.ASK, NodeAction.Goto("y4"))
        reply(key("y1.reply3"), Hints.CONTINUE, NodeAction.TurnIn("y2"))
        leave(key("y1.leave"))
    }
    node("y4", Npcs.YSA) {
        mood = "mystic"
        say(key("y4.text"))
        reply(key("y4.reply1"), Hints.BACK, NodeAction.Goto("y1"))
    }
    node("y3", Npcs.YSA) {
        say(key("y3.text"))
        reply(key("y3.reply1"), Hints.COMPLETE, NodeAction.TurnIn("y2"))
    }
    node("y2", Npcs.YSA) {
        mood = "mystic"
        say(key("y2.text"))
        leave(key("y2.leave"))
    }
}
