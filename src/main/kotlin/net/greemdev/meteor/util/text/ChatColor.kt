/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

@file:Suppress("unused") // api

package net.greemdev.meteor.util.text

import net.minecraft.ChatFormatting

@ConsistentCopyVisibility
data class ChatColor private constructor(val mc: ChatFormatting) {

    companion object {
        @JvmField val black         = ChatColor(ChatFormatting.BLACK)
        @JvmField val darkBlue      = ChatColor(ChatFormatting.DARK_BLUE)
        @JvmField val darkGreen     = ChatColor(ChatFormatting.DARK_GREEN)
        @JvmField val darkAqua      = ChatColor(ChatFormatting.DARK_AQUA)
        @JvmField val darkRed       = ChatColor(ChatFormatting.DARK_RED)
        @JvmField val darkPurple    = ChatColor(ChatFormatting.DARK_PURPLE)
        @JvmField val darkGrey      = ChatColor(ChatFormatting.DARK_GRAY)
        @JvmField val gold          = ChatColor(ChatFormatting.GOLD)
        @JvmField val grey          = ChatColor(ChatFormatting.GRAY)
        @JvmField val blue          = ChatColor(ChatFormatting.BLUE)
        @JvmField val green         = ChatColor(ChatFormatting.GREEN)
        @JvmField val aqua          = ChatColor(ChatFormatting.AQUA)
        @JvmField val red           = ChatColor(ChatFormatting.RED)
        @JvmField val lightPurple   = ChatColor(ChatFormatting.LIGHT_PURPLE)
        @JvmField val yellow        = ChatColor(ChatFormatting.YELLOW)
        @JvmField val white         = ChatColor(ChatFormatting.WHITE)

        @JvmField val obfuscated    = ChatColor(ChatFormatting.OBFUSCATED)
        @JvmField val bold          = ChatColor(ChatFormatting.BOLD)
        @JvmField val strikethrough = ChatColor(ChatFormatting.STRIKETHROUGH)
        @JvmField val underline     = ChatColor(ChatFormatting.UNDERLINE)
        @JvmField val italic        = ChatColor(ChatFormatting.ITALIC)

        @JvmField val reset         = ChatColor(ChatFormatting.RESET)
    }

    override fun toString(): String = mc.toString()
}
