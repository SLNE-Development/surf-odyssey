package dev.slne.surf.odyssey.runtime.paper.common.commands.trade

import com.github.shynixn.mccoroutine.folia.launch
import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.entitySelectorArgumentOnePlayer
import dev.jorel.commandapi.kotlindsl.literalArgument
import dev.jorel.commandapi.kotlindsl.playerExecutor
import dev.slne.surf.api.core.messages.adventure.playSound
import dev.slne.surf.api.paper.inventory.framework.open
import dev.slne.surf.odyssey.core.common.trade.TradeBridge
import dev.slne.surf.odyssey.runtime.paper.common.i18n.sendTranslated
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import dev.slne.surf.odyssey.runtime.paper.common.menu.trade.view.openTradeHistory
import dev.slne.surf.odyssey.runtime.paper.common.menu.trade.view.tradeListView
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playNoSound
import dev.slne.surf.odyssey.runtime.paper.common.plugin
import dev.slne.surf.odyssey.runtime.paper.common.trade.MAX_OUTGOING_TRADE_REQUESTS
import dev.slne.surf.odyssey.runtime.paper.common.trade.TRADE_REQUEST_TIMEOUT_MILLIS
import dev.slne.surf.odyssey.runtime.paper.common.trade.TradeManager
import dev.slne.surf.odyssey.runtime.paper.common.trade.TradePreferences
import dev.slne.surf.odyssey.runtime.paper.common.trade.TradeRequestResult
import dev.slne.surf.odyssey.runtime.paper.common.trade.acceptTradeRequest
import dev.slne.surf.odyssey.runtime.paper.common.trade.declineTradeRequest
import dev.slne.surf.odyssey.runtime.paper.common.trade.withdrawTradeRequest
import dev.slne.surf.odyssey.runtime.paper.common.utils.OdysseyBasePermissionRegistry
import kotlinx.coroutines.CancellationException
import net.kyori.adventure.text.event.ClickEvent
import net.kyori.adventure.text.event.HoverEvent
import org.bukkit.Sound
import org.bukkit.entity.Player
import java.util.logging.Level
import kotlin.math.ceil

private const val TRADE_HISTORY_LIMIT = 200

fun tradeCommand() =commandTree("trade") {
    withPermission(OdysseyBasePermissionRegistry.TRADE_COMMAND)

    literalArgument("request") {
        entitySelectorArgumentOnePlayer("tradePartner") {
            playerExecutor { player, args ->
                val tradePartner = args["tradePartner"] as Player

                if (tradePartner == player) {
                    player.sendTranslated("odyssey.trade.request.self")
                    return@playerExecutor
                }

                when (TradeManager.request(player, tradePartner)) {
                    TradeRequestResult.ALREADY_TRADING -> player.sendTranslated("odyssey.trade.already-trading")

                    TradeRequestResult.PARTNER_BUSY ->
                        player.sendTranslated("odyssey.trade.partner-busy", "player" to tradePartner.name)

                    TradeRequestResult.REQUESTS_DISABLED ->
                        player.sendTranslated("odyssey.trade.request.disabled", "player" to tradePartner.name)

                    TradeRequestResult.COOLDOWN -> {
                        val seconds = ceil(TradeManager.cooldownRemaining(player) / 1000.0).toInt().coerceAtLeast(1)
                        player.sendTranslated("odyssey.trade.request.cooldown", "seconds" to seconds)
                    }

                    TradeRequestResult.ALREADY_PENDING ->
                        player.sendTranslated("odyssey.trade.request.already-pending", "player" to tradePartner.name)

                    TradeRequestResult.LIMIT_REACHED ->
                        player.sendTranslated("odyssey.trade.request.limit", "limit" to MAX_OUTGOING_TRADE_REQUESTS)

                    TradeRequestResult.SENT -> {
                        player.sendTranslated(
                            "odyssey.trade.request.sent",
                            "player" to tradePartner.name,
                            "seconds" to TRADE_REQUEST_TIMEOUT_MILLIS / 1000
                        )

                        tradePartner.playSound(true) {
                            type(Sound.ENTITY_EXPERIENCE_ORB_PICKUP)
                        }

                        val accept = tradePartner.translate("odyssey.trade.request.accept-button")
                            .clickEvent(ClickEvent.runCommand("/trade accept ${player.name}"))
                            .hoverEvent(
                                HoverEvent.showText(
                                    tradePartner.translate("odyssey.trade.request.accept-hover", "player" to player.name)
                                )
                            )
                        val decline = tradePartner.translate("odyssey.trade.request.decline-button")
                            .clickEvent(ClickEvent.runCommand("/trade decline ${player.name}"))
                            .hoverEvent(
                                HoverEvent.showText(
                                    tradePartner.translate("odyssey.trade.request.decline-hover", "player" to player.name)
                                )
                            )

                        tradePartner.sendTranslated(
                            "odyssey.trade.request.received",
                            "player" to player.name,
                            "accept" to accept,
                            "decline" to decline
                        )
                    }
                }
            }
        }
    }

    literalArgument("withdraw") {
        playerExecutor { player, _ ->
            val withdrawn = TradeManager.withdrawAllRequests(player)

            if (withdrawn == 0) {
                player.sendTranslated("odyssey.trade.withdraw.none")
                return@playerExecutor
            }

            player.sendTranslated("odyssey.trade.withdraw.all", "count" to withdrawn)
        }

        entitySelectorArgumentOnePlayer("tradePartner") {
            playerExecutor { player, args ->
                player.withdrawTradeRequest(args["tradePartner"] as Player)
            }
        }
    }

    literalArgument("accept") {
        entitySelectorArgumentOnePlayer("tradePartner") {
            playerExecutor { player, args ->
                player.acceptTradeRequest(args["tradePartner"] as Player)
            }
        }
    }

    literalArgument("decline") {
        entitySelectorArgumentOnePlayer("tradePartner") {
            playerExecutor { player, args ->
                player.declineTradeRequest(args["tradePartner"] as Player)
            }
        }
    }

    literalArgument("list") {
        playerExecutor { player, _ ->
            if (TradeManager.requestsOf(player).isEmpty()) {
                player.sendTranslated("odyssey.trade.list.empty")
                return@playerExecutor
            }

            tradeListView.open(player)
        }
    }

    literalArgument("history") {
        playerExecutor { player, _ ->
            plugin.launch {
                try {
                    val trades = TradeBridge.listTrades(player.uniqueId, TRADE_HISTORY_LIMIT)

                    if (trades.isEmpty()) {
                        player.sendTranslated("odyssey.trade.history.empty")
                        return@launch
                    }

                    player.scheduler.run(plugin, { openTradeHistory(player, trades) }, null)
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    plugin.logger.log(Level.SEVERE, "Failed to load the trade history of ${player.name}", e)

                    player.playNoSound()
                    player.sendTranslated("odyssey.trade.history.load-failed")
                }
            }
        }
    }

    literalArgument("toggle") {
        playerExecutor { player, _ ->
            plugin.launch {
                try {
                    val enabled = !TradePreferences.isReceiving(player.uniqueId)
                    TradePreferences.setReceiving(player.uniqueId, enabled)

                    player.sendTranslated(
                        if (enabled) "odyssey.trade.toggle.enabled" else "odyssey.trade.toggle.disabled"
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    plugin.logger.log(Level.SEVERE, "Failed to toggle the trade requests of ${player.name}", e)

                    player.playNoSound()
                    player.sendTranslated("odyssey.trade.toggle.failed")
                }
            }
        }
    }
}
