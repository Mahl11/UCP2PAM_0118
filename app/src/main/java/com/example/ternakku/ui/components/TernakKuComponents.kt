package com.example.ternakku.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ternakku.R
import com.example.ternakku.ui.theme.EmeraldPrimary
import com.example.ternakku.ui.theme.ForestGreen
import com.example.ternakku.ui.theme.SkyBottomMint
import com.example.ternakku.ui.theme.SkyTopBlue

/**
 * Latar belakang bernuansa peternakan dengan ilustrasi bukit hijau dan kandang di bagian bawah.
 */
@Composable
fun FarmMeadowBackground(
    modifier: Modifier = Modifier,
    isLoginSky: Boolean = false,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val bgModifier = if (!isDark && isLoginSky) {
        Modifier.background(
            Brush.verticalGradient(
                colors = listOf(SkyTopBlue, SkyBottomMint, SkyBottomMint)
            )
        )
    } else {
        Modifier.background(MaterialTheme.colorScheme.background)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .then(bgModifier)
    ) {
        if (!isDark && isLoginSky) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val cloudColor = Color.White.copy(alpha = 0.65f)
                drawCircle(cloudColor, radius = size.width * 0.14f, center = Offset(size.width * 0.08f, size.height * 0.25f))
                drawCircle(cloudColor, radius = size.width * 0.10f, center = Offset(size.width * 0.16f, size.height * 0.26f))
                drawCircle(cloudColor, radius = size.width * 0.16f, center = Offset(size.width * 0.94f, size.height * 0.16f))
                drawCircle(cloudColor, radius = size.width * 0.11f, center = Offset(size.width * 0.85f, size.height * 0.17f))
                drawCircle(cloudColor, radius = size.width * 0.12f, center = Offset(size.width * 0.92f, size.height * 0.56f))
            }
        }

        Image(
            painter = painterResource(id = R.drawable.bg_farm_hills),
            contentDescription = null,
            contentScale = ContentScale.FillWidth,
            alignment = Alignment.BottomCenter,
            alpha = if (isDark) 0.28f else 0.96f,
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
        )

        content()
    }
}

/**
 * Header melengkung dengan aksen gelombang hijau khas TernakKU.
 */
@Composable
fun TernakKuHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    onNavigateBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    val headerShape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(headerShape),
        shape = headerShape,
        shadowElevation = 4.dp,
        color = Color.Transparent
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(ForestGreen, EmeraldPrimary)
                    )
                )
        ) {
            Canvas(modifier = Modifier.matchParentSize()) {
                val w = size.width
                val h = size.height
                val wave1 = Path().apply {
                    moveTo(w * 0.28f, h)
                    cubicTo(w * 0.45f, h * 0.35f, w * 0.72f, h * 0.78f, w, h * 0.12f)
                    lineTo(w, h)
                    close()
                }
                drawPath(wave1, color = Color.White.copy(alpha = 0.08f))

                val wave2 = Path().apply {
                    moveTo(w * 0.52f, 0f)
                    cubicTo(w * 0.65f, h * 0.55f, w * 0.85f, h * 0.25f, w, h * 0.85f)
                    lineTo(w, 0f)
                    close()
                }
                drawPath(wave2, color = Color.White.copy(alpha = 0.06f))
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 12.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (onNavigateBack != null) {
                        IconButton(onClick = onNavigateBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = stringResource(R.string.btn_kembali),
                                tint = Color.White
                            )
                        }
                    } else {
                        Spacer(modifier = Modifier.width(6.dp))
                    }

                    Column {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (!subtitle.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.88f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    content = actions
                )
            }
        }
    }
}
