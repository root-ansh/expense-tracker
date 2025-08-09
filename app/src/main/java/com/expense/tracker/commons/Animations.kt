package com.expense.tracker.commons

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally

fun slideInWithFade(duration: Int = 500) = slideInHorizontally(
    initialOffsetX = { it },
    animationSpec = tween(duration, easing = FastOutSlowInEasing)
) + fadeIn(tween(duration))

fun slideOutWithFade(duration: Int = 500) = slideOutHorizontally(
    targetOffsetX = { -it },
    animationSpec = tween(duration, easing = FastOutSlowInEasing)
) + fadeOut(tween(duration))

fun popSlideInWithFade(duration: Int = 500) = slideInHorizontally(
    initialOffsetX = { -it },
    animationSpec = tween(duration, easing = FastOutSlowInEasing)
) + fadeIn(tween(duration))

fun popSlideOutWithFade(duration: Int = 500) = slideOutHorizontally(
    targetOffsetX = { it },
    animationSpec = tween(duration, easing = FastOutSlowInEasing)
) + fadeOut(tween(duration))
