/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package net.greemdev.meteor.hud.element

import meteordevelopment.meteorclient.systems.hud.HudElementInfo
import meteordevelopment.meteorclient.systems.hud.elements.MeteorTextHud
import meteordevelopment.meteorclient.systems.hud.elements.TextHud

object GreteorTextHud {
    @JvmStatic
    fun init() {
        mainHandDurability = MeteorTextHud.addPreset(
            "Main Hand Durability",
            "#5{player.hand.durability}#4/#2{player.hand.max_durability}",
            -1,
            TextHud.Shown.WhenTrue,
            "{player.hand.count == 1 and player.hand.max_durability > 0}"
        )
        offhandDurability = MeteorTextHud.addPreset(
            "Offhand Durability",
            "#5{player.offhand.durability}#4/#2{player.offhand.max_durability}",
            -1,
            TextHud.Shown.WhenTrue,
            "{player.offhand.count == 1 and player.offhand.max_durability > 0}"
        )
    }

    lateinit var mainHandDurability: HudElementInfo<TextHud>.Preset
    lateinit var offhandDurability: HudElementInfo<TextHud>.Preset
}
