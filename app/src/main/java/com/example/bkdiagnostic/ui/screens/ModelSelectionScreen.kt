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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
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

data class CarModel(
    val id: String,
    val name: String,
    @StringRes val categoryRes: Int,
    val years: String,
    @field:DrawableRes val imageRes: Int
)

// ── Ford model list ──────────────────────────────────────────────────────────
val fordModels = listOf(
    CarModel("ranger",        "Ford Ranger",       R.string.model_category_pickup,       "2022 – 2024", R.drawable.ford_ranger),
    CarModel("ranger_raptor", "Ranger Raptor",     R.string.model_category_pickup,       "2022 – 2024", R.drawable.ford_ranger_raptor),
    CarModel("everest",       "Ford Everest",      R.string.model_category_suv_7seat,    "2022 – 2024", R.drawable.ford_everest),
    CarModel("territory",     "Ford Territory",    R.string.model_category_suv_5seat,    "2021 – 2024", R.drawable.ford_territory),
    CarModel("transit",       "Ford Transit",      R.string.model_category_minivan,      "2022 – 2024", R.drawable.ford_transit),
    CarModel("bronco",        "Ford Bronco",       R.string.model_category_suv,          "2021 – 2024", R.drawable.ford_bronco),
    CarModel("mustang",       "Ford Mustang",      R.string.model_category_coupe,        "2022 – 2024", R.drawable.ford_mustang),
    CarModel("explorer",      "Ford Explorer",     R.string.model_category_suv_7seat,    "2022 – 2024", R.drawable.ford_explorer),
    CarModel("escape",        "Ford Escape",       R.string.model_category_crossover,    "2022 – 2024", R.drawable.ford_escape),
    CarModel("ecosport",      "Ford EcoSport",     R.string.model_category_crossover,    "2020 – 2023", R.drawable.ford_ecosport),
    CarModel("f150",          "Ford F-150",        R.string.model_category_pickup,       "2022 – 2024", R.drawable.ford_f150),
    CarModel("mach_e",        "Mustang Mach-E",    R.string.model_category_electric_suv, "2022 – 2024", R.drawable.ford_mach_e),
)

private val brandModels: Map<String, List<CarModel>> = mapOf(
    "ford" to fordModels
)

/** Model IDs đã hỗ trợ đầy đủ — các model khác sẽ hiện dialog "Under Development" */
private val availableModelIds: Set<String> = setOf("ranger")

@Composable
fun ModelSelectionScreen(
    brandId: String,
    onModelSelected: (CarModel) -> Unit,
    onBack: () -> Unit
) {
    val brand = remember(brandId) { carBrands.find { it.id == brandId } }
    val models = remember(brandId) { brandModels[brandId] ?: emptyList() }

    var comingSoonModel by remember { mutableStateOf<CarModel?>(null) }
    val brandColor = brand?.primaryColor ?: Color(0xFF003087)
    val appColors = LocalAppColors.current

    // ── Coming Soon dialog ────────────────────────────────────────────────────
    comingSoonModel?.let { model ->
        AlertDialog(
            onDismissRequest = { comingSoonModel = null },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White,
            icon = {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(brandColor.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Build,
                        contentDescription = null,
                        tint = brandColor,
                        modifier = Modifier.size(28.dp)
                    )
                }
            },
            title = {
                Text(
                    text = model.name,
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
                        text = "${model.name} ${stringResource(R.string.model_coming_soon_message)}",
                        color = Color(0xFF6B6B80),
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = { comingSoonModel = null },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = brandColor)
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
        val readyCount = models.count { it.id in availableModelIds }
        TechHeader(
            title = stringResource(R.string.model_selection_title),
            subtitle = stringResource(R.string.model_selection_subtitle),
            code = "STEP 2/2",
            onBack = onBack,
            trailing = {
                TechStatusChip(
                    label = "${brand?.name ?: brandId} ›",
                    value = stringResource(R.string.model_selection_breadcrumb)
                )
                TechStatusChip(
                    label = stringResource(R.string.dash_status_ready),
                    value = "$readyCount/${models.size}",
                    led = TechColors.LedGreen
                )
                Spacer(Modifier.width(56.dp)) // chừa chỗ nút trợ năng nổi ở mép phải
            }
        )

        // ─── Model grid (LazyVerticalGrid 4 cols) ────────────────────────────
        LazyVerticalGrid(
            columns = GridCells.Fixed(4),
            modifier = Modifier.fillMaxSize(),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
            contentPadding = PaddingValues(20.dp)
        ) {
            itemsIndexed(models) { index, model ->
                val categoryLabel = stringResource(model.categoryRes)
                ModelCard(
                    model = model,
                    code = "M-%02d".format(index + 1),
                    categoryLabel = categoryLabel,
                    isAvailable = model.id in availableModelIds,
                    onClick = {
                        if (model.id in availableModelIds) {
                            ActivityLogger.modelSelected(
                                brandName = brand?.name ?: brandId,
                                modelName = model.name,
                                category = categoryLabel,
                                years = model.years
                            )
                            onModelSelected(model)
                        } else {
                            comingSoonModel = model
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun ModelCard(
    model: CarModel,
    code: String,
    categoryLabel: String,
    isAvailable: Boolean = true,
    onClick: () -> Unit
) {
    val appColors = LocalAppColors.current
    val tone = if (isAvailable) TechColors.Blue else TechColors.LockGrey
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()

    Card(
        modifier = Modifier
            .fillMaxWidth()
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
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp)) {
            // ── Mã + năm + đèn trạng thái ────────────────────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    code,
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = tone
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    model.years.replace(" ", ""),
                    fontFamily = FontFamily.Monospace,
                    fontSize = 15.sp,
                    maxLines = 1,
                    color = appColors.secondaryText
                )
                Spacer(Modifier.weight(1f))
                Box(
                    Modifier
                        .size(11.dp)
                        .clip(CircleShape)
                        .background(if (isAvailable) TechColors.LedGreen else TechColors.LockGrey)
                )
                if (!isAvailable) {
                    Spacer(Modifier.width(6.dp))
                    Icon(Icons.Filled.Lock, null, tint = TechColors.LockGrey, modifier = Modifier.size(16.dp))
                }
            }

            // ── Ảnh xe (16:9) ────────────────────────────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .padding(vertical = 6.dp),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = model.imageRes,
                    contentDescription = model.name,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(if (!isAvailable) Modifier.alpha(0.70f) else Modifier),
                    contentScale = ContentScale.Fit,
                    colorFilter = com.example.bkdiagnostic.ui.theme.imageColorFilter()
                )
            }

            // ── Vạch phân cách ──────────────────────────────────────────────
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

            // ── Tên + loại xe/trạng thái + nút mũi tên ─────────────────────
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        text = model.name,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        lineHeight = 26.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isAvailable) appColors.primaryText else appColors.secondaryText
                    )
                    Text(
                        text = categoryLabel,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = appColors.secondaryText
                    )
                    Text(
                        text = if (isAvailable) stringResource(R.string.dash_status_ready)
                               else stringResource(R.string.label_coming_soon).uppercase(),
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isAvailable) TechColors.LedGreen else TechColors.LockGrey
                    )
                }
                Spacer(Modifier.width(10.dp))
                Box(
                    modifier = Modifier
                        .size(52.dp)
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
