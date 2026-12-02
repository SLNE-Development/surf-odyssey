package dev.slne.surf.odyssey.runtime.paper.hub.common.editor

import dev.jorel.commandapi.kotlindsl.commandTree
import dev.jorel.commandapi.kotlindsl.integerArgument
import dev.jorel.commandapi.kotlindsl.literalArgument
import dev.jorel.commandapi.kotlindsl.playerExecutor
import dev.jorel.commandapi.kotlindsl.stringArgument
import dev.slne.surf.odyssey.runtime.paper.common.i18n.language
import dev.slne.surf.odyssey.runtime.paper.common.i18n.sendTranslated
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translatePlain
import dev.slne.surf.odyssey.runtime.paper.hub.common.HubPermissions
import dev.slne.surf.odyssey.runtime.paper.hub.common.HubPlugin
import dev.slne.surf.odyssey.runtime.paper.hub.common.region.Region
import dev.slne.surf.odyssey.runtime.paper.hub.common.region.shape.BlockPoint
import org.bukkit.block.Block
import org.bukkit.entity.Player

/**
 * Registers `/hubregion`, the in-game region editor: `create <id>`, `prism <minY> <maxY>`,
 * `cuboid`, `exclude prism|cuboid`, `point`, `undo`, `confirm`, `cancel` and `wand`.
 * `point` adds the block the player stands on; `wand` hands out the [RegionWand]. `confirm` writes the shape block to
 * `regions/<id>.kt` in the plugin's data folder and refuses to overwrite an existing file; the session
 * stays open when saving does not succeed.
 */
fun regionEditorCommand() = commandTree("hubregion") {
    withPermission(HubPermissions.REGION_EDITOR)
    literalArgument("create") {
        stringArgument("id") {
            playerExecutor { player, args ->
                val id = args["id"] as String
                if (!Region.ID_PATTERN.matches(id)) return@playerExecutor player.sendTranslated("odyssey.hub.editor.invalid-id")
                EditorSessions.open(player.uniqueId, id)
                player.sendTranslated("odyssey.hub.editor.editing", "id" to id)
            }
        }
    }
    literalArgument("prism") {
        integerArgument("minY") {
            integerArgument("maxY") {
                playerExecutor { player, args ->
                    withSession(player) {
                        it.startPrism(args["minY"] as Int, args["maxY"] as Int, excluded = false)
                        player.sendTranslated("odyssey.hub.editor.prism-started")
                    }
                }
            }
        }
    }
    literalArgument("cuboid") {
        playerExecutor { player, _ ->
            withSession(player) { it.startCuboid(excluded = false); player.sendTranslated("odyssey.hub.editor.cuboid-started") }
        }
    }
    literalArgument("exclude") {
        literalArgument("prism") {
            integerArgument("minY") {
                integerArgument("maxY") {
                    playerExecutor { player, args ->
                        withSession(player) {
                            it.startPrism(args["minY"] as Int, args["maxY"] as Int, excluded = true)
                            player.sendTranslated("odyssey.hub.editor.exclude-prism-started")
                        }
                    }
                }
            }
        }
        literalArgument("cuboid") {
            playerExecutor { player, _ ->
                withSession(player) {
                    it.startCuboid(excluded = true)
                    player.sendTranslated("odyssey.hub.editor.exclude-cuboid-started")
                }
            }
        }
    }
    literalArgument("point") {
        playerExecutor { player, _ ->
            withSession(player) { session -> addPoint(player, session, player.location.block.getRelative(0, -1, 0)) }
        }
    }
    literalArgument("undo") {
        playerExecutor { player, _ ->
            withSession(player) {
                player.sendTranslated(if (it.undo()) "odyssey.hub.editor.undone" else "odyssey.hub.editor.nothing-to-undo")
            }
        }
    }
    literalArgument("wand") {
        playerExecutor { player, _ ->
            player.inventory.addItem(RegionWand.create()).values.forEach { player.world.dropItem(player.location, it) }
            player.sendTranslated("odyssey.hub.editor.wand-hint")
        }
    }
    literalArgument("cancel") {
        playerExecutor { player, _ -> EditorSessions.close(player.uniqueId); player.sendTranslated("odyssey.hub.editor.cancelled") }
    }
    literalArgument("confirm") {
        playerExecutor { player, _ ->
            withSession(player) { session ->
                val problems = session.problems()
                if (problems.isNotEmpty()) {
                    return@withSession player.sendTranslated("odyssey.hub.editor.incomplete", "problems" to describe(player, problems))
                }
                when (val result = RegionFile.save(HubPlugin.instance.dataPath, session)) {
                    is RegionFile.Result.Saved -> {
                        EditorSessions.close(player.uniqueId)
                        player.sendTranslated("odyssey.hub.editor.saved", "file" to result.file.toAbsolutePath().toString())
                    }
                    is RegionFile.Result.Exists ->
                        player.sendTranslated("odyssey.hub.editor.exists", "file" to result.file.toAbsolutePath().toString())
                    is RegionFile.Result.Failed -> player.sendTranslated(
                        "odyssey.hub.editor.save-failed",
                        "file" to result.file.toAbsolutePath().toString(),
                        "error" to (result.error.message ?: result.error.javaClass.simpleName),
                    )
                }
            }
        }
    }
}

/** Runs [block] with the open session of [player], or tells the player to start one first. */
internal inline fun withSession(player: Player, block: (EditorSession) -> Unit) {
    val session = EditorSessions[player.uniqueId] ?: return player.sendTranslated("odyssey.hub.editor.no-session")
    block(session)
}

/** Adds [block] as a point of the newest part of [session] and tells [player] whether that worked. */
internal fun addPoint(player: Player, session: EditorSession, block: Block) {
    if (session.addPoint(BlockPoint(block.x, block.y, block.z))) {
        player.sendTranslated(
            "odyssey.hub.editor.point-set",
            "x" to block.x.toString(), "y" to block.y.toString(), "z" to block.z.toString(),
        )
    } else {
        player.sendTranslated("odyssey.hub.editor.point-refused")
    }
}

/** Returns the texts of [problems] in the language of [player], joined by spaces. */
private fun describe(player: Player, problems: List<EditorProblem>): String {
    val language = player.language()
    return problems.joinToString(" ") { problem ->
        if (problem.part == null) translatePlain(language, problem.key)
        else translatePlain(language, problem.key, "part" to problem.part.toString())
    }
}
