package dev.slne.surf.odyssey.runtime.paper.content

import dev.slne.surf.odyssey.runtime.paper.content.quests.Quests
import dev.slne.surf.odyssey.runtime.paper.progression.definition.item.Ingredient
import dev.slne.surf.odyssey.runtime.paper.progression.definition.item.ref
import dev.slne.surf.odyssey.runtime.paper.progression.definition.npc.NpcBuilder
import dev.slne.surf.odyssey.runtime.paper.progression.definition.npc.NpcDefinition
import dev.slne.surf.odyssey.runtime.paper.progression.definition.npc.npc
import dev.slne.surf.odyssey.runtime.paper.progression.definition.requirement.Requirements
import dev.slne.surf.odyssey.runtime.paper.progression.definition.trade.Price
import dev.slne.surf.odyssey.runtime.paper.progression.definition.trade.TradeResult
import net.kyori.adventure.key.Key
import dev.slne.surf.odyssey.runtime.paper.common.i18n.odysseyText
import org.bukkit.Material

/** The NPCs of the Odyssey content. Where they stand is set by the world plugins that place them. */
object Npcs {
    /** Brina, the harbour master in the lobby, who gives the lighthouse questline. */
    val BRINA: NpcDefinition = npc("brina") {
        name = odysseyText("odyssey.content.npc.brina.name")
        skin = NpcSkins.BRINA
        portraits("brina", "neutral", "worried", "happy")
        greeting = odysseyText("odyssey.content.npc.brina.greeting")
    }

    /**
     * Koch Anselm in the lobby, who runs the cooking station and sells the sushi and smoked fish recipes, bait worms,
     * a fish platter for coins and the basic ingredients the hubs do not yield: glass bottles, kelp and wheat for cod
     * and copper ingots for coal.
     */
    val KOCH: NpcDefinition = npc("koch") {
        name = odysseyText("odyssey.content.npc.koch.name")
        skin = NpcSkins.KOCH
        portraits("koch", "neutral", "happy")
        greeting = odysseyText("odyssey.content.npc.koch.greeting")
        station = Stations.COOKING_STATION
        trade("sushi_recipe", TradeResult.Recipe(Recipes.SUSHI), items(Material.COD, 6))
        trade("smoked_fish_recipe", TradeResult.Recipe(Recipes.SMOKED_FISH), items(Material.SALMON, 4))
        trade("bait_worms", TradeResult.Item(Items.BAIT_WORM.ref, 4), items(Material.COD, 3))
        trade("fish_platter", TradeResult.Item(Items.FISH_PLATTER.ref, 1), Price.Currency("coins", 25.0))
        trade("glass_bottles", TradeResult.Item(Material.GLASS_BOTTLE.ref, 3), items(Material.COD, 2))
        trade("copper_ingots", TradeResult.Item(Material.COPPER_INGOT.ref, 2), items(Material.COAL, 8))
        trade("kelp", TradeResult.Item(Material.KELP.ref, 4), items(Material.COD, 1))
        trade("wheat", TradeResult.Item(Material.WHEAT.ref, 4), items(Material.COD, 1))
    }

    /** Olek, the old fisherman at the North lake. */
    val OLEK: NpcDefinition = npc("olek") {
        name = odysseyText("odyssey.content.npc.olek.name")
        skin = NpcSkins.OLEK
        portraits("olek", "neutral", "happy")
        greeting = odysseyText("odyssey.content.npc.olek.greeting")
    }

    /** Mira, the cartographer in North. */
    val MIRA: NpcDefinition = npc("mira") {
        name = odysseyText("odyssey.content.npc.mira.name")
        skin = NpcSkins.MIRA
        portraits("mira", "neutral", "thinking")
        greeting = odysseyText("odyssey.content.npc.mira.greeting")
    }

    /** Ysa, the tide caller in South, visible once the lighthouse questline has reached its third step. */
    val YSA: NpcDefinition = npc("ysa") {
        name = odysseyText("odyssey.content.npc.ysa.name")
        skin = NpcSkins.YSA
        portraits("ysa", "neutral", "mystic")
        greeting = odysseyText("odyssey.content.npc.ysa.greeting")
        visibleWhen = Requirements.questStepReached(Quests.LEUCHTFEUER_ID, 2)
    }

    /** All NPCs in the order they are registered. */
    val all: List<NpcDefinition> = listOf(BRINA, KOCH, OLEK, MIRA, YSA)

    /**
     * Adds the portraits `odyssey:portrait_<npc>_<mood>` for every mood in [moods].
     *
     * @param npc the NPC ID used in the image IDs
     * @param moods the moods with a portrait
     */
    private fun NpcBuilder.portraits(npc: String, vararg moods: String) {
        moods.forEach { portrait(it, Key.key("odyssey", "portrait_${npc}_$it")) }
    }

    /**
     * Returns a price of [amount] plain items of [material].
     *
     * @param material the paid material
     * @param amount how many are paid
     */
    private fun items(material: Material, amount: Int): Price = Price.Items(listOf(Ingredient(material.ref, amount)))
}
