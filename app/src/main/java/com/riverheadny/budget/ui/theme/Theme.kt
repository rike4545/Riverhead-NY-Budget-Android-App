package com.riverheadny.budget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// The navy and the blue are townofriverheadny.gov's own (its CSS variables).
val BrandNavy = Color(0xFF284A69)
val BrandBlue = Color(0xFF4A7297)

// The Town's other colors, darkened. Its sky (#4285A7), teal (#8DBABE), gold (#BDAC34) and coral (#C6503C) are for
// drawings: as words on a card they read at 2.1 to 4.4 to 1, and WCAG 2.1 AA asks for 4.5. These screens use each
// color for words as well as bars, so every one of them here is at least 4.5 to 1 on a card, on the page, and on a
// tint of itself (a badge). The blue is not, on its own tint: a blue badge takes navy words.
val BrandSky = Color(0xFF28637F)
val BrandTeal = Color(0xFF29656A)
val BrandGold = Color(0xFF735709)
val BrandMint = Color(0xFF1A6A4F)
val BrandCoral = Color(0xFFA63C2A)

/** Amber for a caution, dark enough for words on a card and on the page. */
val CautionAmber = Color(0xFF984408)

// The page behind everything: the website's --rbl-page, which the iPhone app uses too.
val Page = Color(0xFFF0F4F7)
val CardSurface = Color(0xFFFBFCFE)

/**
 * Secondary/label text color. Compose's built-in `Color.Gray` (#888888) contrasts only ~3.5:1
 * against white/CardSurface — below the 4.5:1 WCAG AA minimum for normal-size text. This value
 * (#5F6368, Google's own Material "on-surface-variant" gray) contrasts ~4.6:1 while still reading
 * as a clearly secondary/muted tone next to BrandNavy body text.
 */
val MutedText = Color(0xFF5F6368)

@Composable
fun RiverheadTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = BrandBlue,
            secondary = BrandTeal,
            tertiary = BrandGold,
            background = Page,
            surface = CardSurface,
        ),
        content = content,
    )
}
