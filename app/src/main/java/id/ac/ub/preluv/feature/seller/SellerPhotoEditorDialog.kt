package id.ac.ub.preluv.feature.seller

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas as AndroidCanvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Undo
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.ac.ub.preluv.core.i18n.PreLuvStrings
import id.ac.ub.preluv.core.model.PhotoRole
import id.ac.ub.preluv.core.session.PreLuvLanguage
import id.ac.ub.preluv.ui.components.PreLuvHairlineIcons
import id.ac.ub.preluv.ui.theme.PreLuvColors
import id.ac.ub.preluv.ui.theme.PreLuvTypography
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class PhotoEditorTool {
    CROP_TRANSFORM,
    MARK_BRUSH,
}

enum class PhotoCropAspect(
    val label: String,
    val ratio: Float?,
) {
    ORIGINAL("Asli", null),
    SQUARE("1:1", 1f),
    PORTRAIT_4_5("4:5", 4f / 5f),
}

enum class PhotoBrushColor(
    val label: String,
    val argb: Long,
) {
    RED("Merah", 0xFFEF4444),
    AMBER("Kuning", 0xFFF59E0B),
    EMERALD("Hijau", 0xFF10B981),
}

data class NormalizedPoint(
    val x: Float,
    val y: Float,
)

data class PhotoBrushStroke(
    val points: List<NormalizedPoint>,
    val colorArgb: Long,
    val strokeWidthRatio: Float = 0.014f,
)

data class NormalizedCropRect(
    val left: Float = 0f,
    val top: Float = 0f,
    val right: Float = 1f,
    val bottom: Float = 1f,
) {
    val width: Float get() = (right - left).coerceAtLeast(MIN_CROP_SPAN)
    val height: Float get() = (bottom - top).coerceAtLeast(MIN_CROP_SPAN)

    fun clamped(): NormalizedCropRect {
        val l = left.coerceIn(0f, 1f - MIN_CROP_SPAN)
        val t = top.coerceIn(0f, 1f - MIN_CROP_SPAN)
        val r = right.coerceIn(l + MIN_CROP_SPAN, 1f)
        val b = bottom.coerceIn(t + MIN_CROP_SPAN, 1f)
        return NormalizedCropRect(l, t, r, b)
    }

    companion object {
        const val MIN_CROP_SPAN = 0.16f

        fun fitAspect(imageAspect: Float, targetAspect: Float?): NormalizedCropRect {
            if (targetAspect == null || imageAspect <= 0f || targetAspect <= 0f) {
                return NormalizedCropRect(0f, 0f, 1f, 1f)
            }
            val normalizedRatio = targetAspect / imageAspect
            return if (normalizedRatio >= 1f) {
                val h = (1f / normalizedRatio).coerceIn(MIN_CROP_SPAN, 1f)
                val top = (1f - h) / 2f
                NormalizedCropRect(0f, top, 1f, top + h)
            } else {
                val w = normalizedRatio.coerceIn(MIN_CROP_SPAN, 1f)
                val left = (1f - w) / 2f
                NormalizedCropRect(left, 0f, left + w, 1f)
            }
        }
    }
}

enum class CropDragHandle {
    TOP_LEFT,
    TOP_RIGHT,
    BOTTOM_LEFT,
    BOTTOM_RIGHT,
    MOVE,
}

/**
 * Pure Kotlin state container for in-app photo transforms, crop bounds, and brush annotations.
 */
data class PhotoEditorTransformState(
    val rotationDegrees: Int = 0,
    val flipHorizontal: Boolean = false,
    val flipVertical: Boolean = false,
    val cropAspect: PhotoCropAspect = PhotoCropAspect.ORIGINAL,
    val cropRect: NormalizedCropRect = NormalizedCropRect(),
    val activeTool: PhotoEditorTool = PhotoEditorTool.CROP_TRANSFORM,
    val activeBrushColor: PhotoBrushColor = PhotoBrushColor.RED,
    val strokes: List<PhotoBrushStroke> = emptyList(),
) {
    fun rotate90(currentImageAspect: Float): PhotoEditorTransformState {
        val nextRotation = (rotationDegrees + 90) % 360
        val nextAspect = if (currentImageAspect > 0f) 1f / currentImageAspect else 1f
        val rotatedStrokes = strokes.map { stroke ->
            stroke.copy(
                points = stroke.points.map { p ->
                    NormalizedPoint(x = (1f - p.y).coerceIn(0f, 1f), y = p.x.coerceIn(0f, 1f))
                },
            )
        }
        return copy(
            rotationDegrees = nextRotation,
            cropRect = NormalizedCropRect.fitAspect(nextAspect, cropAspect.ratio),
            strokes = rotatedStrokes,
        )
    }

    fun toggleFlipHorizontal(): PhotoEditorTransformState {
        val flippedStrokes = strokes.map { stroke ->
            stroke.copy(
                points = stroke.points.map { p ->
                    NormalizedPoint(x = (1f - p.x).coerceIn(0f, 1f), y = p.y)
                },
            )
        }
        val flippedCrop = NormalizedCropRect(
            left = 1f - cropRect.right,
            top = cropRect.top,
            right = 1f - cropRect.left,
            bottom = cropRect.bottom,
        ).clamped()
        return copy(
            flipHorizontal = !flipHorizontal,
            cropRect = flippedCrop,
            strokes = flippedStrokes,
        )
    }

    fun toggleFlipVertical(): PhotoEditorTransformState {
        val flippedStrokes = strokes.map { stroke ->
            stroke.copy(
                points = stroke.points.map { p ->
                    NormalizedPoint(x = p.x, y = (1f - p.y).coerceIn(0f, 1f))
                },
            )
        }
        val flippedCrop = NormalizedCropRect(
            left = cropRect.left,
            top = 1f - cropRect.bottom,
            right = cropRect.right,
            bottom = 1f - cropRect.top,
        ).clamped()
        return copy(
            flipVertical = !flipVertical,
            cropRect = flippedCrop,
            strokes = flippedStrokes,
        )
    }

    fun selectCropAspect(aspect: PhotoCropAspect, currentImageAspect: Float): PhotoEditorTransformState =
        copy(
            cropAspect = aspect,
            cropRect = NormalizedCropRect.fitAspect(currentImageAspect, aspect.ratio),
        )

    fun adjustCrop(
        handle: CropDragHandle,
        dxNorm: Float,
        dyNorm: Float,
        imageAspect: Float,
    ): PhotoEditorTransformState {
        val minSpan = NormalizedCropRect.MIN_CROP_SPAN
        val r = cropRect
        if (handle == CropDragHandle.MOVE) {
            val w = r.right - r.left
            val h = r.bottom - r.top
            val newLeft = (r.left + dxNorm).coerceIn(0f, 1f - w)
            val newTop = (r.top + dyNorm).coerceIn(0f, 1f - h)
            return copy(cropRect = NormalizedCropRect(newLeft, newTop, newLeft + w, newTop + h))
        }

        var left = r.left
        var top = r.top
        var right = r.right
        var bottom = r.bottom

        when (handle) {
            CropDragHandle.TOP_LEFT -> {
                left = (left + dxNorm).coerceIn(0f, right - minSpan)
                top = (top + dyNorm).coerceIn(0f, bottom - minSpan)
            }
            CropDragHandle.TOP_RIGHT -> {
                right = (right + dxNorm).coerceIn(left + minSpan, 1f)
                top = (top + dyNorm).coerceIn(0f, bottom - minSpan)
            }
            CropDragHandle.BOTTOM_LEFT -> {
                left = (left + dxNorm).coerceIn(0f, right - minSpan)
                bottom = (bottom + dyNorm).coerceIn(top + minSpan, 1f)
            }
            CropDragHandle.BOTTOM_RIGHT -> {
                right = (right + dxNorm).coerceIn(left + minSpan, 1f)
                bottom = (bottom + dyNorm).coerceIn(top + minSpan, 1f)
            }
            CropDragHandle.MOVE -> Unit
        }

        val targetRatio = cropAspect.ratio
        if (targetRatio != null && imageAspect > 0f) {
            val normRatio = targetRatio / imageAspect
            val currentW = (right - left).coerceAtLeast(minSpan)
            val desiredH = (currentW / normRatio).coerceIn(minSpan, 1f)
            when (handle) {
                CropDragHandle.TOP_LEFT, CropDragHandle.TOP_RIGHT -> {
                    top = (bottom - desiredH).coerceAtLeast(0f)
                    val clampedW = ((bottom - top) * normRatio).coerceIn(minSpan, 1f)
                    if (handle == CropDragHandle.TOP_LEFT) {
                        left = (right - clampedW).coerceAtLeast(0f)
                    } else {
                        right = (left + clampedW).coerceAtMost(1f)
                    }
                }
                CropDragHandle.BOTTOM_LEFT, CropDragHandle.BOTTOM_RIGHT -> {
                    bottom = (top + desiredH).coerceAtMost(1f)
                    val clampedW = ((bottom - top) * normRatio).coerceIn(minSpan, 1f)
                    if (handle == CropDragHandle.BOTTOM_LEFT) {
                        left = (right - clampedW).coerceAtLeast(0f)
                    } else {
                        right = (left + clampedW).coerceAtMost(1f)
                    }
                }
                CropDragHandle.MOVE -> Unit
            }
        }

        return copy(cropRect = NormalizedCropRect(left, top, right, bottom).clamped())
    }

    fun addStroke(stroke: PhotoBrushStroke): PhotoEditorTransformState =
        if (stroke.points.isEmpty()) this else copy(strokes = strokes + stroke)

    fun undoStroke(): PhotoEditorTransformState =
        if (strokes.isEmpty()) this else copy(strokes = strokes.dropLast(1))

    fun clearStrokes(): PhotoEditorTransformState =
        copy(strokes = emptyList())

    fun resetAll(): PhotoEditorTransformState = PhotoEditorTransformState(
        activeTool = activeTool,
        activeBrushColor = activeBrushColor,
    )
}

@Composable
fun SellerPhotoEditorDialog(
    role: PhotoRole,
    slotTitle: String,
    sourceBytes: ByteArray,
    onDismiss: () -> Unit,
    onConfirm: (editedFileUri: String, editedJpegBytes: ByteArray) -> Unit,
    onReplacePhoto: (() -> Unit)? = null,
) {
    val colors = PreLuvColors.current
    val strings = PreLuvStrings.current
    val isEn = strings.language == PreLuvLanguage.EN
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceBitmap by remember(sourceBytes) { mutableStateOf<Bitmap?>(null) }
    var editorState by remember(sourceBytes) { mutableStateOf(PhotoEditorTransformState()) }
    var activeStrokePoints by remember { mutableStateOf<List<NormalizedPoint>>(emptyList()) }
    var isExporting by remember { mutableStateOf(false) }
    var exportError by remember { mutableStateOf<String?>(null) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }

    LaunchedEffect(sourceBytes) {
        sourceBitmap = withContext(Dispatchers.Default) {
            decodeSampledBitmap(sourceBytes, maxDimension = 1440)
        }
    }

    val transformedBitmap = remember(
        sourceBitmap,
        editorState.rotationDegrees,
        editorState.flipHorizontal,
        editorState.flipVertical,
    ) {
        sourceBitmap?.let { bmp ->
            applyBitmapTransform(
                source = bmp,
                rotationDegrees = editorState.rotationDegrees,
                flipHorizontal = editorState.flipHorizontal,
                flipVertical = editorState.flipVertical,
            )
        }
    }

    val imageAspect = remember(transformedBitmap) {
        val bmp = transformedBitmap
        if (bmp != null && bmp.height > 0) bmp.width.toFloat() / bmp.height.toFloat() else 1f
    }

    val imageBounds = remember(canvasSize, transformedBitmap) {
        computeFittedImageRect(canvasSize, transformedBitmap)
    }

    Dialog(
        onDismissRequest = { if (!isExporting) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
            dismissOnBackPress = !isExporting,
            dismissOnClickOutside = false,
        ),
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = colors.background,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
            ) {
                // Top action bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Surface(
                        onClick = { if (!isExporting) onDismiss() },
                        shape = RoundedCornerShape(10.dp),
                        color = colors.surface,
                        border = BorderStroke(1.dp, colors.borderSubtle),
                        modifier = Modifier.size(42.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = PreLuvHairlineIcons.Close,
                                contentDescription = strings.cancel,
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = strings.editPhotoTitle,
                            style = PreLuvTypography.ScreenTitle.copy(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = colors.textPrimary,
                        )
                        Text(
                            text = slotTitle,
                            style = PreLuvTypography.Caption,
                            color = colors.textSecondary,
                        )
                    }

                    Surface(
                        onClick = {
                            val bmp = transformedBitmap ?: return@Surface
                            if (isExporting) return@Surface
                            isExporting = true
                            exportError = null
                            scope.launch {
                                val result = withContext(Dispatchers.Default) {
                                    renderEditedPhotoToCache(
                                        context = context,
                                        role = role,
                                        transformedBitmap = bmp,
                                        cropRect = editorState.cropRect,
                                        strokes = editorState.strokes,
                                    )
                                }
                                isExporting = false
                                result.onSuccess { (fileUri, jpegBytes) ->
                                    onConfirm(fileUri, jpegBytes)
                                }.onFailure { err ->
                                    exportError = err.message ?: if (isEn) {
                                        "Failed to save edited photo."
                                    } else {
                                        "Gagal menyimpan hasil edit foto."
                                    }
                                }
                            }
                        },
                        shape = RoundedCornerShape(10.dp),
                        color = colors.actionPrimary,
                        modifier = Modifier.height(42.dp),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            if (isExporting) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = colors.actionPrimaryFg,
                                )
                            } else {
                                Icon(
                                    imageVector = PreLuvHairlineIcons.Check,
                                    contentDescription = null,
                                    tint = colors.actionPrimaryFg,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Text(
                                text = strings.save,
                                style = PreLuvTypography.Control.copy(fontSize = 14.sp),
                                color = colors.actionPrimaryFg,
                            )
                        }
                    }
                }

                // Error line if any
                exportError?.let { err ->
                    Text(
                        text = err,
                        style = PreLuvTypography.Caption,
                        color = colors.statusErrorFg,
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
                    )
                }

                // Main photo stage
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(colors.stage)
                        .onSizeChanged { canvasSize = it },
                    contentAlignment = Alignment.Center,
                ) {
                    val bmp = transformedBitmap
                    if (bmp == null) {
                        CircularProgressIndicator(color = colors.actionPrimary)
                    } else {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = slotTitle,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.fillMaxSize(),
                        )

                        // Interactive overlay for either Crop handles or Mark Brush
                        var activeDragHandle by remember { mutableStateOf<CropDragHandle?>(null) }

                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(editorState.activeTool, imageBounds, imageAspect) {
                                    detectDragGestures(
                                        onDragStart = { offset ->
                                            if (imageBounds.width <= 1f || imageBounds.height <= 1f) return@detectDragGestures
                                            when (editorState.activeTool) {
                                                PhotoEditorTool.CROP_TRANSFORM -> {
                                                    activeDragHandle = detectCropHandle(
                                                        touch = offset,
                                                        imageBounds = imageBounds,
                                                        cropRect = editorState.cropRect,
                                                    )
                                                }
                                                PhotoEditorTool.MARK_BRUSH -> {
                                                    if (imageBounds.contains(offset)) {
                                                        val p = toNormalizedPoint(offset, imageBounds)
                                                        activeStrokePoints = listOf(p)
                                                    }
                                                }
                                            }
                                        },
                                        onDrag = { change, dragAmount ->
                                            change.consume()
                                            if (imageBounds.width <= 1f || imageBounds.height <= 1f) return@detectDragGestures
                                            when (editorState.activeTool) {
                                                PhotoEditorTool.CROP_TRANSFORM -> {
                                                    val handle = activeDragHandle ?: return@detectDragGestures
                                                    val dxNorm = dragAmount.x / imageBounds.width
                                                    val dyNorm = dragAmount.y / imageBounds.height
                                                    editorState = editorState.adjustCrop(
                                                        handle = handle,
                                                        dxNorm = dxNorm,
                                                        dyNorm = dyNorm,
                                                        imageAspect = imageAspect,
                                                    )
                                                }
                                                PhotoEditorTool.MARK_BRUSH -> {
                                                    val p = toNormalizedPoint(change.position, imageBounds)
                                                    val prev = activeStrokePoints.lastOrNull()
                                                    if (prev == null || abs(p.x - prev.x) > 0.004f || abs(p.y - prev.y) > 0.004f) {
                                                        activeStrokePoints = activeStrokePoints + p
                                                    }
                                                }
                                            }
                                        },
                                        onDragEnd = {
                                            activeDragHandle = null
                                            if (editorState.activeTool == PhotoEditorTool.MARK_BRUSH && activeStrokePoints.isNotEmpty()) {
                                                val completed = PhotoBrushStroke(
                                                    points = activeStrokePoints,
                                                    colorArgb = editorState.activeBrushColor.argb,
                                                )
                                                editorState = editorState.addStroke(completed)
                                                activeStrokePoints = emptyList()
                                            }
                                        },
                                        onDragCancel = {
                                            activeDragHandle = null
                                            activeStrokePoints = emptyList()
                                        },
                                    )
                                },
                        ) {
                            if (imageBounds.width <= 1f || imageBounds.height <= 1f) return@Canvas

                            // Render committed brush strokes
                            val baseMinDim = min(imageBounds.width, imageBounds.height)
                            editorState.strokes.forEach { stroke ->
                                drawNormalizedStroke(stroke, imageBounds, baseMinDim)
                            }
                            if (activeStrokePoints.isNotEmpty()) {
                                drawNormalizedStroke(
                                    PhotoBrushStroke(
                                        points = activeStrokePoints,
                                        colorArgb = editorState.activeBrushColor.argb,
                                    ),
                                    imageBounds,
                                    baseMinDim,
                                )
                            }

                            // Render crop scrim and handles
                            val cropPixelRect = Rect(
                                left = imageBounds.left + editorState.cropRect.left * imageBounds.width,
                                top = imageBounds.top + editorState.cropRect.top * imageBounds.height,
                                right = imageBounds.left + editorState.cropRect.right * imageBounds.width,
                                bottom = imageBounds.top + editorState.cropRect.bottom * imageBounds.height,
                            )

                            val scrim = Color.Black.copy(alpha = 0.52f)
                            // Top scrim
                            drawRect(
                                color = scrim,
                                topLeft = Offset(imageBounds.left, imageBounds.top),
                                size = Size(imageBounds.width, (cropPixelRect.top - imageBounds.top).coerceAtLeast(0f)),
                            )
                            // Bottom scrim
                            drawRect(
                                color = scrim,
                                topLeft = Offset(imageBounds.left, cropPixelRect.bottom),
                                size = Size(imageBounds.width, (imageBounds.bottom - cropPixelRect.bottom).coerceAtLeast(0f)),
                            )
                            // Left scrim
                            drawRect(
                                color = scrim,
                                topLeft = Offset(imageBounds.left, cropPixelRect.top),
                                size = Size((cropPixelRect.left - imageBounds.left).coerceAtLeast(0f), cropPixelRect.height),
                            )
                            // Right scrim
                            drawRect(
                                color = scrim,
                                topLeft = Offset(cropPixelRect.right, cropPixelRect.top),
                                size = Size((imageBounds.right - cropPixelRect.right).coerceAtLeast(0f), cropPixelRect.height),
                            )

                            // Crop frame border
                            drawRect(
                                color = Color.White,
                                topLeft = cropPixelRect.topLeft,
                                size = cropPixelRect.size,
                                style = Stroke(width = 1.5.dp.toPx()),
                            )

                            if (editorState.activeTool == PhotoEditorTool.CROP_TRANSFORM) {
                                // Subtle rule-of-thirds grid
                                val gridColor = Color.White.copy(alpha = 0.35f)
                                val gridStroke = 1.dp.toPx()
                                for (i in 1..2) {
                                    val x = cropPixelRect.left + cropPixelRect.width * i / 3f
                                    drawLine(gridColor, Offset(x, cropPixelRect.top), Offset(x, cropPixelRect.bottom), gridStroke)
                                    val y = cropPixelRect.top + cropPixelRect.height * i / 3f
                                    drawLine(gridColor, Offset(cropPixelRect.left, y), Offset(cropPixelRect.right, y), gridStroke)
                                }

                                // Corner L-handles
                                val handleLen = 18.dp.toPx()
                                val handleStroke = 3.5.dp.toPx()
                                val accent = colors.actionPrimary

                                // Top-left
                                drawLine(accent, cropPixelRect.topLeft, Offset(cropPixelRect.left + handleLen, cropPixelRect.top), handleStroke, StrokeCap.Round)
                                drawLine(accent, cropPixelRect.topLeft, Offset(cropPixelRect.left, cropPixelRect.top + handleLen), handleStroke, StrokeCap.Round)
                                // Top-right
                                drawLine(accent, Offset(cropPixelRect.right, cropPixelRect.top), Offset(cropPixelRect.right - handleLen, cropPixelRect.top), handleStroke, StrokeCap.Round)
                                drawLine(accent, Offset(cropPixelRect.right, cropPixelRect.top), Offset(cropPixelRect.right, cropPixelRect.top + handleLen), handleStroke, StrokeCap.Round)
                                // Bottom-left
                                drawLine(accent, Offset(cropPixelRect.left, cropPixelRect.bottom), Offset(cropPixelRect.left + handleLen, cropPixelRect.bottom), handleStroke, StrokeCap.Round)
                                drawLine(accent, Offset(cropPixelRect.left, cropPixelRect.bottom), Offset(cropPixelRect.left, cropPixelRect.bottom - handleLen), handleStroke, StrokeCap.Round)
                                // Bottom-right
                                drawLine(accent, cropPixelRect.bottomRight, Offset(cropPixelRect.right - handleLen, cropPixelRect.bottom), handleStroke, StrokeCap.Round)
                                drawLine(accent, cropPixelRect.bottomRight, Offset(cropPixelRect.right, cropPixelRect.bottom - handleLen), handleStroke, StrokeCap.Round)
                            }
                        }
                    }
                }

                // Bottom controls tray
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = colors.surface,
                    border = BorderStroke(1.dp, colors.borderSubtle),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState())
                            .padding(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        // Mode switcher (2-segment flat control)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(colors.stage)
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            EditorModeSegment(
                                label = "${strings.cropLabel} & ${strings.rotateLabel}",
                                icon = PreLuvHairlineIcons.Crop,
                                selected = editorState.activeTool == PhotoEditorTool.CROP_TRANSFORM,
                                modifier = Modifier.weight(1f),
                                onClick = { editorState = editorState.copy(activeTool = PhotoEditorTool.CROP_TRANSFORM) },
                            )
                            EditorModeSegment(
                                label = strings.markBrushLabel,
                                icon = PreLuvHairlineIcons.Brush,
                                selected = editorState.activeTool == PhotoEditorTool.MARK_BRUSH,
                                modifier = Modifier.weight(1f),
                                onClick = { editorState = editorState.copy(activeTool = PhotoEditorTool.MARK_BRUSH) },
                            )
                        }

                        if (editorState.activeTool == PhotoEditorTool.CROP_TRANSFORM) {
                            // Aspect ratio row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = if (isEn) "Ratio" else "Rasio",
                                    style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                                    color = colors.textSecondary,
                                )
                                PhotoCropAspect.entries.forEach { aspect ->
                                    val selected = editorState.cropAspect == aspect
                                    val aspectLabel = if (aspect == PhotoCropAspect.ORIGINAL && isEn) "Original" else aspect.label
                                    Surface(
                                        onClick = {
                                            editorState = editorState.selectCropAspect(aspect, imageAspect)
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        color = if (selected) colors.actionSelected else colors.stage,
                                        border = BorderStroke(
                                            1.dp,
                                            if (selected) colors.actionPrimary else colors.borderSubtle,
                                        ),
                                        modifier = Modifier.height(36.dp),
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(horizontal = 12.dp),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                text = aspectLabel,
                                                style = PreLuvTypography.Caption.copy(
                                                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                                ),
                                                color = if (selected) colors.actionSelectedFg else colors.textPrimary,
                                            )
                                        }
                                    }
                                }
                                Spacer(modifier = Modifier.weight(1f))
                                if (onReplacePhoto != null) {
                                    Text(
                                        text = if (isEn) "Replace" else "Ganti Foto",
                                        style = PreLuvTypography.Caption.copy(fontWeight = FontWeight.SemiBold),
                                        color = colors.actionPrimary,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(6.dp))
                                            .clickable { onReplacePhoto() }
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                    )
                                }
                            }

                            // Transform buttons row
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                            ) {
                                EditorToolButton(
                                    label = "${strings.rotateLabel} 90°",
                                    icon = PreLuvHairlineIcons.RotateCw,
                                    modifier = Modifier.weight(1f),
                                    onClick = { editorState = editorState.rotate90(imageAspect) },
                                )
                                EditorToolButton(
                                    label = "${strings.flipLabel} H",
                                    icon = PreLuvHairlineIcons.FlipHorizontal,
                                    modifier = Modifier.weight(1f),
                                    onClick = { editorState = editorState.toggleFlipHorizontal() },
                                )
                                EditorToolButton(
                                    label = "${strings.flipLabel} V",
                                    icon = PreLuvHairlineIcons.FlipHorizontal,
                                    iconRotation = 90f,
                                    modifier = Modifier.weight(1f),
                                    onClick = { editorState = editorState.toggleFlipVertical() },
                                )
                                EditorToolButton(
                                    label = strings.reset,
                                    icon = Icons.Outlined.Refresh,
                                    modifier = Modifier.weight(1f),
                                    onClick = { editorState = editorState.resetAll() },
                                )
                            }
                        } else {
                            // Mark brush helper text
                            Text(
                                text = if (isEn) {
                                    "Circle fabric details or visible flaws directly on the photo."
                                } else {
                                    "Lingkari bagian kain atau cacat langsung pada foto."
                                },
                                style = PreLuvTypography.Caption,
                                color = colors.textSecondary,
                            )

                            // Brush colors + Undo/Clear
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    PhotoBrushColor.entries.forEach { brushColor ->
                                        val isSelected = editorState.activeBrushColor == brushColor
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(CircleShape)
                                                .border(
                                                    width = if (isSelected) 2.5.dp else 1.dp,
                                                    color = if (isSelected) colors.textPrimary else colors.borderSubtle,
                                                    shape = CircleShape,
                                                )
                                                .padding(4.dp)
                                                .clip(CircleShape)
                                                .background(Color(brushColor.argb))
                                                .clickable {
                                                    editorState = editorState.copy(activeBrushColor = brushColor)
                                                },
                                        )
                                    }
                                }

                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    EditorToolButton(
                                        label = "Undo",
                                        icon = Icons.AutoMirrored.Outlined.Undo,
                                        enabled = editorState.strokes.isNotEmpty(),
                                        onClick = { editorState = editorState.undoStroke() },
                                    )
                                    EditorToolButton(
                                        label = strings.delete,
                                        icon = PreLuvHairlineIcons.Trash,
                                        enabled = editorState.strokes.isNotEmpty(),
                                        onClick = { editorState = editorState.clearStrokes() },
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorModeSegment(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = PreLuvColors.current
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) colors.surface else Color.Transparent,
        border = if (selected) BorderStroke(1.dp, colors.borderSubtle) else null,
        modifier = modifier.height(40.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxSize(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) colors.actionPrimary else colors.textSecondary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = PreLuvTypography.Caption.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 13.sp,
                ),
                color = if (selected) colors.textPrimary else colors.textSecondary,
            )
        }
    }
}

@Composable
private fun EditorToolButton(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    iconRotation: Float = 0f,
) {
    val colors = PreLuvColors.current
    val contentColor = if (enabled) colors.textPrimary else colors.textSecondary.copy(alpha = 0.45f)
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        color = colors.stage,
        border = BorderStroke(1.dp, colors.borderSubtle),
        modifier = modifier.height(44.dp),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier
                    .size(16.dp)
                    .graphicsLayer { rotationZ = iconRotation },
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = PreLuvTypography.Caption.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                ),
                color = contentColor,
                maxLines = 1,
            )
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNormalizedStroke(
    stroke: PhotoBrushStroke,
    imageBounds: Rect,
    baseMinDim: Float,
) {
    if (stroke.points.isEmpty()) return
    val strokeWidth = max(4f, baseMinDim * stroke.strokeWidthRatio)
    val color = Color(stroke.colorArgb)
    if (stroke.points.size == 1) {
        val p = stroke.points.first()
        drawCircle(
            color = color,
            radius = strokeWidth / 2f,
            center = Offset(
                imageBounds.left + p.x * imageBounds.width,
                imageBounds.top + p.y * imageBounds.height,
            ),
        )
        return
    }
    val path = Path().apply {
        val first = stroke.points.first()
        moveTo(
            imageBounds.left + first.x * imageBounds.width,
            imageBounds.top + first.y * imageBounds.height,
        )
        for (i in 1 until stroke.points.size) {
            val pt = stroke.points[i]
            lineTo(
                imageBounds.left + pt.x * imageBounds.width,
                imageBounds.top + pt.y * imageBounds.height,
            )
        }
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(
            width = strokeWidth,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round,
        ),
    )
}

private fun computeFittedImageRect(canvasSize: IntSize, bitmap: Bitmap?): Rect {
    if (bitmap == null || canvasSize.width <= 0 || canvasSize.height <= 0 || bitmap.width <= 0 || bitmap.height <= 0) {
        return Rect.Zero
    }
    val cw = canvasSize.width.toFloat()
    val ch = canvasSize.height.toFloat()
    val scale = min(cw / bitmap.width.toFloat(), ch / bitmap.height.toFloat())
    val drawW = bitmap.width * scale
    val drawH = bitmap.height * scale
    val left = (cw - drawW) / 2f
    val top = (ch - drawH) / 2f
    return Rect(left, top, left + drawW, top + drawH)
}

private fun toNormalizedPoint(offset: Offset, bounds: Rect): NormalizedPoint {
    val nx = ((offset.x - bounds.left) / bounds.width).coerceIn(0f, 1f)
    val ny = ((offset.y - bounds.top) / bounds.height).coerceIn(0f, 1f)
    return NormalizedPoint(nx, ny)
}

private fun detectCropHandle(
    touch: Offset,
    imageBounds: Rect,
    cropRect: NormalizedCropRect,
): CropDragHandle? {
    val l = imageBounds.left + cropRect.left * imageBounds.width
    val t = imageBounds.top + cropRect.top * imageBounds.height
    val r = imageBounds.left + cropRect.right * imageBounds.width
    val b = imageBounds.top + cropRect.bottom * imageBounds.height
    val hitRadius = 64f

    fun near(x: Float, y: Float): Boolean =
        abs(touch.x - x) <= hitRadius && abs(touch.y - y) <= hitRadius

    return when {
        near(l, t) -> CropDragHandle.TOP_LEFT
        near(r, t) -> CropDragHandle.TOP_RIGHT
        near(l, b) -> CropDragHandle.BOTTOM_LEFT
        near(r, b) -> CropDragHandle.BOTTOM_RIGHT
        touch.x in l..r && touch.y in t..b -> CropDragHandle.MOVE
        else -> null
    }
}

private fun decodeSampledBitmap(bytes: ByteArray, maxDimension: Int): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

    var sampleSize = 1
    while (max(bounds.outWidth / sampleSize, bounds.outHeight / sampleSize) > maxDimension) {
        sampleSize *= 2
    }
    val decodeOpts = BitmapFactory.Options().apply {
        inSampleSize = sampleSize
        inPreferredConfig = Bitmap.Config.ARGB_8888
    }
    return BitmapFactory.decodeByteArray(bytes, 0, bytes.size, decodeOpts)
}

private fun applyBitmapTransform(
    source: Bitmap,
    rotationDegrees: Int,
    flipHorizontal: Boolean,
    flipVertical: Boolean,
): Bitmap {
    if (rotationDegrees == 0 && !flipHorizontal && !flipVertical) {
        return source
    }
    val matrix = Matrix().apply {
        val sx = if (flipHorizontal) -1f else 1f
        val sy = if (flipVertical) -1f else 1f
        postScale(sx, sy, source.width / 2f, source.height / 2f)
        if (rotationDegrees != 0) {
            postRotate(rotationDegrees.toFloat())
        }
    }
    return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
}

private fun renderEditedPhotoToCache(
    context: Context,
    role: PhotoRole,
    transformedBitmap: Bitmap,
    cropRect: NormalizedCropRect,
    strokes: List<PhotoBrushStroke>,
): Result<Pair<String, ByteArray>> = runCatching {
    val working = transformedBitmap.copy(Bitmap.Config.ARGB_8888, true)
    val canvas = AndroidCanvas(working)
    val minDim = min(working.width, working.height).toFloat()

    strokes.forEach { stroke ->
        if (stroke.points.isEmpty()) return@forEach
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = stroke.colorArgb.toInt()
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
            strokeWidth = max(5f, minDim * stroke.strokeWidthRatio)
        }
        if (stroke.points.size == 1) {
            val pt = stroke.points.first()
            paint.style = Paint.Style.FILL
            canvas.drawCircle(
                pt.x * working.width,
                pt.y * working.height,
                paint.strokeWidth / 2f,
                paint,
            )
        } else {
            val path = AndroidPath().apply {
                val first = stroke.points.first()
                moveTo(first.x * working.width, first.y * working.height)
                for (i in 1 until stroke.points.size) {
                    val pt = stroke.points[i]
                    lineTo(pt.x * working.width, pt.y * working.height)
                }
            }
            canvas.drawPath(path, paint)
        }
    }

    val safeCrop = cropRect.clamped()
    val cropX = (safeCrop.left * working.width).roundToInt().coerceIn(0, working.width - 1)
    val cropY = (safeCrop.top * working.height).roundToInt().coerceIn(0, working.height - 1)
    val cropW = ((safeCrop.right - safeCrop.left) * working.width).roundToInt()
        .coerceIn(1, working.width - cropX)
    val cropH = ((safeCrop.bottom - safeCrop.top) * working.height).roundToInt()
        .coerceIn(1, working.height - cropY)

    val cropped = Bitmap.createBitmap(working, cropX, cropY, cropW, cropH)
    if (cropped !== working) {
        working.recycle()
    }

    val outputStream = ByteArrayOutputStream()
    cropped.compress(Bitmap.CompressFormat.JPEG, 88, outputStream)
    val jpegBytes = outputStream.toByteArray()
    cropped.recycle()

    val cacheFile = File(
        context.cacheDir,
        "preluv_edit_${role.dbValue}_${System.currentTimeMillis()}.jpg",
    )
    FileOutputStream(cacheFile).use { it.write(jpegBytes) }

    Uri.fromFile(cacheFile).toString() to jpegBytes
}
