/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package net.greemdev.meteor.types

import net.greemdev.meteor.util.MeteorIdentifier
import net.minecraft.resources.Identifier

enum class ChatLogo(@JvmField val resource: Identifier? = null) {
    Meteor(MeteorIdentifier("textures/icons/chat/meteor.png")),
    Greteor(MeteorIdentifier("textures/icons/chat/greteor.png")),
    None;

    override fun toString() = when (this) {
        Meteor -> "Meteor Purple"
        Greteor -> "Greteor Green"
        None -> "No logo"
    }

    fun hasLogo() = resource != null
}
