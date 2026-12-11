package com.example.bkdiagnostic.ui.screens

import android.annotation.SuppressLint
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.ImageLoader
import coil3.compose.AsyncImage
import coil3.svg.SvgDecoder
import com.example.bkdiagnostic.R
import com.example.bkdiagnostic.communication.UsbSerialManager
import com.example.bkdiagnostic.diagnostic.DiagnosticViewModel
import com.example.bkdiagnostic.protocol.DashboardCanConfig
import com.example.bkdiagnostic.ui.components.TechBackButton
import com.example.bkdiagnostic.ui.components.TechColors
import com.example.bkdiagnostic.ui.components.blueprintGrid
import com.example.bkdiagnostic.ui.components.keepColorsUnderInversion
import androidx.compose.foundation.BorderStroke
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// ── Constants ─────────────────────────────────────────────────────────────────

/** Native aspect ratio of drawable-nodpi/dashboard_cluster.png (2816 × 1536) */
private const val DASHBOARD_RATIO = 2816f / 1536f

/** Icon diameter as a fraction of the displayed image width */
private const val ICON_SIZE_FRAC = 0.019f

// ── Data model ────────────────────────────────────────────────────────────────

/**
 * One warning indicator overlaid on the cluster image.
 *
 * @param id       Unique key used for animation state.
 * @param label    Human-readable name shown in tooltips / logs.
 * @param asset    Filename inside   app/src/main/assets/warning_icons/.
 * @param color    SVG tint colour (matches real-world lamp colour).
 * @param xFrac    Icon centre X as a fraction of the displayed image width  (0 = left).
 * @param yFrac    Icon centre Y as a fraction of the displayed image height (0 = top).
 * @param canId    CAN arbitration ID  — loaded from assets/can_config/{brand}_{model}_dashboard.json
 * @param canData  8-byte CAN payload  — loaded from JSON config.
 * @param canDataOff  (optional) 8-byte OFF payload — loaded from JSON config.
 */
data class DashboardWarningIcon(
    val id: String,
    val label: String,
    val asset: String,
    val color: Color,
    val xFrac: Float,
    val yFrac: Float,
    val canId: Int = 0x000,
    val canData: ByteArray = ByteArray(8),
    val canDataOff: ByteArray? = null,
    val streamMode: String? = null,
    val streamIntervalMs: Long = 500L,
    val scale: Float = 1.0f
) {
    // ByteArray breaks default equals/hashCode — override to compare by id only
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as DashboardWarningIcon
        if (id != other.id) return false
        if (label != other.label) return false
        if (asset != other.asset) return false
        if (color != other.color) return false
        if (xFrac != other.xFrac) return false
        if (yFrac != other.yFrac) return false
        if (canId != other.canId) return false
        if (!canData.contentEquals(other.canData)) return false
        if (canDataOff != null) {
            if (other.canDataOff == null) return false
            if (!canDataOff.contentEquals(other.canDataOff)) return false
        } else if (other.canDataOff != null) return false
        if (streamMode != other.streamMode) return false
        if (streamIntervalMs != other.streamIntervalMs) return false
        if (scale != other.scale) return false
        return true
    }
    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + label.hashCode()
        result = 31 * result + asset.hashCode()
        result = 31 * result + color.hashCode()
        result = 31 * result + xFrac.hashCode()
        result = 31 * result + yFrac.hashCode()
        result = 31 * result + canId
        result = 31 * result + canData.contentHashCode()
        result = 31 * result + (canDataOff?.contentHashCode() ?: 0)
        result = 31 * result + (streamMode?.hashCode() ?: 0)
        result = 31 * result + streamIntervalMs.hashCode()
        result = 31 * result + scale.hashCode()
        return result
    }
}

// ── Icon catalogue ────────────────────────────────────────────────────────────
//
// 4 zones based on annotated dashboard_cluster.png (2816 × 1536 px):
//
//   🔴 RED    │ top-LEFT  bezel │ Đèn chiếu sáng   │ x:0.11–0.46  y:0.09–0.26
//   🔵 BLUE   │ top-RIGHT bezel │ An toàn           │ x:0.47–0.93  y:0.08–0.26
//   🟡 YELLOW │ bottom-LEFT oval│ Động cơ / Túi khí │ x:0.07–0.34  y:0.60–0.74
//   🟢 GREEN  │ bottom-RIGHT oval│ Hệ thống hỗ trợ  │ x:0.63–0.93  y:0.60–0.74
//
// xFrac / yFrac = icon CENTRE as fraction of displayed image (0,0 = top-left).
// Fine-tune on device by adjusting only these two values per icon.
//
// Colour key (SVG tint):
//   0xFFE53935 Red   — critical  (airbag, oil, brake, battery, overheat…)
//   0xFFFFA726 Amber — caution   (ABS, check-engine, stability, tyre, fuel…)
//   0xFF42A5F5 Blue  — info      (high-beam)
//   0xFF66BB6A Green — info      (lamp on / cos)

private val WARNING_ICONS: List<DashboardWarningIcon> = listOf(

    // ════════════════════════════════════════════════════════════════════════
    // 🔴 RED — Đèn chiếu sáng  (top-LEFT bezel)
    // Row y=0.29 | x: 0.28, 0.32  (spacing 0.04)
    // Add fog light here when SVG is ready: xFrac=0.24f, yFrac=0.29f
    // ════════════════════════════════════════════════════════════════════════
    DashboardWarningIcon(
        id = "high_beam", label = "Đèn pha (High Beam)",
        asset = "HighBeamLight-01.svg", color = Color(0xFF42A5F5),
        xFrac = 0.50f, yFrac = 0.58f,
        scale = 1.3f
    ),
    DashboardWarningIcon(
        id = "LampOnLight", label = "Đèn ban ngày",
        asset = "LampOnLight-01.svg", color = Color(0xFF66BB6A),
        xFrac = 0.17f, yFrac = 0.72f,
        scale = 1.6f
    ),
    DashboardWarningIcon(
        id = "FogLamp_warning", label = "Đèn sương mù trước",
        asset = "FogLamp.svg", color = Color(0xFF66BB6A),
        xFrac = 0.21f, yFrac = 0.73f,
        scale = 1.7f
    ),
    DashboardWarningIcon(
        id = "RearFogLamp_warning", label = "Đèn sương mù sau",
        asset = "FogLamp_rear.svg", color = Color(0xFFFFA726),
        xFrac = 0.24f, yFrac = 0.72f,
        scale = 2.2f
    ),
    DashboardWarningIcon(
        id = "left_turn", label = "Đèn xi nhan trái",
        asset = "LeftTurn.svg", color = Color(0xFF66BB6A),
        xFrac = 0.46f, yFrac = 0.58f,
        scale = 1.3f
    ),
    DashboardWarningIcon(
        id = "right_turn", label = "Đèn xi nhan phải",
        asset = "RightTurn.svg", color = Color(0xFF66BB6A),
        xFrac = 0.54f, yFrac = 0.58f,
        scale = 1.3f
    ),
    DashboardWarningIcon(
        id = "hazard", label = "Đèn cảnh báo nguy hiểm",
        asset = "Hazard.svg", color = Color(0xFF66BB6A),
        xFrac = 0.12f, yFrac = 0.72f,
        scale = 1.6f
    ),
    DashboardWarningIcon(
        id = "wakeup_taplo", label = "Bật tắt taplo",
        asset = "ONOFF.svg", color = Color(0xFF66BB6A),
        xFrac = 0.16f, yFrac = 0.29f,
        scale = 2.2f
    ),

    // ════════════════════════════════════════════════════════════════════════
    // 🔵 BLUE — An toàn  (top-RIGHT bezel)
    // Row y=0.29 | x: 0.56, 0.68, 0.72
    // ════════════════════════════════════════════════════════════════════════
    DashboardWarningIcon(
        id = "TirePressure_warning", label = "Áp suất lốp (TPMS)",
        asset = "TireLowPressure-01.svg", color = Color(0xFFFFA726),
        xFrac = 0.30f, yFrac = 0.29f,
        scale = 1.3f
    ),

    // DashboardWarningIcon(
       // id = "battery", label = "Ắc quy / Alternator",
       // asset = "Battery-01.svg", color = Color(0xFFE53935),
       // xFrac = 0.72f, yFrac = 0.29f,
       // scale = 1.2f
    //),

    DashboardWarningIcon(
        id = "ESP_warning", label = "Đèn báo ESP",
        asset = "ESP.svg", color = Color(0xFFE53935),
        xFrac = 0.76f, yFrac = 0.29f,
        scale = 1.8f
    ),

    // ════════════════════════════════════════════════════════════════════════
    // 🟡 YELLOW — Động cơ & Túi khí  (bottom-LEFT oval)
    // Row y=0.72 | x: 0.17, 0.21, 0.25, 0.29  (spacing 0.04)
    // ════════════════════════════════════════════════════════════════════════
    DashboardWarningIcon(
        id = "MIL_warning", label = "Check Engine",
        asset = "Engine-01.svg", color = Color(0xFFFFA726),
        xFrac = 0.26f, yFrac = 0.29f,
        scale = 1.4f
    ),
    DashboardWarningIcon(
        id = "Airbag_warning", label = "Túi khí (Airbag)",
        asset = "AirBag-01.svg", color = Color(0xFFE53935),
        xFrac = 0.75f, yFrac = 0.72f,
        scale = 1.2f
    ),
    DashboardWarningIcon(
        id = "seat_belt", label = "Dây an toàn (Seatbelt)",
        asset = "SeatBelt-01.svg", color = Color(0xFFE53935),
        xFrac = 0.79f, yFrac = 0.72f,
        scale = 1.3f
    ),

    // DashboardWarningIcon(
       // id = "overheat", label = "Quá nhiệt động cơ",
       // asset = "EngineOverheat-01.svg", color = Color(0xFFE53935),
       // xFrac = 0.22f, yFrac = 0.29f,
       // scale = 1.3f
    // ),

    // ════════════════════════════════════════════════════════════════════════
    // 🟢 GREEN — Hệ thống hỗ trợ  (bottom-RIGHT oval)
    // Row y=0.71 | x: 0.71, 0.75, 0.79, 0.83, 0.87  (spacing 0.04)
    // Add 4x4 / HDC / Diff-lock here when SVG is ready
    // ════════════════════════════════════════════════════════════════════════
    DashboardWarningIcon(
        id = "ABS_warning", label = "ABS",
        asset = "ABS-01.svg", color = Color(0xFFFFA726),
        xFrac = 0.29f, yFrac = 0.72f,
        scale = 1.6f
    ),
    DashboardWarningIcon(
        id = "ParkingBrake_warning", label = "Cảnh báo phanh",
        asset = "BrakeWarning-01.svg", color = Color(0xFFE53935),
        xFrac = 0.70f, yFrac = 0.72f,
        scale = 1.5f
    ),
    DashboardWarningIcon(
        id = "Traction_warning", label = "Cảnh báo chống trơn trượt",
        asset = "StabilityandTractionControl-01.svg", color = Color(0xFFFFA726),
        xFrac = 0.68f, yFrac = 0.29f,
        scale = 1.2f
    ),

    // DashboardWarningIcon(
       // id = "oil", label = "Áp suất dầu",
       // asset = "OilPressureWarning-01.svg", color = Color(0xFFE53935),
       // xFrac = 0.82f, yFrac = 0.71f,
       // scale = 1.6f,
   // ),
    // DashboardWarningIcon(
       // id = "fuel", label = "Mức nhiên liệu",
       // asset = "Fuel-01.svg", color = Color(0xFFFFA726),
       // xFrac = 0.86f, yFrac = 0.71f,
    // ),
)

/** Thông báo cluster điều khiển bằng nút chữ (chưa có SVG): iconId trong JSON → nhãn. */
private val MESSAGE_CHIPS: List<Pair<String, String>> = listOf(
    "door_driver"    to "Cửa tài",
    "door_passenger" to "Cửa phụ",
    "door_rear_l"    to "Cửa sau trái",
    "door_rear_r"    to "Cửa sau phải",
    "hill_descent"   to "Hill descent",
)

// ── Screen ────────────────────────────────────────────────────────────────────

@SuppressLint("UnusedBoxWithConstraintsScope")
@Composable
fun ActiveTestScreen(
    viewModel: DiagnosticViewModel,
    brandId: String = "ford",
    modelId: String = "ranger",
    onBack: () -> Unit,
) {
    val connectionState by viewModel.connectionState.collectAsStateWithLifecycle()
    val isConnected = connectionState is UsbSerialManager.ConnectionState.Connected
    val message     by viewModel.message.collectAsStateWithLifecycle()

    val snackbarHost = remember { SnackbarHostState() }
    val scope        = rememberCoroutineScope()
    val context      = LocalContext.current

    // ── Load CAN config từ JSON, merge với icon layout + gauge config ──
    val dashboardConfig = remember(brandId, modelId) {
        DashboardCanConfig.loadFull(context, brandId, modelId)
    }
    val icons = remember(dashboardConfig) {
        WARNING_ICONS.map { icon ->
            val entry = dashboardConfig.icons[icon.id]
            if (entry != null) {
                icon.copy(
                    canId            = entry.canId,
                    canData          = entry.canData,
                    canDataOff       = entry.canDataOff,
                    streamMode       = entry.streamMode,
                    streamIntervalMs = entry.streamIntervalMs,
                )
            } else icon
        }
    }
    // Thông báo trên cluster chưa có icon SVG (cửa, hill descent) → nút chữ ở đáy màn hình.
    // Dữ liệu CAN lấy từ JSON icons; nhiều cửa bật cùng lúc được gộp thành 1 frame 0x3B3.
    val messageChips = remember(dashboardConfig) {
        MESSAGE_CHIPS.mapNotNull { (id, label) ->
            dashboardConfig.icons[id]?.let { e ->
                DashboardWarningIcon(
                    id = id, label = label, asset = "", color = Color(0xFFFFA726),
                    xFrac = 0f, yFrac = 0f,
                    canId = e.canId, canData = e.canData, canDataOff = e.canDataOff,
                    streamMode = e.streamMode, streamIntervalMs = e.streamIntervalMs,
                )
            }
        }
    }
    val gaugeConfig = dashboardConfig.gauges

    // ── Gauge panel state ──────────────────────────────────────────────
    var gaugePanelOpen by remember { mutableStateOf(false) }
    val gaugeStreamActive by viewModel.gaugeStreamActive.collectAsStateWithLifecycle()
    val gaugeRpmValue by viewModel.gaugeRpm.collectAsStateWithLifecycle()
    val gaugeSpeedValue by viewModel.gaugeSpeed.collectAsStateWithLifecycle()
    val gaugeCoolantValue by viewModel.gaugeCoolant.collectAsStateWithLifecycle()
    val gaugeFrameCount by viewModel.gaugeFrameCount.collectAsStateWithLifecycle()

    // ImageLoader with SVG decoder — one instance per screen session
    val svgLoader = remember(context) {
        ImageLoader.Builder(context)
            .components { add(SvgDecoder.Factory()) }
            .build()
    }

    // One shared InfiniteTransition drives all blinking icons simultaneously
    val blinkTransition = rememberInfiniteTransition(label = "warning_blink")
    val blinkBrightness by blinkTransition.animateFloat(
        initialValue   = 1.00f,
        targetValue    = 0.05f,
        animationSpec  = infiniteRepeatable(
            animation  = tween(durationMillis = 180, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "blink_brightness",
    )

    LaunchedEffect(message) {
        message?.let {
            snackbarHost.showSnackbar(it)
            viewModel.clearMessage()
        }
    }

    val activeIcons by viewModel.activeIcons.collectAsStateWithLifecycle()

    // ── Cluster wake-up: gửi chuỗi frame trong dashboardConfig.wakeUpSequence
    //    mỗi khi USB chuyển từ disconnected → connected. Frame list được nạp
    //    từ JSON nên có thể bổ sung thêm (vd: đèn nền kim) mà không cần build.
    //    Fallback an toàn nếu JSON rỗng: chỉ gửi frame Wake-Up cluster mặc định.
    val wakeUpSequence = remember(dashboardConfig) {
        if (dashboardConfig.wakeUpSequence.isEmpty) {
            DashboardCanConfig.WakeUpSequence(
                frames = listOf(
                    DashboardCanConfig.WakeUpFrame(
                        canId = 0x3B3,
                        canData = byteArrayOf(
                            0x44.toByte(), 0x88.toByte(), 0xC0.toByte(), 0x0C.toByte(),
                            0xE6.toByte(), 0x00.toByte(), 0x03.toByte(), 0x3A.toByte()
                        ),
                        label = "Wake-up cluster (fallback)"
                    )
                ),
                intervalMs = 30L
            )
        } else dashboardConfig.wakeUpSequence
    }
    var hasWokenUp by rememberSaveable { mutableStateOf(false) }
    LaunchedEffect(isConnected) {
        if (isConnected && !hasWokenUp) {
            viewModel.wakeUpCluster(wakeUpSequence)
            hasWokenUp = true
        } else if (!isConnected) {
            // Mất kết nối → reset cờ để lần connect kế tiếp lại đánh thức.
            hasWokenUp = false
        }
    }

    Scaffold(
        modifier       = Modifier.keepColorsUnderInversion(),
        snackbarHost   = { SnackbarHost(snackbarHost) },
        containerColor = Color.Black,
    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
        ) {

            // ── Dashboard image + icon overlay ───────────────────────────
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                // maxWidth / maxHeight are in Dp — use .value for arithmetic
                val bw = maxWidth.value
                val bh = maxHeight.value
                // Compute the actual rendered size under ContentScale.Fit
                val imgW: Float
                val imgH: Float
                if (bw / bh > DASHBOARD_RATIO) {
                    imgH = bh; imgW = bh * DASHBOARD_RATIO
                } else {
                    imgW = bw; imgH = bw / DASHBOARD_RATIO
                }
                // Offset of the image's top-left corner inside the Box (in dp)
                val imgX = (bw - imgW) / 2f
                val imgY = (bh - imgH) / 2f
                val iconSz = (imgW * ICON_SIZE_FRAC).dp

                // Cluster background
                Image(
                    painter            = painterResource(id = R.drawable.dashboard_cluster),
                    contentDescription = null,
                    modifier           = Modifier.fillMaxSize(),
                    contentScale       = ContentScale.Fit,
                )

                // P R N D S hitbox
                val gearCenterXFrac = 0.50f
                val gearCenterYFrac = 0.71f
                val gearWidthFrac = 0.16f
                val gearHeightFrac = 0.05f
                val gearCx = (imgX + gearCenterXFrac * imgW).dp
                val gearCy = (imgY + gearCenterYFrac * imgH).dp
                val gearW = (gearWidthFrac * imgW).dp
                val gearH = (gearHeightFrac * imgH).dp
                Box(
                    modifier = Modifier
                        .offset(
                            x = gearCx - gearW / 2,
                            y = gearCy - gearH / 2
                        )
                        .size(width = gearW, height = gearH)
                        // .background(Color.Blue.copy(alpha = 0.3f))
                        .pointerInput(isConnected) {
                            detectTapGestures { tapOffset ->
                                val sectionWidth = size.width / 5f
                                val gearIndex = (tapOffset.x / sectionWidth).toInt().coerceIn(0, 4)
                                val gears = listOf("P", "R", "N", "D", "S")
                                val selectedGear = gears[gearIndex]
                                viewModel.sendGearCommand(selectedGear)
                            }
                        }
                )

                // Navigation hitbox
                val upArrowXFrac = 0.090f
                val upArrowYFrac = 0.435f
                val downArrowXFrac = 0.090f
                val downArrowYFrac = 0.575f
                val leftArrowXFrac = 0.090f
                val leftArrowYFrac = 0.510f
                val rightArrowXFrac = 0.295f
                val rightArrowYFrac = 0.510f
                val arrowSizeFrac = 0.03f
                val okBtnXFrac = 0.185f
                val okBtnYFrac = 0.475f
                val arrowSz = (arrowSizeFrac * imgW).dp
                data class ArrowBtn(val x: Float, val y: Float, val cmd: String, val scale: Float = 1f)
                val arrowButtons = listOf(
                    ArrowBtn(upArrowXFrac, upArrowYFrac, "UP"),
                    ArrowBtn(downArrowXFrac, downArrowYFrac, "DOWN"),
                    ArrowBtn(leftArrowXFrac, leftArrowYFrac, "LEFT"),
                    ArrowBtn(rightArrowXFrac, rightArrowYFrac, "RIGHT"),
                    ArrowBtn(okBtnXFrac, okBtnYFrac, "OK", scale = 2.0f)
                )
                arrowButtons.forEach { btn ->
                    val cx = (imgX + btn.x * imgW).dp
                    val cy = (imgY + btn.y * imgH).dp
                    val currentSz = arrowSz * btn.scale
                    Box(
                        modifier = Modifier
                            .offset(
                                x = cx - arrowSz / 2,
                                y = cy - arrowSz / 2
                            )
                            .size(currentSz)
                            // .background(Color.Cyan.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                            .clickable(enabled = isConnected) {
                                viewModel.sendNavCommand(btn.cmd)
                            }
                    )
                }

                // Warning icons (merged with CAN config from JSON)
                icons.forEach { icon ->
                    val firing = activeIcons.contains(icon.id)
                    val hasCanConfig = icon.canId != 0
                    // Icon thuộc loại streaming (vd: hazard) — bấm để TOGGLE start/stop
                    val isStreamMode = icon.streamMode == "blink_toggle" && icon.canDataOff != null
                    // Có icon khác đang stream → khóa các icon còn lại để tránh đè bus
                    val canTap = isConnected && hasCanConfig

                    // When firing: blink between full-bright and near-black (real lamp-test feel)
                    // When idle + configured: 65% so the dashboard art stays readable
                    // When idle + NOT configured (canId=0x000): 15% — clearly unconfigured
                    // When offline: 25% — clearly inactive
                    val displayAlpha = when {
                        firing && isStreamMode -> blinkBrightness
                        firing                 -> 1.0f
                        !isConnected     -> 0.25f
                        !hasCanConfig    -> 0.15f
                        else             -> 0.65f
                    }
                    // Glow radius pulses with the blink brightness
                    val glowAlpha = when {
                        firing && isStreamMode -> blinkBrightness * 0.55f
                        firing                 -> 0.55f
                        else                   -> 0f
                    }

                    // Centre position of this icon on screen (dp)
                    val cx = (imgX + icon.xFrac * imgW).dp
                    val cy = (imgY + icon.yFrac * imgH).dp
                    val scaledIconSz = iconSz * icon.scale
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .offset(x = cx - iconSz / 2,
                                    y = cy - iconSz / 2)
                            .size(scaledIconSz)
                            .background(
                                brush = Brush.radialGradient(
                                    colors = listOf(
                                        icon.color.copy(alpha = glowAlpha),
                                        Color.Transparent,
                                    ),
                                ),
                                shape = CircleShape,
                            )
                            .alpha(displayAlpha)
                            .clickable(enabled = canTap || !hasCanConfig) {
                                if (!hasCanConfig) {
                                    scope.launch {
                                        snackbarHost.showSnackbar(
                                            "${icon.label}: chưa có dữ liệu CAN — bổ sung trong ford_ranger_dashboard.json"
                                        )
                                    }
                                    return@clickable
                                }
                                viewModel.toggleIconState(
                                    iconId = icon.id,
                                    canId = icon.canId,
                                    onData = icon.canData,
                                    offData = icon.canDataOff,
                                    streamMode = icon.streamMode,
                                    streamIntervalMs = icon.streamIntervalMs
                                )
                            }
                    ) {
                        AsyncImage(
                            model              = "file:///android_asset/warning_icons/${icon.asset}",
                            contentDescription = icon.label,
                            imageLoader        = svgLoader,
                            modifier           = Modifier.fillMaxSize(),
                            colorFilter        = ColorFilter.tint(icon.color, BlendMode.SrcIn),
                        )
                    }
                }
            }

            // ── HUD — thanh trên kiểu máy chẩn đoán ─────────────────────
            Row(
                modifier          = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                TechBackButton(onBack = onBack, size = 56.dp)

                // Khối tiêu đề: mã module + tên + xe
                Row(
                    modifier = Modifier
                        .height(56.dp)
                        .background(Color(0xE60A1626), RoundedCornerShape(6.dp))
                        .border(1.dp, TechColors.Cyan.copy(alpha = 0.55f), RoundedCornerShape(6.dp))
                        .blueprintGrid(step = 14.dp, lineAlpha = 0.05f, underline = false)
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "D-02",
                        color = TechColors.Cyan,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        modifier = Modifier
                            .border(1.dp, TechColors.Cyan.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 7.dp, vertical = 1.dp)
                    )
                    Column {
                        Text(
                            text = "ACTIVE TEST",
                            color = Color.White,
                            fontWeight = FontWeight.Black,
                            fontSize = 20.sp,
                            letterSpacing = 2.sp
                        )
                        Text(
                            text = "${brandId.uppercase()} ${modelId.uppercase()} · IPC / BCM",
                            color = Color.White.copy(alpha = 0.65f),
                            fontFamily = FontFamily.Monospace,
                            fontSize = 13.sp,
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                // ── Nút GAUGE ────────────────────────────────────────────
                if (gaugeConfig.hasAny) {
                    val gaugeBorder = if (gaugePanelOpen) TechColors.Violet else Color.White.copy(alpha = 0.25f)
                    Row(
                        modifier = Modifier
                            .height(56.dp)
                            .background(
                                if (gaugePanelOpen) TechColors.Violet.copy(alpha = 0.85f) else Color(0xE60A1626),
                                RoundedCornerShape(6.dp)
                            )
                            .border(1.5.dp, gaugeBorder, RoundedCornerShape(6.dp))
                            .clickable { gaugePanelOpen = !gaugePanelOpen }
                            .padding(horizontal = 18.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Speed,
                            contentDescription = "Gauge Control",
                            tint = if (gaugeStreamActive) Color(0xFF4CAF50) else Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            "GAUGE",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Black,
                            fontFamily = FontFamily.Monospace,
                            letterSpacing = 2.sp
                        )
                        if (gaugeStreamActive) {
                            Box(Modifier.size(10.dp).background(Color(0xFF4CAF50), CircleShape))
                        }
                    }
                }

                // Trạng thái VCI
                val (dotColor, connLabel) = when (connectionState) {
                    is UsbSerialManager.ConnectionState.Connected ->
                        Color(0xFF4CAF50) to "ONLINE"
                    is UsbSerialManager.ConnectionState.Searching,
                    is UsbSerialManager.ConnectionState.AwaitingPermission ->
                        Color(0xFFFFA726) to "CONNECTING"
                    else ->
                        Color(0xFFEF5350) to "OFFLINE"
                }
                Row(
                    modifier = Modifier
                        .height(56.dp)
                        .background(Color(0xE60A1626), RoundedCornerShape(6.dp))
                        .border(1.5.dp, dotColor.copy(alpha = 0.7f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Box(Modifier.size(12.dp).background(dotColor, CircleShape))
                    Text("VCI", color = Color.White.copy(alpha = 0.6f), fontSize = 16.sp, fontFamily = FontFamily.Monospace)
                    Text(
                        connLabel,
                        color = dotColor,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Black,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
                Spacer(Modifier.width(44.dp)) // chừa chỗ nút trợ năng nổi
            }

            // ── Bottom hint — shown only when USB is disconnected & gauge panel closed ──
            if (!isConnected && !gaugePanelOpen) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 18.dp)
                        .background(Color(0xE60A1626), RoundedCornerShape(6.dp))
                        .border(1.dp, Color(0xFFEF5350).copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 22.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(Modifier.size(12.dp).background(Color(0xFFEF5350), CircleShape))
                    Text(
                        text     = "Kết nối USB để kích hoạt cảnh báo",
                        color    = Color.White.copy(alpha = 0.92f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // ── Nút thông báo cluster (cửa, hill descent) ────────────────
            if (messageChips.isNotEmpty() && !gaugePanelOpen) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = if (isConnected) 18.dp else 84.dp)
                        .background(Color(0xE60A1626), RoundedCornerShape(6.dp))
                        .border(1.dp, TechColors.Cyan.copy(alpha = 0.45f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text(
                        "MSG",
                        color = TechColors.Cyan,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        modifier = Modifier.padding(horizontal = 4.dp)
                    )
                    messageChips.forEach { chip ->
                        val on = activeIcons.contains(chip.id)
                        Text(
                            text = chip.label,
                            color = if (on) Color.Black else Color.White.copy(alpha = if (isConnected) 0.95f else 0.45f),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .background(
                                    if (on) chip.color else Color.White.copy(alpha = 0.08f),
                                    RoundedCornerShape(4.dp)
                                )
                                .border(
                                    1.dp,
                                    if (on) chip.color else Color.White.copy(alpha = 0.22f),
                                    RoundedCornerShape(4.dp)
                                )
                                .clickable(enabled = isConnected) {
                                    viewModel.toggleIconState(
                                        iconId = chip.id,
                                        canId = chip.canId,
                                        onData = chip.canData,
                                        offData = chip.canDataOff,
                                        streamMode = chip.streamMode,
                                        streamIntervalMs = chip.streamIntervalMs
                                    )
                                }
                                .padding(horizontal = 20.dp, vertical = 12.dp),
                        )
                    }
                }
            }

            // ── Gauge Control Panel (slides up from bottom) ──────────────
            AnimatedVisibility(
                visible = gaugePanelOpen,
                enter   = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit    = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth(),
            ) {
                GaugeControlPanel(
                    gaugeConfig     = gaugeConfig,
                    rpmValue        = gaugeRpmValue,
                    speedValue      = gaugeSpeedValue,
                    coolantValue    = gaugeCoolantValue,
                    isStreaming     = gaugeStreamActive,
                    isConnected     = isConnected,
                    frameCount      = gaugeFrameCount,
                    onRpmChange     = viewModel::updateGaugeRpm,
                    onSpeedChange   = viewModel::updateGaugeSpeed,
                    onCoolantChange = viewModel::updateGaugeCoolant,
                    onStartStream   = {
                        viewModel.startGaugeStream(
                            rpm        = gaugeConfig.rpm,
                            speed      = gaugeConfig.speed,
                            coolant    = gaugeConfig.coolant,
                            intervalMs = gaugeConfig.intervalMs,
                        )
                    },
                    onStopStream  = {
                        viewModel.stopGaugeStream(
                            rpmCanId     = gaugeConfig.rpm?.canId,
                            speedCanId   = gaugeConfig.speed?.canId,
                            coolantCanId = gaugeConfig.coolant?.canId,
                            coolantSafe  = gaugeConfig.coolant?.encode(60),
                        )
                    },
                    onClose       = { gaugePanelOpen = false },
                )
            }
        }
    }
}

// ════════════════════════════════════════════════════════════════════════
//  Gauge Control Panel — bottom sheet với RPM & Speed sliders
// ════════════════════════════════════════════════════════════════════════

@Composable
private fun GaugeControlPanel(
    gaugeConfig: DashboardCanConfig.GaugeConfig,
    rpmValue: Int,
    speedValue: Int,
    coolantValue: Int,
    isStreaming: Boolean,
    isConnected: Boolean,
    frameCount: Int,
    onRpmChange: (Int) -> Unit,
    onSpeedChange: (Int) -> Unit,
    onCoolantChange: (Int) -> Unit,
    onStartStream: () -> Unit,
    onStopStream: () -> Unit,
    onClose: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xF20B0F1E),
                        Color(0xFA0B0F1E),
                    )
                ),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            )
            .border(
                width = 1.5.dp,
                color = TechColors.Cyan.copy(alpha = 0.45f),
                shape = RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
            )
            .blueprintGrid(step = 24.dp, lineAlpha = 0.035f, underline = false)
            .padding(horizontal = 24.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {

        // ── Header: title + Start/Stop button + Close ────────────────────
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Filled.Tune,
                contentDescription = null,
                tint = Color(0xFFA78BFA),
                modifier = Modifier.size(28.dp),
            )
            Text(
                text = "GAUGE CONTROL",
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 22.sp,
                letterSpacing = 1.4.sp,
            )
            if (isStreaming) {
                Row(
                    modifier = Modifier
                        .background(Color(0xFF4CAF50).copy(alpha = 0.18f), RoundedCornerShape(6.dp))
                        .padding(horizontal = 7.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    Box(Modifier.size(6.dp).background(Color(0xFF4CAF50), CircleShape))
                    Text(
                        "STREAMING · $frameCount",
                        color = Color(0xFF66BB6A),
                        fontSize = 15.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp,
                    )
                }
            }
            Spacer(Modifier.weight(1f))

            // Start / Stop button
            val btnEnabled = isConnected
            val btnBg = when {
                !btnEnabled  -> Color.White.copy(alpha = 0.08f)
                isStreaming  -> Color(0xFFEF5350)
                else         -> Color(0xFF4CAF50)
            }
            val btnLabel = if (isStreaming) "STOP" else "START"
            val btnIcon  = if (isStreaming) Icons.Filled.Stop else Icons.Filled.PlayArrow
            Row(
                modifier = Modifier
                    .height(52.dp)
                    .background(btnBg, RoundedCornerShape(4.dp))
                    .clickable(enabled = btnEnabled) {
                        if (isStreaming) onStopStream() else onStartStream()
                    }
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = btnIcon,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
                Text(
                    text = btnLabel,
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 19.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.2.sp,
                )
            }

            // Close
            IconButton(
                onClick  = onClose,
                modifier = Modifier
                    .size(52.dp)
                    .background(Color.White.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(4.dp)),
            ) {
                Text("×", color = Color.White, fontSize = 30.sp, fontWeight = FontWeight.Bold)
            }
        }

        // ── Big digital display: RPM + Speed + Coolant ───────────────────
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            gaugeConfig.rpm?.let {
                DigitalGaugeDisplay(
                    value      = rpmValue,
                    unit       = "RPM",
                    accent     = Color(0xFFEF5350),
                    icon       = Icons.Filled.Speed,
                    modifier   = Modifier.weight(1f),
                )
            }
            gaugeConfig.speed?.let {
                DigitalGaugeDisplay(
                    value      = speedValue,
                    unit       = "km/h",
                    accent     = Color(0xFF42A5F5),
                    icon       = Icons.Filled.Bolt,
                    modifier   = Modifier.weight(1f),
                )
            }
            gaugeConfig.coolant?.let {
                DigitalGaugeDisplay(
                    value      = coolantValue,
                    unit       = "°C",
                    accent     = Color(0xFFFFA726),
                    icon       = Icons.Filled.Thermostat,
                    modifier   = Modifier.weight(1f),
                )
            }
        }

        // ── RPM slider ───────────────────────────────────────────────────
        gaugeConfig.rpm?.let { rpm ->
            GaugeSlider(
                label       = "RPM",
                value       = rpmValue,
                minValue    = 0,
                maxValue    = rpm.maxValue,
                unit        = "rpm",
                accent      = Color(0xFFEF5350),
                canIdHex    = "0x%03X".format(rpm.canId),
                onChange    = onRpmChange,
            )
        }

        // ── Speed slider ─────────────────────────────────────────────────
        gaugeConfig.speed?.let { spd ->
            GaugeSlider(
                label       = "SPEED",
                value       = speedValue,
                minValue    = 0,
                maxValue    = spd.maxValue,
                unit        = "km/h",
                accent      = Color(0xFF42A5F5),
                canIdHex    = "0x%03X".format(spd.canId),
                onChange    = onSpeedChange,
            )
        }

        // ── Coolant slider (60..120 °C; piecewise linear → byte 4) ───────
        gaugeConfig.coolant?.let { c ->
            GaugeSlider(
                label       = "COOLANT",
                value       = coolantValue,
                minValue    = c.minValue,
                maxValue    = c.maxValue,
                unit        = "°C",
                accent      = Color(0xFFFFA726),
                canIdHex    = "0x%03X".format(c.canId),
                onChange    = onCoolantChange,
            )
        }

        if (!isConnected) {
            Text(
                text = "⚠  Kết nối USB để bắt đầu stream",
                color = Color(0xFFFFA726),
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
        }
    }
}

@Composable
private fun DigitalGaugeDisplay(
    value: Int,
    unit: String,
    accent: Color,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        accent.copy(alpha = 0.18f),
                        accent.copy(alpha = 0.05f),
                    )
                ),
                shape = RoundedCornerShape(4.dp),
            )
            .border(
                width = 1.5.dp,
                color = accent.copy(alpha = 0.55f),
                shape = RoundedCornerShape(4.dp),
            )
            .padding(horizontal = 18.dp, vertical = 10.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = accent,
                modifier = Modifier.size(40.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "%,d".format(value),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 42.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.sp,
                )
                Text(
                    text = unit,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    fontFamily = FontFamily.Monospace,
                    letterSpacing = 1.5.sp,
                )
            }
        }
    }
}

@Composable
private fun GaugeSlider(
    label: String,
    value: Int,
    maxValue: Int,
    unit: String,
    accent: Color,
    canIdHex: String,
    onChange: (Int) -> Unit,
    minValue: Int = 0,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                color = Color.White,
                fontWeight = FontWeight.Black,
                fontSize = 17.sp,
                fontFamily = FontFamily.Monospace,
                letterSpacing = 1.4.sp,
            )
            Spacer(Modifier.width(12.dp))
            Text(
                text = "CAN $canIdHex",
                color = TechColors.Cyan.copy(alpha = 0.75f),
                fontSize = 15.sp,
                fontFamily = FontFamily.Monospace,
            )
            Spacer(Modifier.weight(1f))
            // Inline value bubble
            Row(
                modifier = Modifier
                    .background(accent.copy(alpha = 0.22f), RoundedCornerShape(4.dp))
                    .border(1.dp, accent.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                    .padding(horizontal = 12.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "%,d".format(value),
                    color = Color.White,
                    fontWeight = FontWeight.Black,
                    fontSize = 20.sp,
                    fontFamily = FontFamily.Monospace,
                )
                Text(
                    text = unit,
                    color = accent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                )
            }
        }

        Slider(
            value = value.toFloat(),
            onValueChange = { onChange(it.toInt()) },
            valueRange = minValue.toFloat()..maxValue.toFloat(),
            colors = SliderDefaults.colors(
                thumbColor       = accent,
                activeTrackColor = accent,
                inactiveTrackColor = Color.White.copy(alpha = 0.15f),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp),
        )

        // Min / Max scale labels
        Row(modifier = Modifier.fillMaxWidth()) {
            Text(
                text  = "%,d".format(minValue),
                color = Color.White.copy(alpha = 0.50f),
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
            )
            Spacer(Modifier.weight(1f))
            Text(
                text  = "%,d".format(maxValue),
                color = Color.White.copy(alpha = 0.50f),
                fontSize = 13.sp,
                fontFamily = FontFamily.Monospace,
            )
        }
    }
}
