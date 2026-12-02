package dev.slne.surf.odyssey.runtime.paper.common.trade

import dev.slne.surf.odyssey.runtime.paper.common.i18n.sendTranslated
import dev.slne.surf.odyssey.runtime.paper.common.menu.utils.view.playNoSound
import org.bukkit.entity.Player

/**
 * Accepts the trade request [sender] sent to this player and tells this player if that is not possible.
 *
 * @return the result of the accept, [TradeAcceptResult.STARTED] when the trade window opens
 */
internal fun Player.acceptTradeRequest(sender: Player): TradeAcceptResult {
    val result = TradeManager.accept(this, sender)

    when (result) {
        TradeAcceptResult.STARTED -> Unit
        TradeAcceptResult.NO_REQUEST -> sendTranslated("odyssey.trade.request.none-from", "player" to sender.name)
        TradeAcceptResult.ALREADY_TRADING -> sendTranslated("odyssey.trade.already-trading")
        TradeAcceptResult.PARTNER_BUSY -> sendTranslated("odyssey.trade.partner-busy", "player" to sender.name)
    }

    return result
}

/**
 * Declines the trade request [sender] sent to this player, tells both players and tells this player if there was no
 * valid request.
 *
 * @return `true` if a valid request was declined
 */
internal fun Player.declineTradeRequest(sender: Player): Boolean {
    if (!TradeManager.decline(this, sender)) {
        sendTranslated("odyssey.trade.request.none-from", "player" to sender.name)
        return false
    }

    sendTranslated("odyssey.trade.request.declined", "player" to sender.name)

    sender.playNoSound()
    sender.sendTranslated("odyssey.trade.request.declined-by", "player" to name)

    return true
}

/**
 * Withdraws the trade request this player sent to [receiver] and tells this player the result.
 *
 * @return `true` if a valid request was withdrawn
 */
internal fun Player.withdrawTradeRequest(receiver: Player): Boolean {
    if (!TradeManager.withdrawRequest(this, receiver)) {
        sendTranslated("odyssey.trade.request.none-to", "player" to receiver.name)
        return false
    }

    sendTranslated("odyssey.trade.request.withdrawn", "player" to receiver.name)

    return true
}
