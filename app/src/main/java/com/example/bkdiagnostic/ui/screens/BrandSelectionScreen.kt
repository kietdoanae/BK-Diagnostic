package com.example.bkdiagnostic.ui.screens

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.bkdiagnostic.ActivityLogger
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.TechHeader
import com.example.bkdiagnostic.ui.components.TechStatusChip
import com.example.bkdiagnostic.ui.components.hudCorners
import com.example.bkdiagnostic.ui.theme.LocalAppColors

data class CarBrand(
    val id: String,
    val name: String,
    @StringRes val originRes: Int,
    val primaryColor: Color,
    val secondaryColor: Color,
    @field:DrawableRes val logoRes: Int
)

/** Brand IDs đã hỗ trợ đầy đủ — các hãng khác hiện "Under Development" */
private val availableBrandIds: Set<String> = setOf("ford")

val carBrands = listOf(
    CarBrand("toyota",     "Toyota",     R.string.brand_origin_japan,       Color(0xFFCC0000), Color(0xFF8B0000), R.drawable.brand_toyota),
    CarBrand("honda",      "Honda",      R.string.brand_origin_japan,       Color(0xFFE40012), Color(0xFF9C0010), R.drawable.brand_honda),
    CarBrand("suzuki",     "Suzuki",     R.string.brand_origin_japan,       Color(0xFF1A5EA8), Color(0xFF0D3D6E), R.drawable.brand_suzuki),
    CarBrand("mazda",      "Mazda",      R.string.brand_origin_japan,       Color(0xFF910000), Color(0xFF5C0000), R.drawable.brand_mazda),
    CarBrand("hyundai",    "Hyundai",    R.string.brand_origin_south_korea, Color(0xFF002C5F), Color(0xFF004A9F), R.drawable.brand_hyundai),
    CarBrand("kia",        "KIA",        R.string.brand_origin_south_korea, Color(0xFF05141F), Color(0xFFBB162B), R.drawable.brand_kia),
    CarBrand("mitsubishi", "Mitsubishi", R.string.brand_origin_japan,       Color(0xFFE4002B), Color(0xFF9C001D), R.drawable.brand_mitsubishi),
    CarBrand("ford",       "Ford",       R.string.brand_origin_usa,         Color(0xFF003087), Color(0xFF0055C8), R.drawable.brand_ford),
)

/** Mã quốc gia 2 ký tự cho nhãn monospace trên thẻ. */
private fun countryCode(@StringRes originRes: Int): String = when (originRes) {
    R.string.brand_origin_japan       -> "JP"
    R.string.brand_origin_south_korea -> "KR"
    R.string.brand_origin_usa         -> "US"
    else                              -> "--"
}

@Composable
fun BrandSelectionScreen(
    onBrandSelected: (CarBrand) -> Unit,
    onBack: () -> Unit
) {
    var comingSoonBrand by remember { mutableStateOf<CarBrand?>(null) }
    val appColors = LocalAppColors.current

    // ── Coming Soon dialog ────────────────────────────────────────────────────
    comingSoonBrand?.let { brand ->
        AlertDialog(
            onDismissRequest = { comingSoonBrand = null },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            icon = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(brand.primaryColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = null,
                        tint = brand.primaryColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = brand.name,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Color(0xFF1A1A2E)
                )
            },
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFFFF3CD)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Construction,
                                contentDescription = null,
                                tint = Color(0xFF856404),
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = stringResource(R.string.label_under_development),
                                color = Color(0xFF856404),
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                    Text(
                        text = "${brand.name} ${stringResource(R.string.brand_coming_soon_message)}",
                        color = Color(0xFF6B6B80),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { comingSoonBrand = null },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = brand.primaryColor)
                ) {
                    Text(stringResource(R.string.btn_got_it), fontWeight = FontWeight.SemiBold)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(appColors.screenBackground)
    ) {
        // ─── Header ──────────────────────────────────────────────────────────
        val readyCount = carBrands.count { it.id in availableBrandIds }
        TechHeader(
            title = stringResource(R.string.brand_selection_title),
            subtitle = stringResource(R.string.brand_selection_subtitle),
            code = "STEP 1/2",
            onBack = onBack,
            trailing = {
                TechStatusChip(
                    label = stringResource(R.string.brand_selection_breadcrumb).uppercase(),
                    value = "${carBrands.size}"
                )
                TechStatusChip(
                    label = stringResource(R.string.dash_status_ready),
                    value = "$readyCount/${carBrands.size}",
                    led = TechColors.LedGreen
                )
                Spacer(Modifier.width(56.dp)) // chừa chỗ nút trợ năng nổi ở mép phải
            }
        )

        // ─── Brand grid (4×2, fills remaining screen) ────────────────────────
        val brandRows = remember { carBrands.chunked(4) }
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            brandRows.forEachIndexed { rowIndex, rowBrands ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    rowBrands.forEachIndexed { colIndex, brand ->
                        BrandCard(
                            brand = brand,
                            code = "B-%02d".format(rowIndex * 4 + colIndex + 1),
                            isAvailable = brand.id in availableBrandIds,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight(),
                            onClick = {
                                if (brand.id in availableBrandIds) {
                                    ActivityLogger.brandSelected(brand.name)
                                    onBrandSelected(brand)
                                } else {
                                    ActivityLogger.brandComingSoon(brand.name)
                                    comingSoonBrand = brand
                                }
                            }
                        )
                    }
                    // Fill empty slots if last row has < 4 items
                    repeat(4 - rowBrands.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun BrandCard(
    brand: CarBrand,
    code: String,
    isAvailable: Boolean = true,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current
    val tone = if (isAvailable) TechColors.Blue else TechColors.LockGrey
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Card(
        modifier = modifier
            .clickable(
                interactionSource = interaction,
                indication = ripple(),
                onClick = onClick
            )
            .hudCorners(if (pressed) TechColors.Cyan else tone),
        shape = RoundedCornerShape(6.dp),
        colors = CardDefaults.cardColors(containerColor = appColors.cardSurface),
        border = BorderStroke(1.dp, if (pressed) TechColors.Cyan else appColors.dividerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isAvailable) 3.dp else 0.dp)
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp)) {
            // ── Mã + đèn trạng thái ──────────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    code,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 17.sp,
                    color = tone
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(if (isAvailable) TechColors.LedGreen else TechColors.LockGrey)
                )
                Spacer(Modifier.width(7.dp))
                if (!isAvailable) {
                    Icon(Icons.Filled.Lock, null, tint = TechColors.LockGrey, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                }
                Text(
                    if (isAvailable) stringResource(R.string.dash_status_ready)
                    else stringResource(R.string.label_coming_soon).uppercase(),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = appColors.secondaryText
                )
            }

            // ── Logo ─────────────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = brand.logoRes,
                    contentDescription = "${brand.name} logo",
                    modifier = Modifier
                        .fillMaxSize(0.82f)
                        .then(if (!isAvailable) Modifier.alpha(0.70f) else Modifier),
                    contentScale = ContentScale.Fit,
                    colorFilter = com.example.bkdiagnostic.ui.theme.imageColorFilter()
                )
            }

            // ── Vạch phân cách màu thương hiệu ──────────────────────────────
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(appColors.dividerColor)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth(0.35f)
                        .fillMaxHeight()
                        .background(tone)
                )
            }
            Spacer(Modifier.height(10.dp))

            // ── Tên + xuất xứ + nút mũi tên ─────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = brand.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        lineHeight = 30.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isAvailable) appColors.primaryText else appColors.secondaryText
                    )
                    Text(
                        text = "${countryCode(brand.originRes)} · ${stringResource(brand.originRes)}",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = appColors.secondaryText
                    )
                }
                Spacer(Modifier.width(12.dp))
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(4.dp))
                        .then(
                            if (isAvailable) Modifier.background(tone)
                            else Modifier.border(1.5.dp, TechColors.LockGrey.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isAvailable) Icons.AutoMirrored.Filled.ArrowForward
                                      else Icons.Filled.Lock,
                        contentDescription = null,
                        tint = if (isAvailable) Color.White else TechColors.LockGrey,
                        modifier = Modifier.size(if (isAvailable) 30.dp else 24.dp)
                    )
                }
            }
        }
    }
}
