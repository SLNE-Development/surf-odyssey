@file:Suppress("UnstableApiUsage")

package dev.slne.surf.odyssey.runtime.paper.common.dialog

import dev.slne.surf.api.core.messages.builder.SurfComponentBuilder
import dev.slne.surf.api.paper.dialog.base
import dev.slne.surf.api.paper.dialog.builder.DialogActionButtonBuilder
import dev.slne.surf.api.paper.dialog.builder.DialogBaseBuilder
import dev.slne.surf.api.paper.dialog.builder.DialogBodyBuilder
import dev.slne.surf.api.paper.dialog.dialog
import dev.slne.surf.api.paper.dialog.type
import dev.slne.surf.odyssey.runtime.paper.common.i18n.OdysseyTranslations
import dev.slne.surf.odyssey.runtime.paper.common.i18n.translate
import io.papermc.paper.dialog.Dialog
import org.bukkit.entity.Player
import net.kyori.adventure.text.Component

/**
 * Builds a dialog whose inputs come from [schema].
 *
 * Submitting validates the response against the schema. Valid input reaches the submit handler as
 * [SchemaValues]; invalid input reopens the same dialog with the player's input kept and the error
 * messages shown above the inputs. Field labels and error messages that are Odyssey texts are shown in
 * [language].
 *
 * ```
 * inputDialog(HomeSchema, language) {
 *     title { primary("Home erstellen") }
 *     initial(HomeSchema.name, home?.name)
 *     submit("Erstellen") { player, values -> ... }
 *     cancel("Abbrechen") { player -> ... }
 * }
 * ```
 */
fun <S : DialogSchema> inputDialog(schema: S, language: String, block: InputDialogBuilder<S>.() -> Unit): Dialog =
    InputDialogBuilder(schema, language).apply(block).build()

class InputDialogBuilder<S : DialogSchema> internal constructor(private val schema: S, private val language: String) {
    private class Button<H>(val label: Component, val handler: H)

    private var title: Component? = null
    private var body: (DialogBodyBuilder.() -> Unit)? = null
    private var base: (DialogBaseBuilder.() -> Unit)? = null
    private val initialValues = mutableMapOf<String, Any>()
    private var submit: Button<(Player, SchemaValues) -> Unit>? = null
    private var cancel: Button<(Player) -> Unit>? = null
    private var validator: ((Player, SchemaValues) -> Map<DialogField<*, *>, String>)? = null

    fun title(title: Component) {
        this.title = title
    }

    fun title(block: SurfComponentBuilder.() -> Unit) = title(SurfComponentBuilder(block))

    /** Content shown above the inputs. */
    fun body(block: DialogBodyBuilder.() -> Unit) {
        body = block
    }

    /** Applied last to the dialog base, for settings this builder does not cover. */
    fun base(block: DialogBaseBuilder.() -> Unit) {
        base = block
    }

    /** Prefills [field] with [value]; a null [value] leaves the field's own default. */
    fun <T : Any> initial(field: DialogField<*, T>, value: T?) {
        require(field in schema.fields) { "Field '${field.key}' is not part of this schema" }
        if (value == null) initialValues -= field.key else initialValues[field.key] = field.encode(value)
    }

    /**
     * Checks that need more than the field's own rules, e.g. comparing against existing data. Runs after the schema
     * accepted the input; every returned field is shown with its message and the dialog reopens instead of submitting.
     */
    fun validate(validator: (player: Player, values: SchemaValues) -> Map<DialogField<*, *>, String>) {
        this.validator = validator
    }

    fun submit(label: Component, onSubmit: (player: Player, values: SchemaValues) -> Unit) {
        submit = Button(label, onSubmit)
    }

    fun submit(label: String, onSubmit: (player: Player, values: SchemaValues) -> Unit) =
        submit(SurfComponentBuilder { success(label) }, onSubmit)

    /** Adds a cancel button; without one the dialog only shows the submit button. */
    fun cancel(label: Component, onCancel: (player: Player) -> Unit) {
        cancel = Button(label, onCancel)
    }

    fun cancel(label: String, onCancel: (player: Player) -> Unit) =
        cancel(SurfComponentBuilder { text(label) }, onCancel)

    internal fun build(
        entered: Map<String, Any?> = emptyMap(),
        errors: Map<String, String> = emptyMap(),
    ): Dialog {
        val title = requireNotNull(title) { "Input dialog title must be set" }
        val submit = requireNotNull(submit) { "Input dialog submit button must be set" }
        val cancel = cancel

        return dialog {
            base {
                title(title)
                this@InputDialogBuilder.body?.let { body(it) }

                if (errors.isNotEmpty()) {
                    body {
                        for (field in schema.fields) {
                            errors[field.key]?.let { message -> plainMessage(errorMessage(message)) }
                        }
                    }
                }

                input {
                    for (field in schema.fields) {
                        field.renderAny(this, entered[field.key] ?: initialValues[field.key], language)
                    }
                }

                this@InputDialogBuilder.base?.invoke(this)
            }

            type {
                if (cancel == null) {
                    notice { submitButton(submit) }
                } else {
                    confirmation {
                        yes { submitButton(submit) }
                        no {
                            label(cancel.label)
                            action { playerCallback { cancel.handler(it) } }
                        }
                    }
                }
            }
        }
    }

    /** The error [message] of a field: the Odyssey text if it is one of its keys, else the message as written. */
    private fun errorMessage(message: String): Component =
        if (OdysseyTranslations.isOdysseyKey(message)) {
            translate(language, message)
        } else {
            SurfComponentBuilder { error(message) }
        }

    private fun DialogActionButtonBuilder.submitButton(submit: Button<(Player, SchemaValues) -> Unit>) {
        label(submit.label)
        action {
            customPlayerClick { response, player ->
                when (val result = schema.parse(response)) {
                    is SchemaResult.Success -> {
                        val errors = validator?.invoke(player, result.values).orEmpty()

                        if (errors.isEmpty()) {
                            submit.handler(player, result.values)
                        } else {
                            player.showDialog(build(result.raw, errors.mapKeys { it.key.key }))
                        }
                    }
                    is SchemaResult.Failure -> player.showDialog(build(result.raw, result.errors))
                }
            }
        }
    }
}
