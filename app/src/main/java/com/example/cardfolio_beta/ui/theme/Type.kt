package com.example.cardfolio_beta.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import com.example.cardfolio_beta.R

@Composable
fun appTypography() =
    Typography(
        bodyLarge =
            TextStyle(
                fontSize = textDimension(R.dimen.text_body_large),
                lineHeight = textDimension(R.dimen.line_height_23),
            ),
        bodyMedium =
            TextStyle(
                fontSize = textDimension(R.dimen.text_body),
                lineHeight = textDimension(R.dimen.line_height_20),
            ),
        labelLarge =
            TextStyle(
                fontSize = textDimension(R.dimen.text_action),
                lineHeight = textDimension(R.dimen.line_height_20),
                fontWeight = FontWeight.Bold,
            ),
        labelMedium =
            TextStyle(
                fontSize = textDimension(R.dimen.text_caption),
                lineHeight = textDimension(R.dimen.line_height_16),
                fontWeight = FontWeight.Medium,
            ),
    )
