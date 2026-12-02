package dev.slne.surf.odyssey.runtime.paper.hub.common.placeholder

import dev.slne.surf.odyssey.runtime.paper.common.i18n.localized
import dev.slne.surf.odyssey.runtime.paper.hub.common.HubPlugin
import dev.slne.surf.odyssey.runtime.paper.hub.common.region.PlayerRegionTracker
import dev.slne.surf.odyssey.runtime.paper.progression.menu.ProgressionPlaceholders
import io.github.miniplaceholders.api.Expansion
import net.kyori.adventure.text.Component
import net.kyori.adventure.text.minimessage.tag.Tag
import org.bukkit.entity.Player

/**
 * MiniPlaceholders tags of a hub world: `<odyssey_world>` names the world,
 * `<odyssey_region_name>` the player's region (empty outside), `<odyssey_region>` both joined,
 * plus the progression tags of [ProgressionPlaceholders].
 */
object HubPlaceholders {
    /** The registered expansion, or `null` while the tags are not registered. */
    private var expansion: Expansion? = null

    /** Registers the tags for [hub]. */
    fun register(hub: HubPlugin) {
        expansion = ProgressionPlaceholders.tags(Expansion.builder("odyssey"))
            .audiencePlaceholder(Player::class.java, "world") { player, _, _ ->
                Tag.selfClosingInserting(hub.worldDisplayName.localized(player))
            }
            .audiencePlaceholder(Player::class.java, "region_name") { player, _, _ ->
                Tag.selfClosingInserting(PlayerRegionTracker.regionOf(player)?.displayName?.localized(player) ?: Component.empty())
            }
            .audiencePlaceholder(Player::class.java, "region") { player, _, _ ->
                val combined = RegionDisplay.combined(hub.worldDisplayName, PlayerRegionTracker.regionOf(player)?.displayName)
                Tag.selfClosingInserting(combined.localized(player))
            }
            .build()
            .also { it.register() }
    }

    /** Removes the tags. */
    fun unregister() {
        expansion?.unregister()
        expansion = null
    }
}
