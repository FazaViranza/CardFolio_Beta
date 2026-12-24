package com.example.cardfolio_beta.view.components

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.integerResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.example.cardfolio_beta.R
import com.example.cardfolio_beta.data.model.*
import com.example.cardfolio_beta.ui.theme.*

@Composable
fun Sky(content: @Composable () -> Unit) {
    val skyLeftRadius = layoutFraction(R.fraction.sky_left_radius)
    val skyLeftX = layoutFraction(R.fraction.sky_left_x)
    val skyLeftY = layoutFraction(R.fraction.sky_left_y)
    val skyRightRadius = layoutFraction(R.fraction.sky_right_radius)
    val skyRightX = layoutFraction(R.fraction.sky_right_x)
    val skyRightY = layoutFraction(R.fraction.sky_right_y)

    val leftOrb = colorResource(R.color.orb_left)
    val rightOrb = colorResource(R.color.orb_right)
    Box(
        Modifier.fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        colorResource(R.color.sky_top),
                        colorResource(R.color.sky_middle),
                        colorResource(R.color.sky_bottom),
                    )
                )
            )
            .drawBehind {
                drawCircle(
                    leftOrb,
                    size.width * skyLeftRadius,
                    Offset(-size.width * skyLeftX, size.height * skyLeftY),
                )
                drawCircle(
                    rightOrb,
                    size.width * skyRightRadius,
                    Offset(size.width * skyRightX, size.height * skyRightY),
                )
            }
    ) {
        content()
    }
}

@Composable
fun Pearl(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(dimensionResource(R.dimen.radius_24))
    Column(
        modifier
            .shadow(
                dimensionResource(R.dimen.elevation_6),
                shape,
                ambientColor = Slate,
                spotColor = Slate,
            )
            .background(Frost, shape)
            .border(dimensionResource(R.dimen.space_1), colorResource(R.color.panel_edge), shape)
            .padding(dimensionResource(R.dimen.space_18)),
        content = content,
    )
}

@Composable
fun Wordmark() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier.size(dimensionResource(R.dimen.brand_mark)),
            contentAlignment = Alignment.Center,
        ) {
            Box(
                Modifier.offset(x = -dimensionResource(R.dimen.space_3))
                    .rotate(integerResource(R.integer.brand_left_angle).toFloat())
                    .size(dimensionResource(R.dimen.space_17), dimensionResource(R.dimen.space_23))
                    .background(
                        colorResource(R.color.logo_back),
                        RoundedCornerShape(dimensionResource(R.dimen.radius_4)),
                    )
            )
            Box(
                Modifier.offset(x = dimensionResource(R.dimen.space_3))
                    .rotate(integerResource(R.integer.brand_right_angle).toFloat())
                    .size(dimensionResource(R.dimen.space_18), dimensionResource(R.dimen.space_24))
                    .background(Lagoon, RoundedCornerShape(dimensionResource(R.dimen.radius_4)))
                    .border(
                        dimensionResource(R.dimen.space_1),
                        colorResource(R.color.white),
                        RoundedCornerShape(dimensionResource(R.dimen.radius_4)),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    stringResource(R.string.sparkle),
                    color = colorResource(R.color.on_accent),
                    fontSize = textDimension(R.dimen.text_secondary),
                )
            }
        }
        Spacer(Modifier.width(dimensionResource(R.dimen.space_6)))
        Text(
            stringResource(R.string.brand_card),
            color = Ink,
            fontSize = textDimension(R.dimen.text_brand),
            fontWeight = FontWeight.ExtraBold,
        )
        Text(
            stringResource(R.string.brand_folio),
            color = Tide,
            fontSize = textDimension(R.dimen.text_brand),
            fontWeight = FontWeight.ExtraBold,
        )
    }
}

@Composable
fun Tag(label: String, color: Color = Tide, fill: Color = Mint) {
    Text(
        label,
        Modifier.background(fill, CircleShape)
            .padding(
                horizontal = dimensionResource(R.dimen.space_10),
                vertical = dimensionResource(R.dimen.space_4),
            ),
        color = color,
        fontSize = textDimension(R.dimen.text_badge),
        fontWeight = FontWeight.Bold,
        maxLines = 1,
    )
}

@Composable
fun Action(label: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier =
            Modifier.fillMaxWidth().heightIn(min = dimensionResource(R.dimen.primary_min_height)),
        elevation =
            ButtonDefaults.buttonElevation(defaultElevation = dimensionResource(R.dimen.space_3)),
    ) {
        Text(label, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

val PokemonCard.codeLabel: String
    @Composable
    get() = stringResource(R.string.card_code, expansionCode.substringBefore('-'), printedNumber)

@Composable
fun Mini(card: PokemonCard, modifier: Modifier = Modifier) {
    CardArt(
        rememberCardImage(card.thumbnailUrl),
        card.name,
        modifier
            .aspectRatio(layoutFraction(R.fraction.card_ratio))
            .shadow(
                dimensionResource(R.dimen.elevation_3),
                RoundedCornerShape(dimensionResource(R.dimen.radius_5)),
            )
            .background(colorResource(R.color.white))
            .clip(RoundedCornerShape(dimensionResource(R.dimen.radius_5))),
    )
}

@Composable
fun Showcase(cards: List<PokemonCard>, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val w =
            minOf(
                maxWidth * layoutFraction(R.fraction.showcase_width),
                maxHeight * layoutFraction(R.fraction.showcase_height),
            )
        cards.take(3).forEachIndexed { index, card ->
            val pos =
                when (index) {
                    0 -> -1
                    1 -> 1
                    else -> 0
                }
            Mini(
                card,
                Modifier.offset(
                        x = w * (pos * layoutFraction(R.fraction.showcase_offset)),
                        y =
                            if (pos == 0) dimensionResource(R.dimen.zero)
                            else dimensionResource(R.dimen.space_7),
                    )
                    .rotate(pos * integerResource(R.integer.showcase_angle).toFloat())
                    .width(if (pos == 0) w else w * layoutFraction(R.fraction.showcase_side_scale)),
            )
        }
    }
}

@Composable
fun Avatar(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(Prism, CircleShape)
            .padding(dimensionResource(R.dimen.space_3))
            .background(colorResource(R.color.white), CircleShape)
            .padding(dimensionResource(R.dimen.space_2))
            .background(Ice, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            name.take(1).uppercase(),
            color = Ink,
            fontSize = textDimension(R.dimen.text_stat),
            fontWeight = FontWeight.Black,
        )
    }
}
