/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */
@file:JvmName("KtUtils")
@file:Suppress("NOTHING_TO_INLINE", "unused", "FunctionName")
@file:OptIn(ExperimentalContracts::class)

package net.greemdev.meteor.util

import com.google.common.base.MoreObjects
import meteordevelopment.meteorclient.gui.widgets.pressable.WPressable
import net.fabricmc.loader.api.FabricLoader
import net.minecraft.network.protocol.Packet
import org.apache.logging.log4j.LogManager
import org.apache.logging.log4j.Logger
import org.apache.logging.log4j.message.MessageFactory
import java.awt.Color
import java.io.File
import java.io.FileFilter
import java.lang.IllegalStateException
import java.nio.file.Path
import java.text.SimpleDateFormat
import java.util.*
import java.util.function.BiConsumer
import java.util.function.Consumer
import java.util.function.Supplier
import kotlin.contracts.ExperimentalContracts
import kotlin.contracts.InvocationKind
import kotlin.contracts.contract
import kotlin.reflect.KClass
import kotlin.reflect.KMutableProperty
import kotlin.reflect.full.*
import kotlin.time.Clock

inline fun <T> getOrNull(crossinline func: Getter<T>): T? = runCatching(func).getOrNull()
fun <T> supplyOrNull(func: Supplier<T>): T? = getOrNull(func.kotlin)

inline fun tryOrIgnore(crossinline func: Action) = runCatching(func).getOrDefault(Unit)
fun runOrIgnore(runnable: Runnable) = tryOrIgnore(runnable.kotlin)

@JvmName("getRandomElement")
inline fun <T> `java-getRandomElement`(coll: Collection<T>): T = coll.random()

inline fun <T : Any> Collection<T>.findFirst() = optionalOf(firstOrNull())
inline fun <T : Any> Collection<T>.findLast() = optionalOf(firstOrNull())
inline fun <T : Any> Collection<T>.find(predicate: Predicate<T>) = optionalOf(firstOrNull(predicate))

fun getLogger(value: Any): Logger = when (value) {
    is String -> LogManager.getLogger(value)
    is Class<*> -> LogManager.getLogger(value)
    is KClass<*> -> LogManager.getLogger(value.java)
    is MessageFactory -> LogManager.getLogger(value)
    else -> LogManager.getLogger(value)
}

inline infix fun Any?.eq(other: Any?) = Objects.equals(this, other)
inline fun hashOf(vararg objects: Any?) = Objects.hash(objects)

inline fun Any.stringHelper(): MoreObjects.ToStringHelper = when (this) {
    is String -> MoreObjects.toStringHelper(this)
    else -> MoreObjects.toStringHelper(this)
}

inline fun <reified T> stringHelper(): MoreObjects.ToStringHelper = MoreObjects.toStringHelper(T::class.java)

fun <T : Any> T.descriptorString(omitNulls: Boolean = true): String {
    val sh = stringHelper()
    if (omitNulls)
        sh.omitNullValues()

    return sh.addProperties(this).toString()
}

fun <T : Any> MoreObjects.ToStringHelper.addProperties(value: T): MoreObjects.ToStringHelper {
    value.javaClass.kotlin.declaredMemberProperties.forEach {
        add(it.name, it.get(value))
    }
    return this
}

inline operator fun FabricLoader.contains(modId: String) = isModLoaded(modId)

fun <T> T?.coalesce(other: T) = this ?: other
fun <T> Collection<T>?.lastIndex() = orEmpty().size - 1

typealias MeteorColor = meteordevelopment.meteorclient.utils.render.color.Color
typealias AwtColor = Color

fun colorOf(value: Any): MeteorColor = when (value) {
    is String -> {
        when {
            value.contains(",") -> MeteorColor.fromString(value)

            (value.startsWith("#") && value.length == 7) || value.length == 6 ->
                MeteorColor(value.takeLast(6).toInt(16))

            (value.startsWith("#") && value.length == 9) || value.length == 8 ->
                MeteorColor(value.takeLast(8).take(6).toInt(16)).apply {
                    a = value.takeLast(2).toInt(16)
                }

            else -> throw NumberFormatException("Illegal or unknown color value. Only accepts R,G,B(,A); (#)RRGGBB; and (#)RRGGBBAA")
        }
    }

    is Int -> MeteorColor(value)
    else -> throw IllegalArgumentException("Illegal or unknown color value. Only accepts R,G,B(,A); (#)RRGGBB; and (#)RRGGBBAA, or a raw RGB int.")
}

fun Date.format(fmt: String): String = SimpleDateFormat(fmt).format(this)

fun <T> firstNotNull(vararg nullables: T?) = nullables.firstNotNullOf(selfMapper())
fun <T> Iterable<T?>.firstNotNull(): T = firstNotNullOf(selfMapper())

fun <T> List<T>.indexedForEach(consumer: BiConsumer<Int, T>) =
    this.forEachIndexed { index, t -> consumer.accept(index, t) }

/**
 * Sets the [KMutableProperty]'s value and then returns the new value.
 */
fun <T> KMutableProperty<T>.coalesce(newValue: T): T {
    setter.call(newValue)
    return getter.call()
}

fun <T> Iterable<T>.max(selector: (T) -> Double) = maxOf(selector)


fun <T> Iterable<T>.min(selector: (T) -> Double) = minOf(selector)

fun Class<out Packet<*>>.isServerbound() = simpleName.contains("Serverbound")
fun Class<out Packet<*>>.isClientbound() = simpleName.contains("Clientbound")

fun AwtColor.meteor() = MeteorColor(red, green, blue, alpha)

fun any(vararg conditions: Boolean) = conditions.any()

fun <T, R : Comparable<R>> List<T>.sorted(
    sorted: Boolean = true,
    isAscending: Boolean = true,
    sorter: Mapper<T, R?>
): List<T> {
    return if (sorted) {
        if (isAscending)
            sortedBy(sorter)
        else
            sortedByDescending(sorter)
    } else this
}

fun <T : Any> optionalOf(value: T? = null): Optional<T> = Optional.ofNullable(value)

fun <T : Any> T.optionally(predicate: Predicate<T>) = optionalOf(takeIf(predicate))
fun <T : Any> T.optionallyNot(predicate: Predicate<T>) = optionalOf(takeUnless(predicate))

operator fun File.div(child: String) = File(this, child)
operator fun Path.div(childPath: String): Path = resolve(childPath)
operator fun Path.div(childPath: Path): Path = resolve(childPath)

@JvmName("apply")
fun <T> `apply-java`(value: T, consumer: Consumer<T>) = value.apply(consumer::accept)

@JvmName("let")
fun <T, R> `let-java`(value: T, mapper: Mapper<T, R>) = value.let(mapper::invoke)

@JvmName("currentTime")
fun `Clock-System-now()`() = Clock.System.now()

fun File.filter(predicate: Predicate<File>) = listFiles(FileFilter(predicate))?.toList()

/**
 * Identical to [createNewFile],
 * with the addition of returning false if an I/O error occurs instead of throwing the IO error.
 */
fun File.createFile() = getOrNull { createNewFile() } ?: false

/**
 * If the receiver [KClass] is an `object` definition, return the singleton instance, otherwise call the primary constructor with the provided arguments.
 */
fun <T : Any> KClass<T>.findInstance(vararg args: Any?) = objectInstance ?: primaryConstructor?.call(args)

infix fun <T : WPressable> T.action(func: (T) -> Unit): T {
    this.action = { func(this) }
    return this
}

/**
 * Parses a 6-character long hexadecimal sequence to a [Color] with or without the preceding #.
 */
fun parseHexColor(hex: String) = Color(
    hex.takeLast(6).uppercase()
        .optionally { seq ->
            seq.all { it in '0'..'9' || it in 'A'..'F' }
        }
        .map { getOrNull { it.toInt(16) } }
        .orElseThrow { IllegalArgumentException("Illegal hexadecimal sequence.") }
)

/**
 * ### Functional error handling
 *
 * Intended for use via destructuring:
 * ```val (value, error) = catchErrors { ... }```
 *
 * ### Note:
 * If one value in the pair is present, the other is not.
 * That is to say, if you check whether the error is present, and it isn't, you can assume that the value *is* present.
 *
 * Conversely, if you check whether the value is present, and it isn't, you can assume that an error occurred.
 *
 *
 * Recommended practice is to always check if the exception is present before any further operations, returning if necessary.
 *
 * @sample catchErrors
 */
inline fun <R> catchErrors(func: Getter<R>) =
    runCatching(func).let {
        it.getOrNull() to it.exceptionOrNull()
    }

inline fun <R> Result<R>.throwIfFailure(lazyMessage: Getter<String>): Result<R> {
    contract {
        callsInPlace(lazyMessage, InvocationKind.AT_MOST_ONCE)
    }

    if (isFailure) {
        throw IllegalStateException(lazyMessage(), exceptionOrNull())
    }
    return this
}

infix fun <P1, P2, P3> Pair<P1, P2>.then(value: P3) = Triple(first, second, value)

inline fun <T, R> Result<T>.mapTo(
    failedMessage: String = "mapTo can only be run on a successful Result<R>",
    transform: Mapper<T, R>
) =
    throwIfFailure(constant(failedMessage))
        .map(transform)
        .getOrThrow()

inline fun<T, reified E : Throwable> Result<T>.onFailureOf(type: KClass<E>, action: ValueAction<E>): Result<T> {
    contract {
        callsInPlace(action, InvocationKind.AT_MOST_ONCE)
    }

    type.safeCast(exceptionOrNull())?.let(action)

    return this
}


inline fun <T, R> Result<T>.mapToOrNull(transform: Mapper<T, R>) = map(transform).getOrNull()


inline fun <T : Throwable> T.suppressing(first: Throwable, vararg otherThrowables: Throwable): T {
    addSuppressed(first)
    otherThrowables.forEach(this::addSuppressed)
    return this
}

/**
 * Returns 1 for true, and 0 for false.
 */
fun Boolean.asInt() = if (this) 1 else 0
fun Int.asBoolean() = this >= 1
