/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

@file:Suppress("unused") // api

package net.greemdev.meteor.util.meteor

import it.unimi.dsi.fastutil.objects.Reference2IntMap
import meteordevelopment.meteorclient.renderer.text.FontFace
import meteordevelopment.meteorclient.settings.*
import meteordevelopment.meteorclient.systems.modules.Module
import meteordevelopment.meteorclient.utils.misc.IChangeable
import meteordevelopment.meteorclient.utils.misc.ICopyable
import meteordevelopment.meteorclient.utils.misc.IGetter
import meteordevelopment.meteorclient.utils.misc.ISerializable
import meteordevelopment.meteorclient.utils.misc.Keybind
import meteordevelopment.meteorclient.utils.misc.MyPotion
import meteordevelopment.meteorclient.utils.render.color.SettingColor
import net.greemdev.meteor.util.Initializer
import net.minecraft.core.BlockPos
import net.minecraft.core.particles.ParticleType
import net.minecraft.network.protocol.PacketType
import net.minecraft.resources.ResourceKey
import net.minecraft.sounds.SoundEvent
import net.minecraft.world.effect.MobEffect
import net.minecraft.world.entity.EntityType
import net.minecraft.world.inventory.MenuType
import net.minecraft.world.item.Item
import net.minecraft.world.item.enchantment.Enchantment
import net.minecraft.world.level.block.Block
import net.minecraft.world.level.block.entity.BlockEntityType
import org.joml.Vector3d
import java.io.File
import java.util.function.Supplier
import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

@Suppress("NOTHING_TO_INLINE")
inline operator fun <T> IGetter<T>.invoke(): T = get()
@Suppress("NOTHING_TO_INLINE")
inline operator fun <T> Supplier<T>.invoke(): T = get()
infix fun Settings.group(name: String) = group(name, true)

fun Settings.group(name: String? = null, expanded: Boolean = true): SettingGroup =
    name?.let { getGroup(it) ?: createGroup(it, expanded) } ?: group("General", expanded)

inline fun <B : Setting.SettingBuilder<B, V, S>, V : Any, S : Setting<V>> SettingGroup.new(
    builder: B,
    crossinline func: Initializer<B>
) =
    SettingDelegate(this, builder.apply(func))

class SettingDelegate<B : Setting.SettingBuilder<B, V, S>, V : Any, S : Setting<V>>(
    group: SettingGroup,
    builder: B
) : ReadOnlyProperty<Any?, S> {

    @Suppress("UNCHECKED_CAST")
    val setting: S = group.add(builder.build())

    override fun getValue(thisRef: Any?, property: KProperty<*>) = setting
}

//collection settings
inline infix fun SettingGroup.stringList(
    crossinline func: StringListSetting.Builder.() -> Unit
): SettingDelegate<StringListSetting.Builder, List<String>, StringListSetting> =
    new(StringListSetting.Builder(), func)

inline infix fun SettingGroup.stringMap(
    crossinline func: StringMapSetting.Builder.() -> Unit
): SettingDelegate<StringMapSetting.Builder, Map<String, String>, StringMapSetting> =
    new(StringMapSetting.Builder(), func)

inline infix fun SettingGroup.blockList(
    crossinline func: BlockListSetting.Builder.() -> Unit
): SettingDelegate<BlockListSetting.Builder, List<Block>, BlockListSetting> =
    new(BlockListSetting.Builder(), func)

inline infix fun SettingGroup.colorList(
    crossinline func: ColorListSetting.Builder.() -> Unit
): SettingDelegate<ColorListSetting.Builder, List<SettingColor>, ColorListSetting> =
    new(ColorListSetting.Builder(), func)

inline infix fun SettingGroup.enchantList(
    crossinline func: EnchantmentListSetting.Builder.() -> Unit
): SettingDelegate<EnchantmentListSetting.Builder, Set<ResourceKey<Enchantment>>, EnchantmentListSetting> =
    new(EnchantmentListSetting.Builder(), func)

inline infix fun SettingGroup.entityTypeList(
    crossinline func: EntityTypeListSetting.Builder.() -> Unit
): SettingDelegate<EntityTypeListSetting.Builder, Set<EntityType<*>>, EntityTypeListSetting> =
    new(EntityTypeListSetting.Builder(), func)

inline infix fun SettingGroup.itemList(
    crossinline func: ItemListSetting.Builder.() -> Unit
): SettingDelegate<ItemListSetting.Builder, List<Item>, ItemListSetting> =
    new(ItemListSetting.Builder(), func)

inline infix fun SettingGroup.moduleList(
    crossinline func: ModuleListSetting.Builder.() -> Unit
): SettingDelegate<ModuleListSetting.Builder, List<Module>, ModuleListSetting> =
    new(ModuleListSetting.Builder(), func)

inline infix fun SettingGroup.packetList(
    crossinline func: PacketListSetting.Builder.() -> Unit
): SettingDelegate<PacketListSetting.Builder, Set<PacketType<*>>, PacketListSetting> =
    new(PacketListSetting.Builder(), func)

inline infix fun SettingGroup.particleTypeList(
    crossinline func: ParticleTypeListSetting.Builder.() -> Unit
): SettingDelegate<ParticleTypeListSetting.Builder, List<ParticleType<*>>, ParticleTypeListSetting> =
    new(ParticleTypeListSetting.Builder(), func)

inline infix fun SettingGroup.screenHandlerList(
    crossinline func: ScreenHandlerListSetting.Builder.() -> Unit
): SettingDelegate<ScreenHandlerListSetting.Builder, List<MenuType<*>>, ScreenHandlerListSetting> =
    new(ScreenHandlerListSetting.Builder(), func)

inline infix fun SettingGroup.soundList(
    crossinline func: SoundEventListSetting.Builder.() -> Unit
): SettingDelegate<SoundEventListSetting.Builder, List<SoundEvent>, SoundEventListSetting> =
    new(SoundEventListSetting.Builder(), func)

inline infix fun SettingGroup.statusEffectList(
    crossinline func: StatusEffectListSetting.Builder.() -> Unit
): SettingDelegate<StatusEffectListSetting.Builder, List<MobEffect>, StatusEffectListSetting> =
    new(StatusEffectListSetting.Builder(), func)

inline infix fun SettingGroup.statusEffectAmplifierMap(
    crossinline func: StatusEffectAmplifierMapSetting.Builder.() -> Unit
): SettingDelegate<StatusEffectAmplifierMapSetting.Builder, Reference2IntMap<MobEffect>, StatusEffectAmplifierMapSetting> =
    new(StatusEffectAmplifierMapSetting.Builder(), func)

inline infix fun SettingGroup.storageBlockList(
    crossinline func: StorageBlockListSetting.Builder.() -> Unit
): SettingDelegate<StorageBlockListSetting.Builder, List<BlockEntityType<*>>, StorageBlockListSetting> =
    new(StorageBlockListSetting.Builder(), func)

//single settings
inline infix fun<T> SettingGroup.blockData(
    crossinline func: BlockDataSetting.Builder<T>.() -> Unit
): SettingDelegate<BlockDataSetting.Builder<T>, Map<Block, T>, BlockDataSetting<T>> where T : ICopyable<T>, T : ISerializable<T>, T : IChangeable, T : IBlockData<T> =
    new(BlockDataSetting.Builder<T>(), func)

inline infix fun SettingGroup.blockPos(
    crossinline func: BlockPosSetting.Builder.() -> Unit
): SettingDelegate<BlockPosSetting.Builder, BlockPos, BlockPosSetting> =
    new(BlockPosSetting.Builder(), func)

inline infix fun SettingGroup.block(
    crossinline func: BlockSetting.Builder.() -> Unit
): SettingDelegate<BlockSetting.Builder, Block, BlockSetting> =
    new(BlockSetting.Builder(), func)

inline infix fun SettingGroup.bool(
    crossinline func: BoolSetting.Builder.() -> Unit
): SettingDelegate<BoolSetting.Builder, Boolean, BoolSetting> =
    new(BoolSetting.Builder(), func)

inline infix fun SettingGroup.color(
    crossinline func: ColorSetting.Builder.() -> Unit
): SettingDelegate<ColorSetting.Builder, SettingColor, ColorSetting> =
    new(ColorSetting.Builder(), func)

inline infix fun SettingGroup.double(
    crossinline func: DoubleSetting.Builder.() -> Unit
): SettingDelegate<DoubleSetting.Builder, Double, DoubleSetting> =
    new(DoubleSetting.Builder(), func)

inline infix fun <T : Enum<T>> SettingGroup.enum(
    crossinline func: EnumSetting.Builder<T>.() -> Unit
): SettingDelegate<EnumSetting.Builder<T>, T, EnumSetting<T>> =
    new(EnumSetting.Builder(), func)

inline infix fun SettingGroup.font(
    crossinline func: FontFaceSetting.Builder.() -> Unit
): SettingDelegate<FontFaceSetting.Builder, FontFace, FontFaceSetting> =
    new(FontFaceSetting.Builder(), func)

inline infix fun SettingGroup.file(
    crossinline func: FileSetting.Builder.() -> Unit
): SettingDelegate<FileSetting.Builder, File, FileSetting> =
    new(FileSetting.Builder(), func)

inline infix fun SettingGroup.int(
    crossinline func: IntSetting.Builder.() -> Unit
): SettingDelegate<IntSetting.Builder, Int, IntSetting> =
    new(IntSetting.Builder(), func)

inline infix fun SettingGroup.long(
    crossinline func: LongSetting.Builder.() -> Unit
): SettingDelegate<LongSetting.Builder, Long, LongSetting> =
    new(LongSetting.Builder(), func)

inline infix fun SettingGroup.item(
    crossinline func: ItemSetting.Builder.() -> Unit
): SettingDelegate<ItemSetting.Builder, Item, ItemSetting> =
    new(ItemSetting.Builder(), func)

inline infix fun SettingGroup.keybind(
    crossinline func: KeybindSetting.Builder.() -> Unit
): SettingDelegate<KeybindSetting.Builder, Keybind, KeybindSetting> =
    new(KeybindSetting.Builder(), func)

inline infix fun SettingGroup.potion(
    crossinline func: EnumSetting.Builder<MyPotion>.() -> Unit
): SettingDelegate<EnumSetting.Builder<MyPotion>, MyPotion, EnumSetting<MyPotion>> =
    new(PotionSetting.Builder(), func)

inline infix fun SettingGroup.string(
    crossinline func: StringSetting.Builder.() -> Unit
): SettingDelegate<StringSetting.Builder, String, StringSetting> =
    new(StringSetting.Builder(), func)

inline infix fun SettingGroup.providedString(
    crossinline func: ProvidedStringSetting.Builder.() -> Unit
): SettingDelegate<ProvidedStringSetting.Builder, String, ProvidedStringSetting> =
    new(ProvidedStringSetting.Builder(), func)

inline infix fun SettingGroup.vec3d(
    crossinline func: Vector3dSetting.Builder.() -> Unit
): SettingDelegate<Vector3dSetting.Builder, Vector3d, Vector3dSetting> =
    new(Vector3dSetting.Builder(), func)
