/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

@file:JvmName("Args")
@file:Suppress("unused")

package net.greemdev.meteor.commands.api

import com.mojang.brigadier.arguments.*
import meteordevelopment.meteorclient.commands.arguments.*
import net.greemdev.meteor.util.optionalOf
import net.minecraft.commands.arguments.*
import net.minecraft.commands.arguments.blocks.*
import net.minecraft.commands.arguments.coordinates.*
import net.minecraft.commands.arguments.item.*
import net.minecraft.core.Registry
import net.minecraft.network.chat.Component
import net.minecraft.resources.ResourceKey
import net.minecraft.util.context.ContextKeySet
import java.util.regex.Pattern

inline infix fun <reified T> MeteorCommandContext.argument(name: String): Lazy<T> = lazy { getArgument(name, T::class.java) }

inline fun <reified T> MeteorCommandContext.argument(type: ArgumentType<T>, name: String = formatArgType(type)) = lazy { type.get(this, name) }

inline fun<reified T> MeteorCommandContext.argument(
    name: String,
    noinline parser: MeteorCommandContext.(String) -> T
) =
    parser(name)

object Arguments {
    fun module(): ModuleArgumentType = ModuleArgumentType.create()
    fun friend(): FriendArgumentType = FriendArgumentType.create()
    fun player(): PlayerArgumentType = PlayerArgumentType.create()
    fun playerListEntry(): PlayerListEntryArgumentType = PlayerListEntryArgumentType.create()
    fun profile(): ProfileArgumentType = ProfileArgumentType.create()
    fun setting(): SettingArgumentType = SettingArgumentType.create()
    fun settingValue(): SettingValueArgumentType = SettingValueArgumentType.create()
    fun waypoint(): WaypointArgumentType = WaypointArgumentType.create()

    @JvmOverloads fun double(
        min: Double = -Double.MAX_VALUE,
        max: Double = Double.MAX_VALUE
    ): DoubleArgumentType =
        DoubleArgumentType.doubleArg(min, max)

    @JvmOverloads fun float(
        min: Float = -Float.MAX_VALUE,
        max: Float = Float.MAX_VALUE
    ): FloatArgumentType =
        FloatArgumentType.floatArg(min, max)

    @JvmOverloads fun int(
        min: Int = Int.MIN_VALUE,
        max: Int = Int.MAX_VALUE
    ): IntegerArgumentType =
        IntegerArgumentType.integer(min, max)

    @JvmOverloads fun long(
        min: Long = Long.MIN_VALUE,
        max: Long = Long.MAX_VALUE
    ): LongArgumentType =
        LongArgumentType.longArg(min, max)

    @JvmOverloads
    fun vec2(
        centerIntegers: Boolean = true
    ): ArgumentType<Coordinates> =
        Vec2Argument.vec2(centerIntegers)

    @JvmOverloads
    fun vec3(
        centerIntegers: Boolean = true
    ): ArgumentType<Coordinates> =
        Vec3Argument.vec3(centerIntegers)

    fun boolean(): BoolArgumentType = BoolArgumentType.bool()
    fun patternString(pattern: Pattern, errorMessage: Component?) = PatternStringArgument(pattern, optionalOf(errorMessage))
    fun wordString() = StringArgument.word()
    fun quotableString() = StringArgument.string()
    fun greedyString() = StringArgument.greedyString()
    fun blockPredicate() = BlockPredicateArgument.blockPredicate()
    fun blockState() = BlockStateArgument.block()
    fun blockPos(): BlockPosArgumentType = BlockPosArgumentType.blockPos()
    fun columnPos() = ColumnPosArgument.columnPos()
    fun dialog() = DialogArgument.dialog()
    fun rotation() = RotationArgument.rotation()
    fun swizzle() = SwizzleArgument.swizzle()
    fun functions() = FunctionArgument.functions()
    fun feature() = FeatureArgument.feature()
    fun itemPredicate() = ItemPredicateArgument.itemPredicate()
    fun slot() = SlotArgument.slot()
    fun angle() = AngleArgument.angle()
    fun hexColor() = HexColorArgument.hexColor()
    fun heightmapType() = HeightmapTypeArgument.heightmap()
    fun lootModifier(contextKeySet: ContextKeySet) = LootModifierArgument.lootModifier(contextKeySet)
    fun lootPredicate(contextKeySet: ContextKeySet) = LootPredicateArgument.lootPredicate(contextKeySet)
    fun lootTable(contextKeySet: ContextKeySet) = LootTableArgument.lootTable(contextKeySet)
    fun textComponent() = ComponentArgument.textComponent()
    fun dimension() = DimensionArgument.dimension()
    fun entityAnchor() = EntityAnchorArgument.anchor()
    fun entity() = EntityArgument.entity()
    fun entities() = EntityArgument.entities()
    fun playerEntity() = EntityArgument.player()
    fun playerEntities() = EntityArgument.players()
    fun gameProfile() = GameProfileArgument.gameProfile()
    fun message() = MessageArgument.message()
    fun compoundNbtTag(): CompoundNbtTagArgumentType = CompoundNbtTagArgumentType.create()
    fun compoundTag() = CompoundTagArgument.compoundTag()
    fun nbtPath() = NbtPathArgument.nbtPath()
    fun objective() = ObjectiveArgument.objective()
    fun objectiveCriteria() = ObjectiveCriteriaArgument.criteria()
    fun operation() = OperationArgument.operation()
    fun<R : Registry<T>, T : ResourceKey<R>> resource(registry: T) = ResourceArgument.resource(registry)
    fun intRange() = RangeArgument.intRange()
    fun floatRange() = RangeArgument.floatRange()
    fun swingAnimation() = SwingAnimationArgument.swingAnimationType()
    fun scoreboardSlot() = ScoreboardSlotArgument.displaySlot()
    fun scoreHolder() = ScoreHolderArgument.scoreHolder()
    fun scoreHolders() = ScoreHolderArgument.scoreHolders()
    fun team() = TeamArgument.team()
    fun teamColor() = TeamColorArgument.teamColor()
    fun templateMirror() = TemplateMirrorArgument.templateMirror()
    fun templateRotation() = TemplateRotationArgument.templateRotation()
    @JvmOverloads fun time(minimum: Int = 0, maximum: Int = Int.MAX_VALUE) = TimeArgument.time(minimum, maximum)
    fun uuid() = UuidArgument.uuid()
}

private val argTypeSuffixes = arrayOf("Argument", "ArgumentType")

fun formatArgType(argType: ArgumentType<*>) = buildString {
    var typeName = argType::class.simpleName

    require(!typeName.isNullOrEmpty()) { "Invalid ArgumentType name." }

    for (suffix in argTypeSuffixes) {
        if (typeName!!.endsWith(suffix)) {
            typeName = typeName.replace(suffix, "")
            break
        }
    }

    append(typeName.replaceFirstChar(Char::lowercase))
}

inline fun<reified T> ArgumentType<T>.get(ctx: MeteorCommandContext, name: String = formatArgType(this)): T = ctx.getArgument(name, T::class.java)


