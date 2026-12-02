package dev.slne.surf.odyssey.runtime.paper.hub.common.travel

import dev.slne.surf.core.api.SurfCoreApi
import dev.slne.surf.core.api.server.state.SurfServerState
import dev.slne.surf.odyssey.runtime.paper.common.i18n.sendTranslated
import dev.slne.surf.odyssey.runtime.paper.hub.common.HubPlugin
import kotlinx.coroutines.CancellationException
import org.bukkit.entity.Player
import java.util.logging.Level

/** The steps of a journey that touch the network and the traveller. */
internal interface TravelGateway {
    /** Returns the servers of the target category. */
    suspend fun candidates(): Collection<ServerCandidate>

    /** Leaves word that the traveller is about to arrive on [targetServer]. */
    suspend fun announceArrival(targetServer: String)

    /** Sends the traveller to [targetServer] and returns whether the transfer succeeded. */
    suspend fun transfer(targetServer: String): Boolean

    /** Takes back the word left by [announceArrival]. */
    suspend fun withdrawArrival()

    /** Shows the traveller the error message with the translation key [message]. */
    fun tell(message: String)

    /** Records that the journey broke off with [exception]. */
    fun logFailure(exception: Exception)
}

/** Sends players to the least crowded server of a world category. */
object HubTravel {
    /** Translation key of the message shown when no server of the target category is running. */
    const val UNREACHABLE = "odyssey.hub.travel.unreachable"

    /** Translation key of the message shown when the transfer to the chosen server fails. */
    const val FAILED = "odyssey.hub.travel.failed"

    /**
     * Sends [player] to the running server of [category] with the fewest players and returns whether it worked.
     *
     * Before the transfer, the arrival is announced so that the target server places the player in front of
     * the portal leading back to this server's category.
     */
    suspend fun send(player: Player, category: String): Boolean = travel(PlayerGateway(player, category))

    /**
     * Chooses a target among the gateway's candidates and sends the traveller there through [gateway].
     *
     * Without a running candidate the traveller is told so and nothing else happens. Otherwise the arrival is
     * announced, the traveller is transferred, and if the transfer fails the announcement is withdrawn and the
     * traveller is told so. If a step throws, an announcement already made is withdrawn as far as possible, the
     * error is logged and the traveller is told that the journey failed.
     *
     * @return whether the traveller was transferred
     */
    internal suspend fun travel(gateway: TravelGateway): Boolean {
        var announced = false
        try {
            val target = ServerChooser.choose(gateway.candidates())
            if (target == null) {
                gateway.tell(UNREACHABLE)
                return false
            }
            announced = true
            gateway.announceArrival(target.name)
            if (gateway.transfer(target.name)) return true
            announced = false
            gateway.withdrawArrival()
            gateway.tell(FAILED)
            return false
        } catch (exception: CancellationException) {
            throw exception
        } catch (exception: Exception) {
            if (announced) {
                try {
                    gateway.withdrawArrival()
                } catch (cancellation: CancellationException) {
                    throw cancellation
                } catch (_: Exception) {
                }
            }
            gateway.logFailure(exception)
            gateway.tell(FAILED)
            return false
        }
    }

    /** Carries out a journey of [player] to [category] through surf-core and the arrival cache. */
    private class PlayerGateway(private val player: Player, private val category: String) : TravelGateway {
        /** Returns the servers of [category] as surf-core knows them. */
        override suspend fun candidates(): Collection<ServerCandidate> = SurfCoreApi.getServerByCategory(category)
            .map { ServerCandidate(it.name, it.state == SurfServerState.RUNNING, it.getPlayerCount()) }

        /** Stores an arrival ticket from this server's category to [targetServer]. */
        override suspend fun announceArrival(targetServer: String) =
            ArrivalCache.put(player.uniqueId, ArrivalTicket(SurfCoreApi.getCurrentServerCategory(), targetServer))

        /** Sends the player to [targetServer]; fails if surf-core does not know the player or the server. */
        override suspend fun transfer(targetServer: String): Boolean {
            val surfPlayer = SurfCoreApi.player(player.uniqueId).takeIf { it.isOnline } ?: return false
            val server = SurfCoreApi.getServerByName(targetServer) ?: return false
            return surfPlayer.send(server).isSuccessful()
        }

        /** Removes the player's arrival ticket. */
        override suspend fun withdrawArrival() = ArrivalCache.invalidate(player.uniqueId)

        /** Sends the error message with the translation key [message] to the player in their language. */
        override fun tell(message: String) = player.sendTranslated(message)

        /** Logs [exception] as a warning of the hub plugin. */
        override fun logFailure(exception: Exception) =
            HubPlugin.instance.logger.log(Level.WARNING, "Travel of ${player.name} to $category failed", exception)
    }
}
