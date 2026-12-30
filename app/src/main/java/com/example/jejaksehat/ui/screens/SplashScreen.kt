package com.example.jejaksehat.ui.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.jejaksehat.R
import com.example.jejaksehat.ui.theme.Emerald
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(ready: Boolean, onFinished: () -> Unit) {
    var started by remember { mutableStateOf(false) }

    // Splash berlatar hijau gelap: ikon status bar dibuat terang selama tampil,
    // lalu dikembalikan ke gelap saat masuk ke layar bercahaya terang.
    val view = LocalView.current
    DisposableEffect(Unit) {
        val window = view.context.findActivity()?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, view) }
        controller?.isAppearanceLightStatusBars = false
        controller?.isAppearanceLightNavigationBars = false
        onDispose {
            controller?.isAppearanceLightStatusBars = true
            controller?.isAppearanceLightNavigationBars = true
        }
    }

    LaunchedEffect(Unit) { started = true }
    LaunchedEffect(ready) {
        if (ready) {
            // Tunggu frame pertama benar-benar tampil agar animasi splash
            // selalu terlihat utuh, bahkan di perangkat yang lambat.
            withFrameNanos { }
            delay(900)
            onFinished()
        }
    }

    // Masuk dengan pegas halus (terasa seperti aplikasi profesional).
    val logoScale by animateFloatAsState(
        targetValue = if (started) 1f else 0.8f,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = Spring.StiffnessLow),
        label = "logoScale"
    )
    val contentAlpha by animateFloatAsState(
        targetValue = if (started) 1f else 0f,
        animationSpec = tween(450, delayMillis = 60),
        label = "contentAlpha"
    )

    // Gerakan mengambang lembut agar layar terasa hidup.
    val float = rememberInfiniteTransition(label = "float")
    val floatY by float.animateFloat(
        initialValue = 0f,
        targetValue = -8f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "floatY"
    )

    // Ring riak yang mengembang pelan dari tengah logo.
    val ripple = rememberInfiniteTransition(label = "ripple")
    val ripple1 by ripple.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ripple1"
    )
    val ripple2 by ripple.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
            initialStartOffset = StartOffset(1200)
        ),
        label = "ripple2"
    )

    Box(
        Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(Color(0xFF11A885), Emerald, Color(0xFF075E6A))
                )
            )
    ) {
        // Latar hijau lembut: glow sudut + ring tipis agar rapi dan tidak ramai.
        Box(
            Modifier
                .size(340.dp)
                .align(Alignment.TopEnd)
                .offset(x = 130.dp, y = (-150).dp)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.20f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        Box(
            Modifier
                .size(320.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-140).dp, y = 140.dp)
                .background(
                    Brush.radialGradient(
                        listOf(Color.White.copy(alpha = 0.14f), Color.Transparent)
                    ),
                    CircleShape
                )
        )
        Box(
            Modifier
                .size(230.dp)
                .align(Alignment.BottomEnd)
                .offset(x = 96.dp, y = 96.dp)
                .border(1.dp, Color.White.copy(alpha = 0.10f), CircleShape)
        )
        Box(
            Modifier
                .size(170.dp)
                .align(Alignment.TopStart)
                .offset(x = (-70).dp, y = (-64).dp)
                .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Logo dengan bundaran hijau berlapis + riak yang mengembang.
            Box(
                modifier = Modifier.size(240.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    Modifier
                        .size(236.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.09f), CircleShape)
                )
                Box(
                    Modifier
                        .size(200.dp)
                        .border(1.dp, Color.White.copy(alpha = 0.13f), CircleShape)
                )
                Box(
                    Modifier
                        .size(166.dp)
                        .border(1.2.dp, Color.White.copy(alpha = 0.17f), CircleShape)
                )
                // Cahaya lembut di belakang logo.
                Box(
                    Modifier
                        .size(176.dp)
                        .background(
                            Brush.radialGradient(
                                listOf(Color.White.copy(alpha = 0.26f), Color.Transparent)
                            ),
                            CircleShape
                        )
                )
                // Riak mengembang.
                Box(
                    Modifier
                        .size(166.dp)
                        .graphicsLayer {
                            val s = 0.74f + ripple1 * 0.42f
                            scaleX = s
                            scaleY = s
                            alpha = (1f - ripple1) * 0.42f
                        }
                        .border(1.5.dp, Color.White, CircleShape)
                )
                Box(
                    Modifier
                        .size(166.dp)
                        .graphicsLayer {
                            val s = 0.74f + ripple2 * 0.42f
                            scaleX = s
                            scaleY = s
                            alpha = (1f - ripple2) * 0.42f
                        }
                        .border(1.5.dp, Color.White, CircleShape)
                )
                // Cakram logo putih.
                Box(
                    Modifier
                        .size(124.dp)
                        .graphicsLayer {
                            scaleX = logoScale
                            scaleY = logoScale
                            translationY = floatY
                        }
                        .shadow(
                            elevation = 22.dp,
                            shape = CircleShape,
                            ambientColor = Color.Black.copy(alpha = 0.18f),
                            spotColor = Color.Black.copy(alpha = 0.22f)
                        )
                        .background(Color.White, CircleShape)
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(R.drawable.app_logo_mark),
                        contentDescription = "Logo JejakSehat",
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.graphicsLayer { alpha = contentAlpha }
            ) {
                Text(
                    "JejakSehat",
                    style = MaterialTheme.typography.headlineLarge,
                    color = Color.White,
                    fontWeight = FontWeight.ExtraBold,
                    letterSpacing = (-0.5).sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    "REKAM MEDIS KELUARGA",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.72f),
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 2.2.sp
                )
            }
        }
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
