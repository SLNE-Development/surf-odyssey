package dev.slne.surf.odyssey.runtime.paper.progression

import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.odyssey.runtime.paper.common.i18n.localized
import dev.slne.surf.odyssey.runtime.paper.common.i18n.sendTranslated
import net.kyori.adventure.text.Component
import org.bukkit.Sound
import org.bukkit.entity.Player

/**
 * The chat messages the progression engine sends to players, in each player's language. Content texts passed in
 * (quest titles, step descriptions, item names) are resolved in the same language.
 */
object ProgressionMessages {
    /** Tells [player] that a feature cannot be used while the progression service is unreachable. */
    fun unavailable(player: Player) = player.sendTranslated("odyssey.progression.unavailable")

    /** Tells [player] that items needed for an action are missing. */
    fun missingItems(player: Player) = player.sendTranslated("odyssey.progression.missing-items")

    /** Tells [player] that items did not fit into the inventory and wait in the pickup box. */
    fun leftInPickupBox(player: Player) = player.sendTranslated("odyssey.progression.left-in-pickup-box")

    /** Tells [player] that [count] deliveries wait in the pickup box. */
    fun deliveriesWaiting(player: Player, count: Int) =
        player.sendTranslated("odyssey.progression.deliveries-waiting", "count" to count)

    /** Tells [player] that the inventory has no room for a delivery. */
    fun inventoryFull(player: Player) = player.sendTranslated("odyssey.progression.inventory-full")

    /** Tells [player] that a delivery was already picked up. */
    fun deliveryGone(player: Player) = player.sendTranslated("odyssey.progression.delivery-gone")

    /** Tells [player] that the item of a delivery could not be restored. */
    fun deliveryBroken(player: Player) = player.sendTranslated("odyssey.progression.delivery-broken")

    /** Tells [player] that an objective of the step described by [step] is met and plays a chime. */
    fun objectiveDone(player: Player, step: Component) {
        player.sendTranslated("odyssey.progression.objective-done", "step" to step.localized(player))
        player.playSound(true) {
            type(Sound.ENTITY_EXPERIENCE_ORB_PICKUP)
        }
    }

    /** Tells [player] that the quest titled [title] is completed. */
    fun questCompleted(player: Player, title: Component) =
        player.sendTranslated("odyssey.progression.quest-completed", "quest" to title.localized(player))

    /** Tells [player] that [amount] items named [name] were crafted. */
    fun crafted(player: Player, amount: Int, name: Component) =
        player.sendTranslated("odyssey.progression.crafted", "amount" to amount, "item" to name.localized(player))

    /** Tells [player] that a station job for [name] started and is ready after [duration], written for players. */
    fun jobStarted(player: Player, name: Component, duration: String) = player.sendTranslated(
        "odyssey.progression.job-started",
        "item" to name.localized(player),
        "duration" to duration
    )

    /** Tells [player] that the station job for [name] was collected. */
    fun jobCollected(player: Player, name: Component) =
        player.sendTranslated("odyssey.progression.job-collected", "item" to name.localized(player))

    /** Tells [player] that the item named [name] was bought. */
    fun bought(player: Player, name: Component) =
        player.sendTranslated("odyssey.progression.bought", "item" to name.localized(player))

    /** Tells [player] that the recipe for the item named [name] was learned. */
    fun recipeLearned(player: Player, name: Component) =
        player.sendTranslated("odyssey.progression.recipe-learned", "item" to name.localized(player))

    /** Tells [player] that research with the Odyssey book follows soon. */
    fun researchSoon(player: Player) = player.sendTranslated("odyssey.progression.research-soon")

    /** Tells [player] that the title [display] is now shown. */
    fun titleChanged(player: Player, display: Component) =
        player.sendTranslated("odyssey.progression.title-changed", "title" to display.localized(player))

    /** Tells [player] that no title is shown any more. */
    fun titleCleared(player: Player) = player.sendTranslated("odyssey.progression.title-cleared")

    /** Tells [player] that a title cannot be shown because the player has not earned it. */
    fun titleNotEarned(player: Player) = player.sendTranslated("odyssey.progression.title-not-earned")

    /** Tells [player] that the item of the last hotbar slot was put into the pickup box to make room for the book. */
    fun bookSlotStashed(player: Player) = player.sendTranslated("odyssey.progression.book-slot-stashed")
}
