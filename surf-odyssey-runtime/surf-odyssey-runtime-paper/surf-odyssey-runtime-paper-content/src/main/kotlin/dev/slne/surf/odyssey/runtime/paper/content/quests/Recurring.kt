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
import dev.slne.surf.odyssey.runtime.paper.progression.definition.npc.NpcDefinition
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.QuestDefinition
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.QuestStepBuilder
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.QuestType
import dev.slne.surf.odyssey.runtime.paper.progression.definition.quest.quest
import dev.slne.surf.odyssey.runtime.paper.progression.definition.requirement.Requirement
import dev.slne.surf.odyssey.runtime.paper.progression.definition.requirement.Requirements
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.CurrencyReward
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.ItemReward
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.QuestReward
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.RecipeReward
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.TitleReward
import dev.slne.surf.odyssey.runtime.paper.progression.definition.reward.ToolReward
import org.bukkit.Material
import org.bukkit.entity.EntityType

/**
 * The quests of the recurring pools: dailies from Olek, weeklies from Mira and monthlies from Ysa. The texts of each
 * quest are the keys `odyssey.content.quest.<id>.*` (see [recurring]).
 */
object RecurringQuests {
    /** Daily: bring Olek 16 cod for 30 coins and 2 smoked fish. */
    val DAILY_COD: QuestDefinition = recurring(
        id = "daily_cod",
        type = QuestType.DAILY,
        giver = Npcs.OLEK,
        delivers = true,
        rewards = listOf(CurrencyReward("coins", 30.0), ItemReward(Items.SMOKED_FISH.ref, 2)),
    ) {
        deliver(Material.COD.ref, 16, Npcs.OLEK)
    }

    /** Daily: chop 32 spruce logs in `north_forest_spruce` for 30 coins and 2 copper sheets. */
    val DAILY_SPRUCE: QuestDefinition = recurring(
        id = "daily_spruce",
        type = QuestType.DAILY,
        giver = Npcs.OLEK,
        rewards = listOf(CurrencyReward("coins", 30.0), ItemReward(Items.COPPER_SHEET.ref, 2)),
    ) {
        harvest(Material.SPRUCE_LOG, 32, "north_forest_spruce")
    }

    /** Daily: kill 3 wolves in `north_wolves` for 40 coins and 1 lamp oil. */
    val DAILY_WOLVES: QuestDefinition = recurring(
        id = "daily_wolves",
        type = QuestType.DAILY,
        giver = Npcs.OLEK,
        rewards = listOf(CurrencyReward("coins", 40.0), ItemReward(Items.LANTERN_OIL.ref, 1)),
    ) {
        kill(EntityType.WOLF, 3, "north_wolves")
    }

    /**
     * Weekly: mine 64 ores in `north_mine_ridge` for the fish platter recipe. Offered once the lighthouse questline
     * has reached its third step, which opens the mine.
     */
    val WEEKLY_ORE: QuestDefinition = recurring(
        id = "weekly_ore",
        type = QuestType.WEEKLY,
        giver = Npcs.MIRA,
        mood = "thinking",
        requirement = Requirements.questStepReached(Quests.LEUCHTFEUER_ID, 2),
        rewards = listOf(RecipeReward(Recipes.FISH_PLATTER)),
    ) {
        harvest(Material.IRON_ORE, 24, "north_mine_ridge")
        harvest(Material.DEEPSLATE_IRON_ORE, 16, "north_mine_ridge")
        harvest(Material.COAL_ORE, 24, "north_mine_ridge")
    }

    /** Weekly: craft sushi 5 times for 120 coins. */
    val WEEKLY_COOK: QuestDefinition = recurring(
        id = "weekly_cook",
        type = QuestType.WEEKLY,
        giver = Npcs.MIRA,
        rewards = listOf(CurrencyReward("coins", 120.0)),
    ) {
        craft(Recipes.SUSHI, 5)
    }

    /** Monthly: catch 200 fish in `north_lake`, 140 cod and 60 salmon, for the title "Angler vom Ostkai". */
    val MONTHLY_ANGLER: QuestDefinition = recurring(
        id = "monthly_angler",
        type = QuestType.MONTHLY,
        giver = Npcs.YSA,
        mood = "mystic",
        rewards = listOf(TitleReward(Titles.ANGLER)),
    ) {
        fish(140, material = Material.COD, regionId = "north_lake")
        fish(60, material = Material.SALMON, regionId = "north_lake")
    }

    /** Monthly: make 10 fish platters for the pit pickaxe. Offered once the fish platter recipe is unlocked. */
    val MONTHLY_FEAST: QuestDefinition = recurring(
        id = "monthly_feast",
        type = QuestType.MONTHLY,
        giver = Npcs.YSA,
        mood = "mystic",
        requirement = Requirements.recipeUnlocked(Recipes.FISH_PLATTER),
        rewards = listOf(ToolReward(Tools.PIT_PICKAXE)),
    ) {
        craft(Recipes.FISH_PLATTER, 10)
    }

    /** All recurring quests in the order they are registered. */
    val all: List<QuestDefinition> = listOf(
        DAILY_COD, DAILY_SPRUCE, DAILY_WOLVES, WEEKLY_ORE, WEEKLY_COOK, MONTHLY_ANGLER, MONTHLY_FEAST,
    )
}

/** Returns the translation key [suffix] shared by the answers of all recurring quests. */
private fun sharedKey(suffix: String): String = "odyssey.content.recurring.$suffix"

/**
 * Defines a recurring quest with one step at its giver and the nodes `<id>_offer`, `<id>_accepted`, `<id>_progress`,
 * `<id>_done` and, for delivery quests, `<id>_delivered`.
 *
 * In a delivery quest the progress node hands the items in and leads to the delivered node, which turns the quest
 * in; it also offers to turn in directly once the items were handed in. Other quests are turned in from the progress
 * node.
 *
 * The texts are the keys `odyssey.content.quest.<id>.` followed by `title`, `step` (the description of the quest and
 * of its only step), `offer`, `accept`, `accepted`, `progress`, `turn-in`, `done` and, for delivery quests,
 * `delivered`.
 *
 * @param id the quest ID
 * @param type the recurring quest type
 * @param giver the NPC that gives the quest and takes it back
 * @param delivers whether the step hands items to the giver
 * @param mood the portrait mood of the giver in the offer and done nodes
 * @param requirement requirement a player must meet to be offered the quest
 * @param rewards the quest rewards
 * @param objectives adds the objectives of the step
 */
private fun recurring(
    id: String,
    type: QuestType,
    giver: NpcDefinition,
    delivers: Boolean = false,
    mood: String = NpcDefinition.NEUTRAL_MOOD,
    requirement: Requirement = Requirements.ALWAYS,
    rewards: List<QuestReward>,
    objectives: QuestStepBuilder.() -> Unit,
): QuestDefinition = quest(id, type, giver) {
    this.title = odysseyText(questKey(id, "title"))
    description = odysseyText(questKey(id, "step"))
    offerNode = "${id}_offer"
    this.requirement = requirement

    step(1, giver, "${id}_progress") {
        description = odysseyText(questKey(id, "step"))
        objectives()
    }
    rewards.forEach(::reward)

    node("${id}_offer", giver) {
        this.mood = mood
        say(questKey(id, "offer"))
        reply(questKey(id, "accept"), Hints.ACCEPT, NodeAction.AcceptQuest("${id}_accepted"), AnswerKind.ACCEPT)
        leave(sharedKey("decline"))
    }
    node("${id}_accepted", giver) {
        say(questKey(id, "accepted"))
        leave(sharedKey("see-you"))
    }
    node("${id}_progress", giver) {
        say(questKey(id, "progress"))
        if (delivers) {
            reply(questKey(id, "turn-in"), Hints.HAND_IN, NodeAction.DeliverItems("${id}_delivered"))
            reply(sharedKey("already-brought"), Hints.COMPLETE, NodeAction.TurnIn("${id}_done"))
        } else {
            reply(questKey(id, "turn-in"), Hints.COMPLETE, NodeAction.TurnIn("${id}_done"))
        }
        leave(sharedKey("still-working"))
    }
    if (delivers) {
        node("${id}_delivered", giver) {
            say(questKey(id, "delivered"))
            reply(sharedKey("welcome"), Hints.COMPLETE, NodeAction.TurnIn("${id}_done"))
        }
    }
    node("${id}_done", giver) {
        this.mood = mood
        say(questKey(id, "done"))
        leave(sharedKey("next-time"))
    }
}
