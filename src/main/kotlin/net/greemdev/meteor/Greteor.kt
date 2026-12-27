/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package net.greemdev.meteor

import meteordevelopment.meteorclient.systems.hud.HudGroup
import meteordevelopment.meteorclient.systems.modules.Category
import meteordevelopment.meteorclient.utils.render.DisplayItemUtils
import net.greemdev.meteor.util.log4j
import net.minecraft.world.item.Items


private val category = Category(Greteor::class.simpleName) {
    DisplayItemUtils.toStack(Items.CONCRETE_POWDER.lime)
}
private val hudGroup = HudGroup(Greteor::class.simpleName)

object Greteor {
    @JvmStatic
    @get:JvmName("logger")
    val logger by log4j("Greteor")

    fun category() = category
    fun hudGroup() = hudGroup
}
