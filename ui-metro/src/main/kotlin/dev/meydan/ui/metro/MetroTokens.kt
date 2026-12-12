package dev.meydan.ui.metro

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * The only file that holds a number.
 *
 * Geometry is written at the 480 dp reference width. [MetroMetrics] multiplies
 * each value by `s = screenWidthDp / 480` at draw time. Motion values are
 * milliseconds and factors at 1x, so they never scale.
 */
object MetroTokens {

    const val referenceWidthDp = 480f

    // ---------------------------------------------------------------- type ramp
    // 120 / 60 / 40 / 30 / 20 / 15. No other size is allowed.
    const val wordmarkSize = 120f
    const val titleSize = 60f
    const val pivotSize = 40f
    const val rowValueSize = 30f
    const val listPrimarySize = 30f
    const val menuLabelSize = 30f
    const val dialogTitleSize = 30f
    const val appNameSize = 20f
    const val sectionLabelSize = 20f
    const val rowDescriptionSize = 20f
    const val listSecondarySize = 20f
    const val tileLabelSize = 20f
    const val fieldTextSize = 20f
    const val dropdownTextSize = 20f
    const val buttonTextSize = 20f
    const val captionSize = 15f

    // ------------------------------------------------------------- geometry, dp
    const val contentMargin = 24f
    const val headerTop = 24f
    const val appNameGap = 12f
    const val headerGap = 24f
    const val headerGapCollapsed = 4f
    const val sectionTopGap = 24f
    const val sectionBottomGap = 8f
    const val statusBarInset = 32f

    const val tileGap = 12f
    const val tileSize = 210f
    const val tilePadding = 12f
    const val tileIcon = 28f
    const val tileLabelInset = 12f
    const val wideTileRatio = 2f

    const val listRow = 76f
    const val listSidePad = 12f
    const val listImage = 48f

    const val appBarHeight = 72f
    const val appBarCircle = 40f
    const val appBarStroke = 1.5f
    const val appBarIcon = 20f
    const val appBarGap = 48f
    const val appBarSide = 24f
    const val appBarPadTop = 12f
    const val appBarOpenHeight = 166f
    const val appBarLabelGap = 4f
    const val appBarLabelSize = 13f
    const val appBarDots = 5f
    const val appBarDotsGap = 5f
    const val appBarMenuMax = 0.7f

    const val menuRow = 60f
    const val menuLeft = 24f
    const val menuBottomInset = 10f

    const val dropdownRow = 64f
    const val dropdownBorder = 2f
    const val dropdownMax = 5

    const val loadingDots = 5
    const val loadingDot = 4f
    const val loadingDotGap = 20f
    const val loadingDotRise = 15f
    const val loadingTextSize = 20f

    const val progressBarH = 32f
    const val progressDim = 0.75f
    const val progressDots = 3
    const val progressDot = 4f
    const val progressDotGap = 8f
    const val progressPad = 10f

    const val volumeRow = 72f
    const val volumeBigSize = 40f
    const val volumeMaxSize = 20f

    const val rowLabelSize = 20f
    const val rowDescriptionAlpha = 0.6f
    const val rowPitch = 86f
    const val rowGap = 16f

    const val buttonMinHeight = 48f
    const val buttonBorder = 1f
    const val buttonSidePad = 24f

    const val textBoxHeight = 48f
    const val textBoxBorder = 1f
    const val textBoxPadding = 12f

    const val swatchColumns = 4
    const val swatchGap = 8f
    const val swatchSize = 102f
    const val accentField = 56f
    const val accentSwatch = 20f

    const val toggleWidth = 89f
    const val toggleHeight = 29f
    const val toggleBorder = 2f
    const val toggleKnob = 21f

    const val radioSize = 20f
    const val radioStroke = 1.5f
    const val checkSize = 20f

    const val sliderTrack = 10f
    const val sliderThumbW = 14f
    const val sliderThumbH = 24f
    const val sliderIcon = 24f
    const val sliderGap = 12f
    const val sliderValueSize = 40f

    const val appRow = 72f
    const val appTile = 62f
    const val appLabelGap = 20f
    const val letterStroke = 3f
    const val letterSize = 30f
    const val appSearch = 40f
    const val appSearchStroke = 2f
    const val appSearchGlyph = 20f
    const val appSearchX = 24f
    const val appSearchY = 56f

    const val crumbSize = 20f
    const val crumbChevron = 14f
    const val crumbGap = 8f
    const val crumbInkTop = 100f

    const val contextItem = 48f
    const val contextItemPad = 12f
    const val contextItemTextSize = 20f

    const val dialogSideMargin = 48f
    const val dialogSidePad = 24f
    const val toastLife = 4000

    const val tapTarget = 48f
    const val errorBarWidth = 4f
    const val bodyLineHeight = 1.4f
    const val dialogGap = 8f

    // ------------------------------------------------------------------- colours
    val background = Color(0xFF000000)
    val text = Color(0xFFFFFFFF)
    val secondary = Color(0xFFA6A6A6)
    val border = Color(0xFF3F3F3F)
    val menuFill = Color(0xFF1F1F1F)
    val tileFill = Color(0xFF2B2B2B)
    val tileLabel = Color(0xFFFFFFFF)
    val appBarFill = Color(0xFF1F1F1F)
    val error = Color(0xFFE81123)
    val success = Color(0xFF5DBB63)
    val sliderRest = Color(0xFF454545)
    val dropdownFill = Color(0xFFFFFFFF)
    val dropdownText = Color(0xFF000000)
    val dropdownPressed = Color(0x4D000000)

    val lightBackground = Color(0xFFFFFFFF)
    val lightText = Color(0xFF000000)
    val lightAppBarFill = Color(0xFFDEDEDE)

    val accentDefault = Color(0xFF0050EF)

    // 4 columns x 5 rows, from the palette in the spec. Names live in strings.xml
    // in this same order.
    val accentPalette: List<Color> = listOf(
        Color(0xFFA4C400), Color(0xFF60A917), Color(0xFF008A00), Color(0xFF00ABA9),
        Color(0xFF1BA1E2), Color(0xFF0050EF), Color(0xFF6A00FF), Color(0xFFAA00FF),
        Color(0xFFF472D0), Color(0xFFD80073), Color(0xFFA20025), Color(0xFFE51400),
        Color(0xFFFA6800), Color(0xFFF0A30A), Color(0xFFE3C800), Color(0xFF825A2C),
        Color(0xFF6D8764), Color(0xFF647687), Color(0xFF76608A), Color(0xFF87794E),
    )

    // -------------------------------------------------------------------- motion
    const val pageInDuration = 320
    const val pageOutDuration = 300
    const val pageInOffset = 0.20f
    const val pageInAlpha = 0.4f
    const val pageOutOffset = 0.20f
    const val pageOutAlpha = 0.4f
    const val pageOutDim = 0.15f
    const val pageTilt = 4f
    const val pageTurnSqueeze = 0.94f

    const val headerSnap = 250
    const val neighbourTitleAlpha = 0.4f

    const val listPress = 100
    const val pressDim = 0.10f
    const val contextMenuIn = 200
    const val contextMenuScale = 0.96f
    const val overflowIn = 300
    const val overlayDim = 0.20f

    const val splashFade = 200
    const val progressLoop = 1200
    const val toggle = 100
    const val dropdownIn = 150
    const val sliderSnap = 120
    const val volumeIn = 200
    const val volumeOut = 180

    const val launchFade = 140
    const val launchHold = 80
    const val launchTilt = 8f
    const val launchDim = 0.4f
    const val launchScale = 0.9f

    const val pivotSlide = 280
    const val pivotStagger = 60
    const val pivotGhost = 0.3f
    const val pivotGhostRows = 0.3f

    const val panoramaParallax = 0.5f
    const val panoramaSnap = 300
    const val panoramaFactor = 0.45f
    const val panoramaMax = 96f

    const val collapseFade = 0.6f
    const val appNameAlphaRest = 0.6f
    const val appNameAlphaActive = 1.0f

    const val tiltMax = 5f
    const val liftMax = -6f
    const val tiltStartSpeed = 1200f
    const val tiltFullSpeed = 6000f
    const val tiltReturn = 300

    const val squeezeMax = 0.96f
    const val squeezeAtTop = 1.0f
    const val squeezeDistance = 240f
    const val squeezeLift = -4f
    const val squeezeFastMax = 0.94f

    const val overscrollFactor = 0.45f
    const val overscrollFirst = 48f
    const val overscrollMax = 96f
    const val overscrollReturn = 350

    const val tileTiltMax = 6f
    const val tileTiltStart = 60
    const val tilePress = 120
    const val tileTiltReturn = 180
    const val tileScalePressed = 0.98f
    const val tileDimPressed = 0.92f
    const val cameraDistanceDp = 20f

    // ------------------------------------------------------------------- curves
    val pageInCurve: Easing = CubicBezierEasing(0.13f, 0.75f, 0.35f, 1f)
    val pageOutCurve: Easing = CubicBezierEasing(0.5f, 0f, 0.65f, 0.4f)
    val launchCurve: Easing = CubicBezierEasing(0.13f, 0.75f, 0.35f, 1f)
    val pivotCurve: Easing = CubicBezierEasing(0.13f, 0.75f, 0.35f, 1f)
    val panoramaCurve: Easing = CubicBezierEasing(0.13f, 0.75f, 0.35f, 1f)
    val decelerateCurve: Easing = CubicBezierEasing(0f, 0f, 0.2f, 1f)
}

/** Colours for one theme. Dark is the first theme. */
@Immutable
data class MetroColors(
    val background: Color,
    val text: Color,
    val secondary: Color,
    val border: Color,
    val menuFill: Color,
    val tileFill: Color,
    val appBarFill: Color,
    val error: Color,
    val success: Color,
    val sliderRest: Color,
    val dropdownFill: Color,
    val dropdownText: Color,
    val dropdownPressed: Color,
)

val DarkColors = MetroColors(
    background = MetroTokens.background,
    text = MetroTokens.text,
    secondary = MetroTokens.secondary,
    border = MetroTokens.border,
    menuFill = MetroTokens.menuFill,
    tileFill = MetroTokens.tileFill,
    appBarFill = MetroTokens.appBarFill,
    error = MetroTokens.error,
    success = MetroTokens.success,
    sliderRest = MetroTokens.sliderRest,
    dropdownFill = MetroTokens.dropdownFill,
    dropdownText = MetroTokens.dropdownText,
    dropdownPressed = MetroTokens.dropdownPressed,
)

val LightColors = MetroColors(
    background = MetroTokens.lightBackground,
    text = MetroTokens.lightText,
    secondary = MetroTokens.secondary,
    border = MetroTokens.border,
    menuFill = MetroTokens.lightAppBarFill,
    tileFill = MetroTokens.tileFill,
    appBarFill = MetroTokens.lightAppBarFill,
    error = MetroTokens.error,
    success = MetroTokens.success,
    sliderRest = MetroTokens.sliderRest,
    dropdownFill = MetroTokens.dropdownFill,
    dropdownText = MetroTokens.dropdownText,
    dropdownPressed = MetroTokens.dropdownPressed,
)

/**
 * Every size at the current screen, scaled by one factor.
 * `s = screenWidthDp / 480`. Never use raw dp in a page.
 */
@Immutable
class MetroMetrics(val scale: Float) {
    fun dp(value: Float): Dp = (value * scale).dp
    fun sp(value: Float): TextUnit = (value * scale).sp

    val contentMargin: Dp get() = dp(MetroTokens.contentMargin)
    val headerTop: Dp get() = dp(MetroTokens.headerTop)
    val appNameGap: Dp get() = dp(MetroTokens.appNameGap)
    val headerGap: Dp get() = dp(MetroTokens.headerGap)
    val headerGapCollapsed: Dp get() = dp(MetroTokens.headerGapCollapsed)
    val sectionTopGap: Dp get() = dp(MetroTokens.sectionTopGap)
    val sectionBottomGap: Dp get() = dp(MetroTokens.sectionBottomGap)

    val tileGap: Dp get() = dp(MetroTokens.tileGap)
    val tileSize: Dp get() = dp(MetroTokens.tileSize)
    val tilePadding: Dp get() = dp(MetroTokens.tilePadding)
    val tileIcon: Dp get() = dp(MetroTokens.tileIcon)
    val tileLabelInset: Dp get() = dp(MetroTokens.tileLabelInset)

    val listRow: Dp get() = dp(MetroTokens.listRow)
    val listSidePad: Dp get() = dp(MetroTokens.listSidePad)
    val listImage: Dp get() = dp(MetroTokens.listImage)

    val appBarHeight: Dp get() = dp(MetroTokens.appBarHeight)
    val appBarCircle: Dp get() = dp(MetroTokens.appBarCircle)
    val appBarStroke: Dp get() = dp(MetroTokens.appBarStroke)
    val appBarIcon: Dp get() = dp(MetroTokens.appBarIcon)
    val appBarGap: Dp get() = dp(MetroTokens.appBarGap)
    val appBarSide: Dp get() = dp(MetroTokens.appBarSide)
    val appBarPadTop: Dp get() = dp(MetroTokens.appBarPadTop)
    val appBarLabelGap: Dp get() = dp(MetroTokens.appBarLabelGap)
    val appBarDots: Dp get() = dp(MetroTokens.appBarDots)
    val appBarDotsGap: Dp get() = dp(MetroTokens.appBarDotsGap)

    val menuRow: Dp get() = dp(MetroTokens.menuRow)
    val menuLeft: Dp get() = dp(MetroTokens.menuLeft)
    val menuBottomInset: Dp get() = dp(MetroTokens.menuBottomInset)

    val dropdownRow: Dp get() = dp(MetroTokens.dropdownRow)

    val loadingDot: Dp get() = dp(MetroTokens.loadingDot)
    val loadingDotGap: Dp get() = dp(MetroTokens.loadingDotGap)
    val loadingDotRise: Dp get() = dp(MetroTokens.loadingDotRise)

    val progressBarH: Dp get() = dp(MetroTokens.progressBarH)
    val progressDot: Dp get() = dp(MetroTokens.progressDot)
    val progressDotGap: Dp get() = dp(MetroTokens.progressDotGap)
    val progressPad: Dp get() = dp(MetroTokens.progressPad)

    val volumeRow: Dp get() = dp(MetroTokens.volumeRow)
    val rowGap: Dp get() = dp(MetroTokens.rowGap)
    val rowPitch: Dp get() = dp(MetroTokens.rowPitch)

    val buttonMinHeight: Dp get() = dp(MetroTokens.buttonMinHeight)
    val buttonBorder: Dp get() = dp(MetroTokens.buttonBorder)
    val buttonSidePad: Dp get() = dp(MetroTokens.buttonSidePad)

    val textBoxHeight: Dp get() = dp(MetroTokens.textBoxHeight)
    val textBoxBorder: Dp get() = dp(MetroTokens.textBoxBorder)
    val textBoxPadding: Dp get() = dp(MetroTokens.textBoxPadding)

    val swatchGap: Dp get() = dp(MetroTokens.swatchGap)
    val swatchSize: Dp get() = dp(MetroTokens.swatchSize)
    val accentField: Dp get() = dp(MetroTokens.accentField)
    val accentSwatch: Dp get() = dp(MetroTokens.accentSwatch)

    val toggleWidth: Dp get() = dp(MetroTokens.toggleWidth)
    val toggleHeight: Dp get() = dp(MetroTokens.toggleHeight)
    val toggleBorder: Dp get() = dp(MetroTokens.toggleBorder)
    val toggleKnob: Dp get() = dp(MetroTokens.toggleKnob)

    val radioSize: Dp get() = dp(MetroTokens.radioSize)
    val radioStroke: Dp get() = dp(MetroTokens.radioStroke)
    val checkSize: Dp get() = dp(MetroTokens.checkSize)

    val sliderTrack: Dp get() = dp(MetroTokens.sliderTrack)
    val sliderThumbW: Dp get() = dp(MetroTokens.sliderThumbW)
    val sliderThumbH: Dp get() = dp(MetroTokens.sliderThumbH)
    val sliderIcon: Dp get() = dp(MetroTokens.sliderIcon)
    val sliderGap: Dp get() = dp(MetroTokens.sliderGap)

    val appRow: Dp get() = dp(MetroTokens.appRow)
    val appTile: Dp get() = dp(MetroTokens.appTile)
    val appLabelGap: Dp get() = dp(MetroTokens.appLabelGap)
    val letterStroke: Dp get() = dp(MetroTokens.letterStroke)
    val appSearch: Dp get() = dp(MetroTokens.appSearch)
    val appSearchStroke: Dp get() = dp(MetroTokens.appSearchStroke)
    val appSearchGlyph: Dp get() = dp(MetroTokens.appSearchGlyph)
    val appSearchX: Dp get() = dp(MetroTokens.appSearchX)
    val appSearchY: Dp get() = dp(MetroTokens.appSearchY)

    val crumbChevron: Dp get() = dp(MetroTokens.crumbChevron)
    val crumbGap: Dp get() = dp(MetroTokens.crumbGap)

    val contextItem: Dp get() = dp(MetroTokens.contextItem)
    val contextItemPad: Dp get() = dp(MetroTokens.contextItemPad)

    val dialogSideMargin: Dp get() = dp(MetroTokens.dialogSideMargin)
    val dialogSidePad: Dp get() = dp(MetroTokens.dialogSidePad)
    val dialogGap: Dp get() = dp(MetroTokens.dialogGap)

    val tapTarget: Dp get() = dp(MetroTokens.tapTarget)
    val errorBarWidth: Dp get() = dp(MetroTokens.errorBarWidth)
}
