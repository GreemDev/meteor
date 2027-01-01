/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */
@file:Suppress("FunctionName", "unused") // API

package net.greemdev.meteor.util.text

import net.greemdev.meteor.util.*
import net.minecraft.ChatFormatting
import net.minecraft.network.chat.*
import java.util.function.Consumer

class FormattedTextBuilder(private var internal: MutableComponent) {
    fun text(): Component = internal

    operator fun MutableList<ChatColor>.plus(color: ChatColor): MutableList<ChatColor> = apply { add(color) }
    operator fun ChatColor.plus(color: ChatColor): MutableList<ChatColor> = mutableListOf(this, color)

    fun addString(content: String?): FormattedTextBuilder {
        internal = internal.append(content ?: return this)
        return this
    }

    @JvmOverloads
    fun newline(amount: Int = 1) =
        addString("\n".repeat(amount.coerceAtLeast(1)))

    /**
     * @throws IllegalArgumentException thrown when the provided [colorHex] is invalid
     */
    @Throws(IllegalArgumentException::class)
    fun addString(content: String?, colorHex: String) =
        addString(content, parseHexColor(colorHex))
    fun addString(content: String?, color: AwtColor) =
        addString(content) { colored(color) }

    fun addString(content: String?, color: ChatColor) =
        addString(content) { colored(color) }
    fun addString(content: String?, colors: Collection<ChatColor>) =
        addString(content) { colored(colors) }

    fun addString(content: String?, vararg colors: ChatColor) =
        addString(content) { colored(colors.toSet()) }

    fun addString(content: String?, vararg formatting: ChatFormatting) =
        addString(content) { formatted(*formatting) }
    fun addString(content: String?, color: MeteorColor) =
        addString(content) { colored(color) }


    /**
     * When [content] is null, this doesn't do anything, allowing the use of nullability to choose whether to add [content] to the text builder.
     */
    @JvmName("ktAddString")
    fun addString(content: String?, builder: Initializer<FormattedTextBuilder>): FormattedTextBuilder {
        return addText(textOf(content ?: return this), builder)
    }

    @JvmName("ktAddText")
    fun addText(initial: Component, builder: Initializer<FormattedTextBuilder>? = null): FormattedTextBuilder {
        internal = internal.append(
            FormattedTextBuilder(initial.copy())
                .apply { builder?.invoke(this) }
                .text()
        )
        return this
    }

    @JvmName("ktAddText")
    fun addText(builder: Initializer<FormattedTextBuilder>) =
        addText(emptyText(), builder)

    @JvmName("addText")
    @JvmOverloads
    fun `java-addText`(initial: Component = emptyText(), builder: Consumer<FormattedTextBuilder>) =
        addText(initial, builder.kotlin)

    @JvmName("addText")
    fun `java-addText`(initial: Component) = addText(initial)
    fun addBuilder(builder: FormattedTextBuilder): FormattedTextBuilder {
        internal = internal.append(builder.text())
        return this
    }
    @JvmName("add")
    fun `java-add`(content: Any?, builder: Consumer<FormattedTextBuilder>) =
        addString(content.toString(), builder.kotlin)
    @JvmName("addString")
    fun `java-addString`(content: String, builder: Consumer<FormattedTextBuilder>) =
        addString(content, builder.kotlin)
    fun onHovered(event: HoverEvent) = styled { withHoverEvent(event) }
    fun onClick(event: ClickEvent) = styled { withClickEvent(event) }

    fun hoveredText(text: Component) = onHovered(HoverEvent.ShowText(text))

    @JvmName("ktHoveredText")
    fun hoveredText(initial: Component = emptyText(), block: Initializer<FormattedTextBuilder>) =
        hoveredText(buildText(initial, block))

    @JvmName("hoveredText")
    @JvmOverloads
    fun `java-hoveredText`(initial: Component? = null, block: Consumer<FormattedTextBuilder>) =
        hoveredText(FormattedText.build(initial ?: emptyText(), block))

    fun styled(styler: VisitorOn<Style>): FormattedTextBuilder {
        internal = internal.withStyle(styler)
        return this
    }

    fun formatted(vararg formatting: ChatFormatting): FormattedTextBuilder {
        internal = internal.withStyle(*formatting)
        return this
    }

    fun colored(colors: Collection<ChatColor>) = formatted(*colors.map(ChatColor::mc).toTypedArray())
    fun colored(color: AwtColor) = colored(color.rgb)
    fun colored(color: ChatColor) = formatted(color.mc)
    fun colored(color: MeteorColor) = colored(color.packed)
    fun font(font: FontDescription) = styled { withFont(font) }
    fun colored(rgb: Int) = styled { withColor(rgb) }
    fun bold() = styled { withBold(!isBold) }
    fun italicized() = styled { withItalic(!isItalic) }
    fun underlined() = styled { withUnderlined(!isUnderlined) }
    fun strikethrough() = styled { withStrikethrough(!isStrikethrough) }
    fun obfuscated() = styled { withObfuscated(!isObfuscated) }
}
