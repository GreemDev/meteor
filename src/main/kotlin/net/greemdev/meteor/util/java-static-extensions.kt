/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package net.greemdev.meteor.util

import meteordevelopment.meteorclient.systems.hud.HudElementInfo

// Functions in this file take advantage of Kotlin's new companion block extensions
// to add methods that are called statically on Meteor's types,
// without incurring the penalty of making source changes to those files (merge conflicts).

companion fun MeteorColor.fromString(text: String): MeteorColor {
    val split = text.split(",")
    val splitCount = split.count()
    if (splitCount != 3 && splitCount != 4)
        throw IllegalArgumentException("Invalid RGB(A) number sequence provided.")

    val color = MeteorColor()
    try {
        color.r = split[0].toIntOrNull() ?: throw NumberFormatException("Red component was invalid: '${split[0]}'")
        color.g = split[1].toIntOrNull() ?: throw NumberFormatException("Green component was invalid: '${split[1]}'")
        color.b = split[2].toIntOrNull() ?: throw NumberFormatException("Blue component was invalid: '${split[2]}'")

        if (splitCount == 4) {
            color.a = split[3].toIntOrNull() ?: throw NumberFormatException("Alpha component was invalid: '${split[3]}'")
        }
    } catch (nfe: NumberFormatException) {
        throw IllegalArgumentException("Invalid RGB(A) number sequence provided.", nfe)
    }

    return color
}

companion fun HudElementInfo.findGreteorHudElements() = findInstancesOfSubtypesOf<HudElementInfo<*>>("net.greemdev.meteor.hud")
