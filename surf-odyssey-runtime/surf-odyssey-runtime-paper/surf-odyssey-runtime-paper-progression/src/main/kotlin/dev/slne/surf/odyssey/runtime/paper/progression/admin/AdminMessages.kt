package dev.slne.surf.odyssey.runtime.paper.progression.admin

import java.nio.file.Path

/**
 * A text of the admin commands: the Odyssey text [key] with its [placeholders], rendered in the language of the
 * command sender.
 */
class AdminText(val key: String, vararg val placeholders: Pair<String, Any?>)

/** The texts the admin commands send. */
object AdminMessages {
    /** Names a quest ID that no quest has. */
    fun unknownQuest(id: String) = AdminText("odyssey.admin.unknown-quest", "id" to id)

    /** Names a recipe ID that no recipe has. */
    fun unknownRecipe(id: String) = AdminText("odyssey.admin.unknown-recipe", "id" to id)

    /** Names a title ID that no title has. */
    fun unknownTitle(id: String) = AdminText("odyssey.admin.unknown-title", "id" to id)

    /** Names an item ID that no custom item has. */
    fun unknownItem(id: String) = AdminText("odyssey.admin.unknown-item", "id" to id)

    /** Names a tool ID that no tool has. */
    fun unknownTool(id: String) = AdminText("odyssey.admin.unknown-tool", "id" to id)

    /** Names an NPC ID that no NPC has. */
    fun unknownNpc(id: String) = AdminText("odyssey.admin.unknown-npc", "id" to id)

    /** Names a station ID that no station has. */
    fun unknownStation(id: String) = AdminText("odyssey.admin.unknown-station", "id" to id)

    /** Says that [player] is running another operation. */
    fun busy(player: String) = AdminText("odyssey.admin.busy", "player" to player)

    /** Says that [player] lacks items. */
    fun missingItems(player: String) = AdminText("odyssey.admin.missing-items", "player" to player)

    /** Says that the progression service is unreachable. */
    fun serviceUnavailable() = AdminText("odyssey.admin.service-unavailable")

    /** Says that the service refused an operation for [reason]. */
    fun rejected(reason: String) = AdminText("odyssey.admin.rejected", "reason" to reason)

    /** Says that the state of [player] is not loaded. */
    fun stateNotLoaded(player: String) = AdminText("odyssey.admin.state-not-loaded", "player" to player)

    /** Says that [player] has not accepted [quest]. */
    fun questNotAccepted(player: String, quest: String) =
        AdminText("odyssey.admin.quest-not-accepted", "player" to player, "quest" to quest)

    /** Says that [quest] is not active for [player]. */
    fun questNotActive(player: String, quest: String) =
        AdminText("odyssey.admin.quest-not-active", "player" to player, "quest" to quest)

    /** Says that [tool] has at most level [max]. */
    fun maxLevel(tool: String, max: Int) = AdminText("odyssey.admin.max-level", "tool" to tool, "max" to max)

    /** Says that the main hand holds no tool. */
    fun noToolInHand() = AdminText("odyssey.admin.no-tool-in-hand")

    /** Says that the held tool [toolId] is not part of the content. */
    fun toolNotKnown(toolId: String) = AdminText("odyssey.admin.tool-not-known", "tool" to toolId)

    /** Says that [tool] is now on [level]. */
    fun levelSet(tool: String, level: Int) = AdminText("odyssey.admin.level-set", "tool" to tool, "level" to level)

    /** Says that no tool is registered with the given ID. */
    fun toolNotRegistered() = AdminText("odyssey.admin.tool-not-registered")

    /** Says that the admin looks at no block. */
    fun noBlockTargeted() = AdminText("odyssey.admin.no-block-targeted")

    /** Says that the placement file was written to [path]. */
    fun saved(path: Path) = AdminText("odyssey.admin.saved", "path" to path.toString())

    /** Says that [path] exists and is not overwritten. */
    fun fileExists(path: Path) = AdminText("odyssey.admin.file-exists", "path" to path.toString())

    /** Says that writing [path] failed for [reason]. */
    fun saveFailed(path: Path, reason: String?) =
        AdminText("odyssey.admin.save-failed", "path" to path.toString(), "reason" to reason.toString())

    /** Says that [quest] was given to [player]. */
    fun questGiven(quest: String, player: String) =
        AdminText("odyssey.admin.quest-given", "quest" to quest, "player" to player)

    /** Says that [quest] was completed for [player]. */
    fun questCompleted(quest: String, player: String) =
        AdminText("odyssey.admin.quest-completed", "quest" to quest, "player" to player)

    /** Says that [quest] was reset for [player]. */
    fun questReset(quest: String, player: String) =
        AdminText("odyssey.admin.quest-reset", "quest" to quest, "player" to player)

    /** Says that [recipe] was unlocked for [player]. */
    fun recipeGiven(recipe: String, player: String) =
        AdminText("odyssey.admin.recipe-given", "recipe" to recipe, "player" to player)

    /** Says that [recipe] was taken from [player]. */
    fun recipeTaken(recipe: String, player: String) =
        AdminText("odyssey.admin.recipe-taken", "recipe" to recipe, "player" to player)

    /** Says that [title] was given to [player]. */
    fun titleGiven(title: String, player: String) =
        AdminText("odyssey.admin.title-given", "title" to title, "player" to player)

    /** Says that [title] was taken from [player]. */
    fun titleTaken(title: String, player: String) =
        AdminText("odyssey.admin.title-taken", "title" to title, "player" to player)

    /** Says that [amount] of [item] were given to [player]. */
    fun itemGiven(item: String, amount: Int, player: String) =
        AdminText("odyssey.admin.item-given", "item" to item, "amount" to amount, "player" to player)

    /** Says that [tool] on [level] was given to [player]. */
    fun toolGiven(tool: String, level: Int, player: String) =
        AdminText("odyssey.admin.tool-given", "tool" to tool, "level" to level, "player" to player)
}
