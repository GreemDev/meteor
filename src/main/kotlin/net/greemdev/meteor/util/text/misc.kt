/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package net.greemdev.meteor.util.text

import net.greemdev.meteor.util.Initializer
import net.greemdev.meteor.util.kotlin
import net.minecraft.network.chat.Component
import net.minecraft.network.chat.ComponentContents
import net.minecraft.network.chat.MutableComponent
import java.util.function.Consumer

fun textOf(content: String) = Component.literal(content)
fun emptyText() = Component.empty()
fun textOf(content: String? = null, block: Initializer<MutableComponent>?): MutableComponent =
    (
        if (content == null)
            Component.empty()
        else
            Component.literal(content)
        )
        .apply { block?.invoke(this) }

inline fun buildText(initial: Component = emptyText(), block: Initializer<FormattedTextBuilder>) =
    FormattedTextBuilder(initial.copy())
        .apply(block)
        .text()

object FormattedText {
    @JvmStatic
    fun build(initial: Component, builder: Consumer<FormattedTextBuilder>) = builder(initial, builder).text()
    @JvmStatic
    fun build(builder: Consumer<FormattedTextBuilder>) = build(emptyText(), builder)
    @JvmStatic
    fun build(initial: String, builder: Consumer<FormattedTextBuilder>) = build(textOf(initial), builder)
    @JvmStatic
    fun builder() = FormattedTextBuilder(emptyText())
    @JvmStatic
    fun builder(initial: Any) = FormattedTextBuilder(
        when (initial) {
            is MutableComponent -> initial
            is ComponentContents -> MutableComponent.create(initial)
            is Component -> initial.copy()
            else -> textOf(initial.toString())
        }
    )

    private fun builder(initial: Component?, builder: Consumer<FormattedTextBuilder>) =
        FormattedTextBuilder(initial?.copy() ?: emptyText()).apply(builder.kotlin)
}
