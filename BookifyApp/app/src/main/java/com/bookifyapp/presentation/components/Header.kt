package com.bookifyapp.presentation.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.bookifyapp.R
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun Header(
    modifier: Modifier = Modifier,
    height: Dp = 280.dp,
    imageRes: Int = R.drawable.library,
    overlayAlpha: Float = 0.55f
) {
    val colors = MaterialTheme.colorScheme

    val headerShape = GenericShape { size, _ ->
        moveTo(0f, 0f)
        lineTo(size.width, 0f)
        lineTo(size.width, size.height * 0.75f)

        quadraticTo(
            size.width * 0.75f,
            size.height * 0.95f,
            size.width * 0.5f,
            size.height * 0.85f
        )

        quadraticTo(
            size.width * 0.25f,
            size.height * 0.75f,
            0f,
            size.height * 0.9f
        )

        close()
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(colors.background)
            .clip(headerShape)
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(colors.secondary.copy(alpha = overlayAlpha))
        )

    }
}
