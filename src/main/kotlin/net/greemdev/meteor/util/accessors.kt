/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

@file:JvmName("Accessors")
package net.greemdev.meteor.util

import meteordevelopment.meteorclient.MeteorClient
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.client.Minecraft
import net.minecraft.resources.Identifier

@get:JvmName("minecraft")
val minecraft: Minecraft by invoking(Minecraft::getInstance)
@get:JvmName("meteor")
val meteor: MeteorClient = MeteorClient.INSTANCE
@get:JvmName("modLoader")
val modLoader: FabricLoader by invoking(FabricLoader::getInstance)

@Suppress("FunctionName")
fun MeteorIdentifier(path: String): Identifier = MeteorClient.identifier(path)
