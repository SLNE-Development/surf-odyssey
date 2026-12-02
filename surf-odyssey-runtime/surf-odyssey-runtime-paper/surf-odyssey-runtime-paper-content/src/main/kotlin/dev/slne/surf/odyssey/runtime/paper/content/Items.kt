package dev.slne.surf.odyssey.runtime.paper.content

import dev.slne.surf.odyssey.runtime.paper.common.i18n.odysseyText
import dev.slne.surf.odyssey.runtime.paper.progression.definition.item.ItemDefinition
import dev.slne.surf.odyssey.runtime.paper.progression.definition.item.itemDefinition
import net.kyori.adventure.key.Key
import org.bukkit.Material

/**
 * The custom items of the Odyssey content. Every item takes its model from the CraftEngine item `odyssey:<id>` and
 * falls back to the base material of that CraftEngine item.
 */
object Items {
    /** The quest book that lists the player's quests. */
    val ODYSSEY_BOOK: ItemDefinition = item("odyssey_book", Material.BOOK)

    /** Sushi, made at the cooking station from salmon, kelp and wheat. */
    val SUSHI: ItemDefinition = item("sushi", Material.COOKED_COD)

    /** Smoked fish, made at the cooking station from cod over oak wood. */
    val SMOKED_FISH: ItemDefinition = item("smoked_fish", Material.COOKED_COD)

    /** Fish soup, made at the cooking station from cod and kelp. */
    val FISH_SOUP: ItemDefinition = item("fish_soup", Material.COOKED_COD)

    /** Copper sheet, made at the workbench from copper ingots. */
    val COPPER_SHEET: ItemDefinition = item("copper_sheet", Material.PAPER)

    /** Lamp oil, made at the workbench from salmon in a glass bottle. */
    val LANTERN_OIL: ItemDefinition = item("lantern_oil", Material.PAPER)

    /** Bait worm, made at the workbench; fits into the bait slot of a fishing rod. */
    val BAIT_WORM: ItemDefinition = item("bait_worm", Material.PAPER)

    /** Drill bit, made at the workbench from copper sheets; fits into the bit slot of a pickaxe. */
    val DRILL_BIT: ItemDefinition = item("drill_bit", Material.PAPER)

    /** Fish platter, made at the cooking station from sushi and smoked fish. */
    val FISH_PLATTER: ItemDefinition = item("fish_platter", Material.COOKED_COD)

    /** All items in the order they are registered. */
    val all: List<ItemDefinition> = listOf(
        ODYSSEY_BOOK, SUSHI, SMOKED_FISH, FISH_SOUP, COPPER_SHEET, LANTERN_OIL, BAIT_WORM, DRILL_BIT, FISH_PLATTER,
    )

    /**
     * Defines an item whose model is the CraftEngine item `odyssey:<id>`, named by the key
     * `odyssey.content.item.<id>.name` with the lore line `odyssey.content.item.<id>.lore`.
     *
     * @param id the item ID
     * @param material the base material of the CraftEngine item
     */
    private fun item(id: String, material: Material): ItemDefinition =
        itemDefinition(id) {
            displayName = odysseyText("odyssey.content.item.$id.name")
            this.lore = listOf(odysseyText("odyssey.content.item.$id.lore"))
            this.material = material
            craftEngineId = Key.key("odyssey", id)
        }
}
