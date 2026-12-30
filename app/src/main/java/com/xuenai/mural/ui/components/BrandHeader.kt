package com.xuenai.mural.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.xuenai.mural.R

enum class BrandLockupStyle {
    Splash,
    LoginRegular,
    LoginCompact
}

@Composable
fun BrandLockup(
    style: BrandLockupStyle,
    modifier: Modifier = Modifier
) {
    when (style) {
        BrandLockupStyle.Splash -> {
            Column(
                modifier = modifier.semantics(mergeDescendants = true) {
                    contentDescription = "续绘 修复 品牌标识"
                },
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.ic_brand_lotus),
                    contentDescription = null,
                    modifier = Modifier.size(width = 96.dp, height = 75.dp)
                )
                Spacer(modifier = Modifier.height(16.dp))
                WordmarkWithSeal(
                    wordmarkHeight = 38.dp,
                    sealWidth = 14.5.dp,
                    sealHeight = 26.dp,
                    sealGap = 7.dp
                )
            }
        }

        BrandLockupStyle.LoginRegular -> {
            HorizontalBrandLockup(
                lotusWidth = 56.dp,
                lotusHeight = 44.dp,
                lotusGap = 11.dp,
                wordmarkHeight = 33.dp,
                sealWidth = 13.dp,
                sealHeight = 24.dp,
                sealGap = 5.dp,
                modifier = modifier
            )
        }

        BrandLockupStyle.LoginCompact -> {
            HorizontalBrandLockup(
                lotusWidth = 48.dp,
                lotusHeight = 37.5.dp,
                lotusGap = 9.dp,
                wordmarkHeight = 28.dp,
                sealWidth = 12.dp,
                sealHeight = 22.dp,
                sealGap = 4.dp,
                modifier = modifier
            )
        }
    }
}

@Composable
private fun HorizontalBrandLockup(
    lotusWidth: Dp,
    lotusHeight: Dp,
    lotusGap: Dp,
    wordmarkHeight: Dp,
    sealWidth: Dp,
    sealHeight: Dp,
    sealGap: Dp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = "续绘 修复"
        },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Image(
            painter = painterResource(R.drawable.ic_brand_lotus),
            contentDescription = null,
            modifier = Modifier.size(width = lotusWidth, height = lotusHeight)
        )
        Spacer(modifier = Modifier.width(lotusGap))
        WordmarkWithSeal(
            wordmarkHeight = wordmarkHeight,
            sealWidth = sealWidth,
            sealHeight = sealHeight,
            sealGap = sealGap
        )
    }
}

@Composable
private fun WordmarkWithSeal(
    wordmarkHeight: Dp,
    sealWidth: Dp,
    sealHeight: Dp,
    sealGap: Dp
) {
    // Wordmark aspect ratio from ic_brand_wordmark.xml (212.51 / 100)
    val wordmarkWidth = wordmarkHeight * 2.1251f
    Row(verticalAlignment = Alignment.CenterVertically) {
        Image(
            painter = painterResource(R.drawable.ic_brand_wordmark),
            contentDescription = null,
            modifier = Modifier.size(width = wordmarkWidth, height = wordmarkHeight)
        )
        Spacer(modifier = Modifier.width(sealGap))
        Image(
            painter = painterResource(R.drawable.ic_brand_seal),
            contentDescription = null,
            modifier = Modifier
                .size(width = sealWidth, height = sealHeight)
                .rotate(2f)
        )
    }
}
