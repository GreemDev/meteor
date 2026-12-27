/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

@file:Suppress("unused")

package net.greemdev.meteor.util

import java.util.function.Consumer
import java.util.function.Function
import java.util.function.Supplier

typealias Action = () -> Unit
typealias SuspendingAction = suspend () -> Unit

typealias ValueAction<T> = Mapper<T, Unit>
typealias SuspendingValueAction<T> = SuspendingMapper<T, Unit>

typealias Predicate<T> = Mapper<T, Boolean>
typealias SuspendingPredicate<T> = SuspendingMapper<T, Boolean>

typealias Initializer<T> = T.() -> Unit
typealias SuspendingInitializer<T> = suspend T.() -> Unit

typealias Getter<T> = () -> T
typealias SuspendingGetter<T> = suspend () -> T

typealias Mapper<I, O> = (I) -> O
typealias SuspendingMapper<I, O> = suspend (I) -> O

typealias Visitor<T> = (T) -> T
typealias SuspendingVisitor<T> = suspend (T) -> T

typealias VisitorOn<T> = T.() -> T
typealias SuspendingVisitorOn<T> = suspend T.() -> T


private typealias JavaPredicate<T> = java.util.function.Predicate<T>

fun noOperation(): Action = { }
fun <T> blackHole(): ValueAction<T> = { }
fun <T> constant(value: T): Getter<T> = { value }
fun <T> selfMapper(): Mapper<T, T> = { it }

// Kotlin to Java & vice versa lambda type conversions for interoperability


// Action <-> Runnable
inline val Action.java: Runnable
    get() = Runnable(this::invoke)

inline val Runnable.kotlin: Action
    get() = this::run


// ValueAction <-> Consumer
inline val <T> ValueAction<T>.java: Consumer<T>
    get() = Consumer(this::invoke)

inline val <T> Consumer<T>.kotlin: ValueAction<T>
    get() = this::accept

inline val <T> Predicate<T>.java: JavaPredicate<T>
    get() = JavaPredicate(this::invoke)

inline val <T> JavaPredicate<T>.kotlin: Predicate<T>
    get() = this::test


// Getter <-> Supplier
inline val <T> Getter<T>.java: Supplier<T>
    get() = Supplier(this::invoke)

inline val <T> Supplier<T>.kotlin: Getter<T>
    get() = this::get


// Mapper <-> Function
inline val <I, O> Mapper<I, O>.java: java.util.function.Function<I, O>
    get() = Function(this::invoke)

inline val <I, O> Function<I, O>.kotlin: Mapper<I, O>
    get() = this::apply
