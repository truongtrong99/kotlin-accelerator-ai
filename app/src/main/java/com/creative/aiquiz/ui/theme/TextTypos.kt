package com.creative.aiquiz.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.googlefonts.Font
import androidx.compose.ui.text.googlefonts.GoogleFont
import androidx.compose.ui.unit.sp
import com.creative.aiquiz.R

/**
 * Created by dan on 25/9/25
 *
 * Copyright © 2025 Dan Tech. All rights reserved.
 */

val BeVietnamPro = FontFamily(
    Font(
        googleFont = GoogleFont("Be Vietnam Pro"),
        fontProvider = GoogleFont.Provider(
            providerAuthority = "com.google.android.gms.fonts",
            providerPackage = "com.google.android.gms",
            certificates = R.array.com_google_android_gms_fonts_certs
        )
    )
)

val BeVietnamProCompose @Composable get() = FontFamily(
    Font(
        googleFont = GoogleFont("Be Vietnam Pro"),
        fontProvider = GoogleFont.Provider(
            providerAuthority = "com.google.android.gms.fonts",
            providerPackage = "com.google.android.gms",
            certificates = R.array.com_google_android_gms_fonts_certs
        )
    )
)

val typographyH1 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Bold,
    fontSize = 48.sp,
)

val typographyH2 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Bold,
    fontSize = 40.sp,
)

val typographyH3 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Bold,
    fontSize = 32.sp,
)

val typographyH4 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.SemiBold,
    fontSize = 28.sp,
)

val typographyH5 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.SemiBold,
    fontSize = 24.sp,
)

val typographySubtitle1 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
)

val typographySubtitle2 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Bold,
    fontSize = 16.sp,
)

val typographyCaption1 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
)

val typographyCaption1Bold @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Bold,
    fontSize = 12.sp,
)

val typographyCaption2 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Medium,
    fontSize = 10.sp,
)

val typographyCaption2Bold @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Bold,
    fontSize = 10.sp,
)

val typographyLabel @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
)

val typographyGiantButton @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.SemiBold,
    fontSize = 18.sp,
)

val typographyLargeButton @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
)

val typographyMediumButton @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
)

val typographySmallButton @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.SemiBold,
    fontSize = 12.sp,
)

val typographyTinyButton @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.SemiBold,
    fontSize = 10.sp,
)

val typographyBody1 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
)

val typographyBody1Bold @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.SemiBold,
    fontSize = 16.sp,
)

val typographyBody2 @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.Normal,
    fontSize = 14.sp,
)

val typographyBody2Bold @Composable get() = TextStyle(
    fontFamily = BeVietnamProCompose,
    fontWeight = FontWeight.SemiBold,
    fontSize = 14.sp,
)