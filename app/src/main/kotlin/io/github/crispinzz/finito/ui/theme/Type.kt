package io.github.crispinzz.finito.ui.theme

import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.crispinzz.finito.R

@OptIn(ExperimentalTextApi::class)
private fun face(weight: Int) = Font(
    R.font.familjen_grotesk,
    FontWeight(weight),
    variationSettings = FontVariation.Settings(FontVariation.weight(weight)),
)

private val Familjen = FontFamily(face(400), face(500), face(600))

private fun style(size: Int, line: Int, weight: Int, tracking: Float = 0f, heading: Boolean = false) = TextStyle(
    fontFamily = Familjen,
    fontWeight = FontWeight(weight),
    fontSize = size.sp,
    lineHeight = line.sp,
    letterSpacing = tracking.em,
    lineBreak = if (heading) LineBreak.Heading else LineBreak.Paragraph,
    lineHeightStyle = LineHeightStyle(LineHeightStyle.Alignment.Center, LineHeightStyle.Trim.Both),
)

object Type {
    /** One number per screen, never two. */
    val number = style(92, 92, 500, -0.04f, heading = true)
    val display = style(44, 47, 500, -0.03f, heading = true)
    val title = style(32, 37, 500, -0.02f, heading = true)
    val option = style(22, 28, 500, -0.01f)
    val body = style(17, 25, 400)
    val action = style(18, 24, 600)
    val small = style(15, 21, 400)
}

@Composable
fun Words(
    text: String,
    style: TextStyle = Type.body,
    modifier: Modifier = Modifier,
    color: Color = Finito.colors.ink,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
) = Words(AnnotatedString(text), style, modifier, color, align, maxLines)

@Composable
fun Words(
    text: AnnotatedString,
    style: TextStyle = Type.body,
    modifier: Modifier = Modifier,
    color: Color = Finito.colors.ink,
    align: TextAlign = TextAlign.Start,
    maxLines: Int = Int.MAX_VALUE,
) = BasicText(text, modifier, style.copy(color = color, textAlign = align), maxLines = maxLines)
