/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package net.greemdev.meteor

import meteordevelopment.meteorclient.MeteorClient
import meteordevelopment.meteorclient.addons.GithubRepo
import meteordevelopment.meteorclient.addons.MeteorAddon
import meteordevelopment.meteorclient.commands.Commands
import meteordevelopment.meteorclient.systems.hud.Hud
import meteordevelopment.meteorclient.systems.hud.HudElementInfo
import meteordevelopment.meteorclient.systems.hud.HudGroup
import meteordevelopment.meteorclient.systems.modules.Category
import meteordevelopment.meteorclient.systems.modules.Modules
import meteordevelopment.meteorclient.utils.render.DisplayItemUtils
import net.greemdev.meteor.util.*
import net.greemdev.meteor.util.meteor.starscript.initGStarscript
import net.minecraft.world.item.Items


private val category = Category(Greteor::class.simpleName) {
    DisplayItemUtils.toStack(Items.CONCRETE_POWDER.lime)
}
private val hudGroup = HudGroup(Greteor::class.simpleName)

object Greteor : MeteorAddon() {

    init {
        super.name = Greteor::class.java.simpleName
        super.authors = arrayOf("GreemDev")
        if (!super.color.parse("38,193,54")) {
            error("Color broke somehow")
        }
    }

    override fun getCommit(): String? {
        return MeteorClient.MOD_META
            .getCustomValue(MeteorClient.MOD_ID + ":commit")
            .asString.ifEmpty { null }
    }

    override fun getRepo() = GithubRepo("GreemDev", "meteor", "greteor-26.4", null)

    override fun getPackage(): String = Greteor::class.java.packageName

    override fun onInitialize() {
        initGStarscript()
        GModule.findAll().forEach(Modules.get()::add)
        GCommand.findAll().forEach(Commands::add)
        HudElementInfo.findGreteorHudElements().forEach(Hud.get()::register)
    }

    override fun onRegisterCategories() {
        Modules.registerCategory(category)
    }

    @JvmStatic
    @get:JvmName("logger")
    val logger by log4j(Greteor::class)

    fun category() = category
    fun hudGroup() = hudGroup
}
