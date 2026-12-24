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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.example.cardfolio_beta.data.model.*
import com.example.cardfolio_beta.ui.theme.*

@Composable
fun Sky(content: @Composable () -> Unit) {
    Box(
        Modifier.fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFFF7FDFF), Color(0xFFDFEFFD), Color(0xFFF1F4FF))
                )
            )
            .drawBehind {
                drawCircle(
                    Color(0x4273E7DB),
                    size.width * .8f,
                    Offset(-size.width * .45f, size.height * .12f),
                )
                drawCircle(
                    Color(0x26C4B1FF),
                    size.width * .68f,
                    Offset(size.width * 1.3f, size.height * .64f),
                )
            }
    ) {
        content()
    }
}

@Composable
fun Pearl(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    val shape = RoundedCornerShape(24.dp)
    Column(
        modifier
            .shadow(6.dp, shape, ambientColor = Slate, spotColor = Slate)
            .background(Frost, shape)
            .border(1.dp, Color.White, shape)
            .padding(18.dp),
        content = content,
    )
}

@Composable
fun Wordmark() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(32.dp), contentAlignment = Alignment.Center) {
            Box(
                Modifier.offset(x = (-3).dp)
                    .rotate(-15f)
                    .size(17.dp, 23.dp)
                    .background(Color(0xFF8F9EFF), RoundedCornerShape(4.dp))
            )
            Box(
                Modifier.offset(x = 3.dp)
                    .rotate(10f)
                    .size(18.dp, 24.dp)
                    .background(Lagoon, RoundedCornerShape(4.dp))
                    .border(1.dp, Color.White, RoundedCornerShape(4.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text("✦", color = Color.White, fontSize = 13.sp)
            }
        }
        Spacer(Modifier.width(6.dp))
        Text("Card", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
        Text("Folio", color = Tide, fontSize = 21.sp, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
fun Tag(label: String, color: Color = Tide, fill: Color = Mint) {
    Text(
        label,
        Modifier.background(fill, CircleShape).padding(horizontal = 10.dp, vertical = 4.dp),
        color = color,
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        maxLines = 1,
    )
}

@Composable
fun Action(label: String, onClick: () -> Unit, enabled: Boolean = true) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp),
    ) {
        Text(label, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

val PokemonCard.codeLabel: String
    get() = "${expansionCode.substringBefore('-')} #$printedNumber"

@Composable
fun Mini(card: PokemonCard, modifier: Modifier = Modifier) {
    CardArt(
        card.imageUrl?.replace("_R_EN.png", "_R_EN_SM.png"),
        card.name,
        modifier
            .aspectRatio(736f / 1024f)
            .shadow(3.dp, RoundedCornerShape(5.dp))
            .background(Color.White)
            .clip(RoundedCornerShape(5.dp)),
    )
}

@Composable
fun Showcase(cards: List<PokemonCard>, modifier: Modifier = Modifier) {
    BoxWithConstraints(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        val w = minOf(maxWidth * .34f, maxHeight * .66f)
        cards.take(3).forEachIndexed { index, card ->
            val pos =
                when (index) {
                    0 -> -1
                    1 -> 1
                    else -> 0
                }
            Mini(
                card,
                Modifier.offset(x = w * (pos * .77f), y = if (pos == 0) 0.dp else 7.dp)
                    .rotate(pos * 12f)
                    .width(if (pos == 0) w else w * .86f),
            )
        }
    }
}

@Composable
fun Avatar(name: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .background(Prism, CircleShape)
            .padding(3.dp)
            .background(Color.White, CircleShape)
            .padding(2.dp)
            .background(Ice, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        Text(name.take(1).uppercase(), color = Ink, fontSize = 20.sp, fontWeight = FontWeight.Black)
    }
}
