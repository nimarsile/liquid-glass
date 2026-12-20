package com.quiztool.glass

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.kyant.backdrop.backdrops.layerBackdrop
import com.kyant.backdrop.backdrops.rememberLayerBackdrop
import com.kyant.backdrop.drawBackdrop
import com.kyant.backdrop.effects.blur
import com.kyant.backdrop.effects.lens
import com.kyant.backdrop.effects.vibrancy
import com.kyant.backdrop.highlight.Highlight
import kotlin.math.roundToInt

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { GlassApp() }
    }
}

@Composable
private fun GlassApp() {
    var selected by remember { mutableIntStateOf(0) }
    var toggle by remember { mutableStateOf(true) }
    var slider by remember { mutableFloatStateOf(0.6f) }
    val backdrop = rememberLayerBackdrop()
    val titles = listOf("今日", "学科", "单词")

    Box(Modifier.fillMaxSize()) {
        // Background recorded as backdrop
        Box(
            Modifier.fillMaxSize().layerBackdrop(backdrop)
                .background(Brush.linearGradient(listOf(Color(0xFF0B63E5), Color(0xFF12C2A0), Color(0xFFFF7AC6), Color(0xFFFFB347))))
        ) {
            Canvas(Modifier.fillMaxSize()) {
                val cols = listOf(Color(0xFFFFD93D), Color(0xFF7B2FF7), Color(0xFFFF4D6D), Color(0xFF00E5FF), Color.White)
                for (i in 0 until 14) {
                    drawCircle(cols[i % cols.size].copy(alpha = 0.55f), radius = 60f + (i % 4) * 45f,
                        center = Offset(size.width * ((i * 37 % 100) / 100f), size.height * ((i * 53 % 100) / 100f)))
                }
                for (i in 0 until 9) {
                    drawLine(Color.White.copy(alpha = 0.35f), Offset(0f, size.height * i / 8f),
                        Offset(size.width, size.height * (i + 2) / 8f), strokeWidth = 6f)
                }
            }
            Column(Modifier.fillMaxSize().padding(24.dp).padding(top = 48.dp)) {
                BasicText("液态玻璃原型", style = TextStyle(Color.White, 30.sp, FontWeight.Bold))
                BasicText("Kyant0 真折射 · CI 正规构建", style = TextStyle(Color.White.copy(0.9f), 15.sp))
                Spacer(Modifier.height(28.dp))
                BasicText(titles[selected], style = TextStyle(Color.White, 44.sp, FontWeight.Bold))
                BasicText("拖动或点按底部标签，透镜会弯折放大下面的文字。滚动页面看卡片折射。", style = TextStyle(Color.White, 16.sp))
            }
        }

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp).padding(top = 300.dp, bottom = 130.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            GlassCard(backdrop) {
                BasicText("玻璃卡片", style = TextStyle(Color.White, 20.sp, FontWeight.Bold))
                Spacer(Modifier.height(6.dp))
                BasicText("中心清透、边缘折射，背景圆圈和斜线会被透镜弯折。", style = TextStyle(Color.White, 15.sp))
            }
            GlassCard(backdrop) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicText("玻璃开关", style = TextStyle(Color.White, 17.sp, FontWeight.Bold), modifier = Modifier.weight(1f))
                    GlassToggle(backdrop, toggle) { toggle = it }
                }
                Spacer(Modifier.height(16.dp))
                BasicText("玻璃滑杆 ${(slider * 100).roundToInt()}%", style = TextStyle(Color.White, 17.sp, FontWeight.Bold))
                Spacer(Modifier.height(10.dp))
                GlassSlider(backdrop, slider) { slider = it }
            }
            Box(
                Modifier.fillMaxWidth().height(58.dp)
                    .drawBackdrop(backdrop, shape = { RoundedCornerShape(29.dp) },
                        effects = { vibrancy(); blur(2.dp.toPx()); lens(16.dp.toPx(), 22.dp.toPx(), depthEffect = true) },
                        highlight = { Highlight.Default },
                        onDrawSurface = { drawRect(Color.White.copy(alpha = 0.14f)) })
                    .clickable { selected = (selected + 1) % 3 },
                contentAlignment = Alignment.Center
            ) { BasicText("玻璃按钮 · 下一页", style = TextStyle(Color.White, 17.sp, FontWeight.Bold)) }
            repeat(3) { i ->
                GlassCard(backdrop) {
                    BasicText("样本 ${i + 1}", style = TextStyle(Color.White, 18.sp, FontWeight.Bold))
                    BasicText("滚动时注意卡片边缘背景的弯折和高光。", style = TextStyle(Color.White, 14.sp))
                }
            }
        }

        GlassTabBar(backdrop, selected, { selected = it },
            Modifier.align(Alignment.BottomCenter).padding(horizontal = 22.dp, vertical = 26.dp).fillMaxWidth().height(72.dp))
    }
}

@Composable
private fun GlassCard(backdrop: com.kyant.backdrop.backdrops.LayerBackdrop, content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxWidth()
            .drawBackdrop(backdrop, shape = { RoundedCornerShape(28.dp) },
                effects = { vibrancy(); blur(2.dp.toPx()); lens(20.dp.toPx(), 26.dp.toPx(), depthEffect = true) },
                highlight = { Highlight.Default },
                onDrawSurface = { drawRect(Color.White.copy(alpha = 0.10f)) })
            .padding(20.dp),
        content = content
    )
}

@Composable
private fun GlassToggle(backdrop: com.kyant.backdrop.backdrops.LayerBackdrop, on: Boolean, onChange: (Boolean) -> Unit) {
    val x by animateFloatAsState(if (on) 1f else 0f, spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMedium), label = "toggle")
    Box(
        Modifier.width(72.dp).height(42.dp)
            .drawBackdrop(backdrop, shape = { RoundedCornerShape(21.dp) },
                effects = { vibrancy(); blur(2.dp.toPx()); lens(12.dp.toPx(), 16.dp.toPx(), depthEffect = true) },
                highlight = { Highlight.Default },
                onDrawSurface = { drawRect(if (on) Color(0xFF34C759).copy(0.35f) else Color.White.copy(0.12f)) })
            .clickable { onChange(!on) }
    ) {
        Box(Modifier.offset { IntOffset((4 + x * 30).dp.roundToPx(), 4.dp.roundToPx()) }.size(34.dp)
            .background(Color.White.copy(0.92f), CircleShape))
    }
}

@Composable
private fun GlassSlider(backdrop: com.kyant.backdrop.backdrops.LayerBackdrop, value: Float, onChange: (Float) -> Unit) {
    var widthPx by remember { mutableIntStateOf(1) }
    Box(
        Modifier.fillMaxWidth().height(44.dp).onSizeChanged { widthPx = it.width }
            .drawBackdrop(backdrop, shape = { RoundedCornerShape(22.dp) },
                effects = { vibrancy(); blur(2.dp.toPx()); lens(12.dp.toPx(), 16.dp.toPx(), depthEffect = true) },
                highlight = { Highlight.Default },
                onDrawSurface = { drawRect(Color.White.copy(alpha = 0.10f)) })
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, _ ->
                    onChange((change.position.x / widthPx).coerceIn(0f, 1f))
                }
            }
    ) {
        Box(Modifier.fillMaxHeight().fillMaxWidth(value).background(Color.White.copy(0.28f), RoundedCornerShape(22.dp)))
        Box(Modifier.offset { IntOffset(((widthPx - 36.dp.toPx()) * value).roundToInt(), 4.dp.roundToPx()) }
            .size(36.dp).background(Color.White.copy(0.95f), CircleShape))
    }
}

@Composable
private fun GlassTabBar(
    backdrop: com.kyant.backdrop.backdrops.LayerBackdrop,
    selected: Int, onSelect: (Int) -> Unit, modifier: Modifier
) {
    val labels = listOf("今日", "学科", "单词")
    val icons = listOf("◉", "▦", "Aa")
    var barWidth by remember { mutableIntStateOf(1) }
    val density = LocalDensity.current
    val pos by animateFloatAsState(selected.toFloat(),
        spring(Spring.DampingRatioMediumBouncy, Spring.StiffnessMediumLow), label = "tab")
    val tabBackdrop = rememberLayerBackdrop()

    Box(modifier.onSizeChanged { barWidth = it.width }) {
        // Label layer recorded so lens refracts icons/text
        Row(Modifier.fillMaxSize().layerBackdrop(tabBackdrop)) {
            labels.forEachIndexed { i, label ->
                Column(Modifier.weight(1f).fillMaxHeight(), horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center) {
                    BasicText(icons[i], style = TextStyle(Color.White, 20.sp, FontWeight.Bold))
                    BasicText(label, style = TextStyle(Color.White, 13.sp, FontWeight.Bold))
                }
            }
        }
        // Glass capsule over page background
        Box(Modifier.fillMaxSize().drawBackdrop(backdrop, shape = { RoundedCornerShape(36.dp) },
            effects = { vibrancy(); blur(2.dp.toPx()); lens(18.dp.toPx(), 24.dp.toPx(), depthEffect = true) },
            highlight = { Highlight.Default },
            onDrawSurface = { drawRect(Color.White.copy(alpha = 0.08f)) }))
        // Lens indicator refracting label layer
        val tabW = barWidth / 3f
        Box(
            Modifier.offset { IntOffset((pos * tabW + with(density) { 5.dp.toPx() }).roundToInt(), with(density) { 5.dp.roundToPx() }) }
                .width(with(density) { (tabW - with(density) { 10.dp.toPx() }).toDp() }).height(62.dp)
                .drawBackdrop(tabBackdrop, shape = { RoundedCornerShape(31.dp) },
                    effects = { vibrancy(); blur(1.dp.toPx()); lens(22.dp.toPx(), 30.dp.toPx(), depthEffect = true) },
                    highlight = { Highlight.Default },
                    onDrawSurface = { drawRect(Color.White.copy(alpha = 0.16f)) })
        )
        Row(Modifier.fillMaxSize()) {
            labels.forEachIndexed { i, _ ->
                Box(Modifier.weight(1f).fillMaxHeight().clickable { onSelect(i) })
            }
        }
    }
}
