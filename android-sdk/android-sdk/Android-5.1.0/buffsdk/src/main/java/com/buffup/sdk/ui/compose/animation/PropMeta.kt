package com.buffup.sdk.ui.compose.animation

import androidx.compose.runtime.Composable

internal sealed interface PropMeta<Property> {
    val value: Property @Composable get

    companion object {
        fun <T> conditional(
            baseValue: T,
            predicate: Boolean = true,
            generate: (T) -> PropMeta<T>,
        ): PropMeta<T> = if (predicate) generate.invoke(baseValue)
        else StaticPropMeta(baseValue)
    }
}

internal class StaticPropMeta<Property>(
    private val _value: Property,
) : PropMeta<Property> {
    override val value: Property
        @Composable get() = _value
}

internal class TargetPropMeta<Property> private constructor(
    val title: String,
    val initialValue: Property,
    val targetValue: Property,
    val animationSpec: PropAnimSpec<Float, Property>,
    val initializer: TargetPropInitializer<Property>,
) : PropMeta<Property> {
    override val value: Property
        @Composable
        get() = initializer.animated(meta = this)

    companion object {
        fun <T> create(
            title: String,
            initialValue: T,
            targetValue: T = initialValue,
            animationSpec: PropAnimSpec<Float, T>,
            initializer: TargetPropInitializer<T>,
        ) = TargetPropMeta(
            title = title,
            initialValue = initialValue,
            targetValue = targetValue,
            animationSpec = animationSpec,
            initializer = initializer,
        )
    }
}

internal inline fun <T, R> TargetPropMeta<T>.transform(
    initializer: TargetPropInitializer<R>,
    crossinline transform: T.() -> R,
) = TargetPropMeta.create(
    title = title,
    initialValue = transform.invoke(initialValue),
    targetValue = transform.invoke(targetValue),
    animationSpec = animationSpec.clone(),
    initializer = initializer,
)
