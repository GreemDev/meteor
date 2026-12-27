/*
 * This file is part of the Meteor Client distribution (https://github.com/MeteorDevelopment/meteor-client).
 * Copyright (c) Meteor Development.
 */

package net.greemdev.meteor.util

import kotlin.properties.ReadOnlyProperty
import kotlin.reflect.KProperty

// Looks repetitive however each different type we check for has its own unique overload in LogManager
fun log4j(value: Any) = lazy { getLogger(value) }

fun <T> invoking(func: Getter<T>): FunctionProperty<T> = FunctionProperty(func)
fun <T> invokingOrNull(func: Getter<T>): FunctionProperty<T?> = FunctionProperty { getOrNull(func) }

class FunctionProperty<T>(private val getter: Getter<T>) : ReadOnlyProperty<Any?, T> {
    override fun getValue(thisRef: Any?, property: KProperty<*>) = getter()
}
