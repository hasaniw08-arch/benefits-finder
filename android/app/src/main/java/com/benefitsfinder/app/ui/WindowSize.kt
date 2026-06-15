package com.benefitsfinder.app.ui

import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass

fun WindowWidthSizeClass.isExpandedWidth(): Boolean =
    this == WindowWidthSizeClass.Expanded || this == WindowWidthSizeClass.Medium
