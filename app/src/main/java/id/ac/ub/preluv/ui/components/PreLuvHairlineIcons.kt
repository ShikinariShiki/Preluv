package id.ac.ub.preluv.ui.components

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

/**
 * Unified 1.35f hairline stroke icon set inspired by @hairline/icons.
 * Every glyph sits on a 24x24 optical grid with round caps and joins.
 */
object PreLuvHairlineIcons {
    private const val STROKE_WIDTH = 1.35f
    private val StrokeBrush = SolidColor(Color.Black)

    val Compass: ImageVector by lazy {
        hairlineIcon("Compass") {
            strokePath {
                // Outer ring centered at (12, 12), r = 9
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, true, true, 3f, 12f)
                arcTo(9f, 9f, 0f, true, true, 21f, 12f)
                close()
            }
            strokePath {
                // Compass needle diamond
                moveTo(15.6f, 8.4f)
                lineTo(13.8f, 13.8f)
                lineTo(8.4f, 15.6f)
                lineTo(10.2f, 10.2f)
                close()
            }
        }
    }

    val Message: ImageVector by lazy {
        hairlineIcon("Message") {
            strokePath {
                moveTo(20.5f, 11.5f)
                curveTo(20.5f, 15.64f, 16.7f, 19f, 12f, 19f)
                curveTo(10.65f, 19f, 9.38f, 18.72f, 8.25f, 18.22f)
                lineTo(4f, 19.5f)
                lineTo(5.15f, 15.95f)
                curveTo(4.11f, 14.69f, 3.5f, 13.16f, 3.5f, 11.5f)
                curveTo(3.5f, 7.36f, 7.3f, 4f, 12f, 4f)
                curveTo(16.7f, 4f, 20.5f, 7.36f, 20.5f, 11.5f)
                close()
            }
        }
    }

    val PlusCircle: ImageVector by lazy {
        hairlineIcon("PlusCircle") {
            strokePath {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, true, true, 3f, 12f)
                arcTo(9f, 9f, 0f, true, true, 21f, 12f)
                close()
            }
            strokePath {
                moveTo(12f, 8.25f)
                lineTo(12f, 15.75f)
                moveTo(8.25f, 12f)
                lineTo(15.75f, 12f)
            }
        }
    }

    val User: ImageVector by lazy {
        hairlineIcon("User") {
            strokePath {
                moveTo(15.75f, 7.75f)
                arcTo(3.75f, 3.75f, 0f, true, true, 8.25f, 7.75f)
                arcTo(3.75f, 3.75f, 0f, true, true, 15.75f, 7.75f)
                close()
            }
            strokePath {
                moveTo(4.75f, 19.75f)
                curveTo(5.45f, 16.5f, 8.35f, 14.5f, 12f, 14.5f)
                curveTo(15.65f, 14.5f, 18.55f, 16.5f, 19.25f, 19.75f)
            }
        }
    }

    val Shield: ImageVector by lazy {
        hairlineIcon("Shield") {
            strokePath {
                moveTo(12f, 3.25f)
                lineTo(19f, 6f)
                lineTo(19f, 11.5f)
                curveTo(19f, 16.1f, 15.95f, 19.35f, 12f, 20.75f)
                curveTo(8.05f, 19.35f, 5f, 16.1f, 5f, 11.5f)
                lineTo(5f, 6f)
                close()
            }
            strokePath {
                moveTo(9.4f, 12.1f)
                lineTo(11.15f, 13.85f)
                lineTo(14.85f, 10.15f)
            }
        }
    }

    val Heart: ImageVector by lazy {
        hairlineIcon("Heart") {
            strokePath {
                moveTo(12f, 19.75f)
                curveTo(12f, 19.75f, 4.25f, 14.8f, 4.25f, 9.45f)
                curveTo(4.25f, 6.75f, 6.35f, 4.75f, 8.9f, 4.75f)
                curveTo(10.35f, 4.75f, 11.45f, 5.45f, 12f, 6.55f)
                curveTo(12.55f, 5.45f, 13.65f, 4.75f, 15.1f, 4.75f)
                curveTo(17.65f, 4.75f, 19.75f, 6.75f, 19.75f, 9.45f)
                curveTo(19.75f, 14.8f, 12f, 19.75f, 12f, 19.75f)
                close()
            }
        }
    }

    val HeartFilled: ImageVector by lazy {
        hairlineIcon("HeartFilled") {
            path(
                fill = StrokeBrush,
                stroke = StrokeBrush,
                strokeLineWidth = STROKE_WIDTH,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathFillType = PathFillType.NonZero,
            ) {
                moveTo(12f, 19.75f)
                curveTo(12f, 19.75f, 4.25f, 14.8f, 4.25f, 9.45f)
                curveTo(4.25f, 6.75f, 6.35f, 4.75f, 8.9f, 4.75f)
                curveTo(10.35f, 4.75f, 11.45f, 5.45f, 12f, 6.55f)
                curveTo(12.55f, 5.45f, 13.65f, 4.75f, 15.1f, 4.75f)
                curveTo(17.65f, 4.75f, 19.75f, 6.75f, 19.75f, 9.45f)
                curveTo(19.75f, 14.8f, 12f, 19.75f, 12f, 19.75f)
                close()
            }
        }
    }

    val Search: ImageVector by lazy {
        hairlineIcon("Search") {
            strokePath {
                moveTo(17.5f, 10.75f)
                arcTo(6.75f, 6.75f, 0f, true, true, 4f, 10.75f)
                arcTo(6.75f, 6.75f, 0f, true, true, 17.5f, 10.75f)
                close()
            }
            strokePath {
                moveTo(15.65f, 15.65f)
                lineTo(20f, 20f)
            }
        }
    }

    val Sliders: ImageVector by lazy {
        hairlineIcon("Sliders") {
            strokePath {
                moveTo(4f, 6.5f)
                lineTo(13.5f, 6.5f)
                moveTo(17.5f, 6.5f)
                lineTo(20f, 6.5f)
                moveTo(17.5f, 6.5f)
                arcTo(2f, 2f, 0f, true, true, 13.5f, 6.5f)
                arcTo(2f, 2f, 0f, true, true, 17.5f, 6.5f)
            }
            strokePath {
                moveTo(4f, 12f)
                lineTo(7f, 12f)
                moveTo(11f, 12f)
                lineTo(20f, 12f)
                moveTo(11f, 12f)
                arcTo(2f, 2f, 0f, true, true, 7f, 12f)
                arcTo(2f, 2f, 0f, true, true, 11f, 12f)
            }
            strokePath {
                moveTo(4f, 17.5f)
                lineTo(14.5f, 17.5f)
                moveTo(18.5f, 17.5f)
                lineTo(20f, 17.5f)
                moveTo(18.5f, 17.5f)
                arcTo(2f, 2f, 0f, true, true, 14.5f, 17.5f)
                arcTo(2f, 2f, 0f, true, true, 18.5f, 17.5f)
            }
        }
    }

    val Bell: ImageVector by lazy {
        hairlineIcon("Bell") {
            strokePath {
                moveTo(6.5f, 10.25f)
                curveTo(6.5f, 7.2f, 8.95f, 4.75f, 12f, 4.75f)
                curveTo(15.05f, 4.75f, 17.5f, 7.2f, 17.5f, 10.25f)
                lineTo(17.5f, 14.5f)
                lineTo(19.25f, 17f)
                lineTo(4.75f, 17f)
                lineTo(6.5f, 14.5f)
                close()
            }
            strokePath {
                moveTo(9.75f, 17.5f)
                curveTo(10.1f, 18.8f, 10.95f, 19.75f, 12f, 19.75f)
                curveTo(13.05f, 19.75f, 13.9f, 18.8f, 14.25f, 17.5f)
            }
        }
    }

    val Lock: ImageVector by lazy {
        hairlineIcon("Lock") {
            strokePath {
                moveTo(7f, 10.5f)
                lineTo(17f, 10.5f)
                curveTo(18.1f, 10.5f, 19f, 11.4f, 19f, 12.5f)
                lineTo(19f, 18.25f)
                curveTo(19f, 19.35f, 18.1f, 20.25f, 17f, 20.25f)
                lineTo(7f, 20.25f)
                curveTo(5.9f, 20.25f, 5f, 19.35f, 5f, 18.25f)
                lineTo(5f, 12.5f)
                curveTo(5f, 11.4f, 5.9f, 10.5f, 7f, 10.5f)
                close()
            }
            strokePath {
                moveTo(8.5f, 10.5f)
                lineTo(8.5f, 7.75f)
                curveTo(8.5f, 5.8f, 10.05f, 4.25f, 12f, 4.25f)
                curveTo(13.95f, 4.25f, 15.5f, 5.8f, 15.5f, 7.75f)
                lineTo(15.5f, 10.5f)
            }
        }
    }

    val Globe: ImageVector by lazy {
        hairlineIcon("Globe") {
            strokePath {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, true, true, 3f, 12f)
                arcTo(9f, 9f, 0f, true, true, 21f, 12f)
                close()
            }
            strokePath {
                moveTo(3.4f, 12f)
                lineTo(20.6f, 12f)
                moveTo(12f, 3f)
                curveTo(14.5f, 5.45f, 15.75f, 8.55f, 15.75f, 12f)
                curveTo(15.75f, 15.45f, 14.5f, 18.55f, 12f, 21f)
                curveTo(9.5f, 18.55f, 8.25f, 15.45f, 8.25f, 12f)
                curveTo(8.25f, 8.55f, 9.5f, 5.45f, 12f, 3f)
                close()
            }
        }
    }

    val Sun: ImageVector by lazy {
        hairlineIcon("Sun") {
            strokePath {
                moveTo(16f, 12f)
                arcTo(4f, 4f, 0f, true, true, 8f, 12f)
                arcTo(4f, 4f, 0f, true, true, 16f, 12f)
                close()
            }
            strokePath {
                moveTo(12f, 3f)
                lineTo(12f, 5f)
                moveTo(12f, 19f)
                lineTo(12f, 21f)
                moveTo(3f, 12f)
                lineTo(5f, 12f)
                moveTo(19f, 12f)
                lineTo(21f, 12f)
                moveTo(5.64f, 5.64f)
                lineTo(7.05f, 7.05f)
                moveTo(16.95f, 16.95f)
                lineTo(18.36f, 18.36f)
                moveTo(18.36f, 5.64f)
                lineTo(16.95f, 7.05f)
                moveTo(7.05f, 16.95f)
                lineTo(5.64f, 18.36f)
            }
        }
    }

    val Moon: ImageVector by lazy {
        hairlineIcon("Moon") {
            strokePath {
                moveTo(19.5f, 14.2f)
                arcTo(7.5f, 7.5f, 0f, true, true, 9.8f, 4.5f)
                arcTo(6.1f, 6.1f, 0f, false, false, 19.5f, 14.2f)
                close()
            }
        }
    }

    val Calendar: ImageVector by lazy {
        hairlineIcon("Calendar") {
            strokePath {
                moveTo(6f, 5.5f)
                lineTo(18f, 5.5f)
                curveTo(19.1f, 5.5f, 20f, 6.4f, 20f, 7.5f)
                lineTo(20f, 18f)
                curveTo(20f, 19.1f, 19.1f, 20f, 18f, 20f)
                lineTo(6f, 20f)
                curveTo(4.9f, 20f, 4f, 19.1f, 4f, 18f)
                lineTo(4f, 7.5f)
                curveTo(4f, 6.4f, 4.9f, 5.5f, 6f, 5.5f)
                close()
            }
            strokePath {
                moveTo(8f, 3.5f)
                lineTo(8f, 6.5f)
                moveTo(16f, 3.5f)
                lineTo(16f, 6.5f)
                moveTo(4f, 10f)
                lineTo(20f, 10f)
            }
        }
    }

    val HelpCircle: ImageVector by lazy {
        hairlineIcon("HelpCircle") {
            strokePath {
                moveTo(21f, 12f)
                arcTo(9f, 9f, 0f, true, true, 3f, 12f)
                arcTo(9f, 9f, 0f, true, true, 21f, 12f)
                close()
            }
            strokePath {
                moveTo(9.4f, 9.35f)
                curveTo(9.65f, 8.15f, 10.7f, 7.35f, 12f, 7.35f)
                curveTo(13.5f, 7.35f, 14.65f, 8.3f, 14.65f, 9.65f)
                curveTo(14.65f, 11.05f, 13.4f, 11.6f, 12.55f, 12.2f)
                curveTo(12.15f, 12.5f, 12f, 12.85f, 12f, 13.5f)
                moveTo(12f, 16.6f)
                lineTo(12.01f, 16.6f)
            }
        }
    }

    val ChevronRight: ImageVector by lazy {
        hairlineIcon("ChevronRight") {
            strokePath {
                moveTo(9.5f, 6f)
                lineTo(15.5f, 12f)
                lineTo(9.5f, 18f)
            }
        }
    }

    val ArrowLeft: ImageVector by lazy {
        hairlineIcon("ArrowLeft") {
            strokePath {
                moveTo(19f, 12f)
                lineTo(5f, 12f)
                moveTo(10.75f, 6.25f)
                lineTo(5f, 12f)
                lineTo(10.75f, 17.75f)
            }
        }
    }

    val ArrowRight: ImageVector by lazy {
        hairlineIcon("ArrowRight") {
            strokePath {
                moveTo(5f, 12f)
                lineTo(19f, 12f)
                moveTo(13.25f, 6.25f)
                lineTo(19f, 12f)
                lineTo(13.25f, 17.75f)
            }
        }
    }

    val Check: ImageVector by lazy {
        hairlineIcon("Check") {
            strokePath {
                moveTo(5f, 12.5f)
                lineTo(9.75f, 17.25f)
                lineTo(19.25f, 7.25f)
            }
        }
    }

    val Camera: ImageVector by lazy {
        hairlineIcon("Camera") {
            strokePath {
                moveTo(4f, 8.75f)
                curveTo(4f, 7.65f, 4.9f, 6.75f, 6f, 6.75f)
                lineTo(8.1f, 6.75f)
                lineTo(9.4f, 4.75f)
                lineTo(14.6f, 4.75f)
                lineTo(15.9f, 6.75f)
                lineTo(18f, 6.75f)
                curveTo(19.1f, 6.75f, 20f, 7.65f, 20f, 8.75f)
                lineTo(20f, 17.25f)
                curveTo(20f, 18.35f, 19.1f, 19.25f, 18f, 19.25f)
                lineTo(6f, 19.25f)
                curveTo(4.9f, 19.25f, 4f, 18.35f, 4f, 17.25f)
                close()
            }
            strokePath {
                moveTo(15.25f, 12.8f)
                arcTo(3.25f, 3.25f, 0f, true, true, 8.75f, 12.8f)
                arcTo(3.25f, 3.25f, 0f, true, true, 15.25f, 12.8f)
                close()
            }
        }
    }

    val Crop: ImageVector by lazy {
        hairlineIcon("Crop") {
            strokePath {
                moveTo(7f, 3.5f)
                lineTo(7f, 15.5f)
                curveTo(7f, 16.33f, 7.67f, 17f, 8.5f, 17f)
                lineTo(20.5f, 17f)
            }
            strokePath {
                moveTo(3.5f, 7f)
                lineTo(15.5f, 7f)
                curveTo(16.33f, 7f, 17f, 7.67f, 17f, 8.5f)
                lineTo(17f, 20.5f)
            }
        }
    }

    val RotateCw: ImageVector by lazy {
        hairlineIcon("RotateCw") {
            strokePath {
                moveTo(19.5f, 4.5f)
                lineTo(19.5f, 9.25f)
                lineTo(14.75f, 9.25f)
            }
            strokePath {
                moveTo(19.25f, 9.1f)
                arcTo(7.75f, 7.75f, 0f, true, false, 19.6f, 13.75f)
            }
        }
    }

    val FlipHorizontal: ImageVector by lazy {
        hairlineIcon("FlipHorizontal") {
            strokePath {
                moveTo(12f, 3.75f)
                lineTo(12f, 20.25f)
            }
            strokePath {
                moveTo(8.75f, 7f)
                lineTo(4.25f, 17f)
                lineTo(8.75f, 17f)
                close()
            }
            strokePath {
                moveTo(15.25f, 7f)
                lineTo(19.75f, 17f)
                lineTo(15.25f, 17f)
                close()
            }
        }
    }

    val Brush: ImageVector by lazy {
        hairlineIcon("Brush") {
            strokePath {
                moveTo(18.75f, 4.25f)
                curveTo(19.6f, 5.1f, 19.6f, 6.45f, 18.75f, 7.3f)
                lineTo(11.3f, 14.75f)
                lineTo(9.25f, 12.7f)
                lineTo(16.7f, 5.25f)
                curveTo(17.55f, 4.4f, 17.9f, 3.4f, 18.75f, 4.25f)
                close()
            }
            strokePath {
                moveTo(9.25f, 12.7f)
                curveTo(7.35f, 12.95f, 5.85f, 14.2f, 5.45f, 16.05f)
                curveTo(5.2f, 17.25f, 4.5f, 18.2f, 3.75f, 18.75f)
                curveTo(5.7f, 19.6f, 8.6f, 19.45f, 10.15f, 17.9f)
                curveTo(10.95f, 17.1f, 11.35f, 15.95f, 11.3f, 14.75f)
            }
        }
    }

    val MapPin: ImageVector by lazy {
        hairlineIcon("MapPin") {
            strokePath {
                moveTo(12f, 20.75f)
                curveTo(12f, 20.75f, 18.25f, 15.35f, 18.25f, 10.25f)
                arcTo(6.25f, 6.25f, 0f, true, false, 5.75f, 10.25f)
                curveTo(5.75f, 15.35f, 12f, 20.75f, 12f, 20.75f)
                close()
            }
            strokePath {
                moveTo(14.25f, 10.25f)
                arcTo(2.25f, 2.25f, 0f, true, true, 9.75f, 10.25f)
                arcTo(2.25f, 2.25f, 0f, true, true, 14.25f, 10.25f)
                close()
            }
        }
    }

    val LogOut: ImageVector by lazy {
        hairlineIcon("LogOut") {
            strokePath {
                moveTo(10f, 4.5f)
                lineTo(6.25f, 4.5f)
                curveTo(5.15f, 4.5f, 4.25f, 5.4f, 4.25f, 6.5f)
                lineTo(4.25f, 17.5f)
                curveTo(4.25f, 18.6f, 5.15f, 19.5f, 6.25f, 19.5f)
                lineTo(10f, 19.5f)
            }
            strokePath {
                moveTo(15.25f, 8.25f)
                lineTo(19.5f, 12f)
                lineTo(15.25f, 15.75f)
                moveTo(9.5f, 12f)
                lineTo(19.25f, 12f)
            }
        }
    }

    val Trash: ImageVector by lazy {
        hairlineIcon("Trash") {
            strokePath {
                moveTo(4.5f, 6.75f)
                lineTo(19.5f, 6.75f)
                moveTo(9.25f, 6.75f)
                lineTo(9.25f, 4.75f)
                curveTo(9.25f, 4.2f, 9.7f, 3.75f, 10.25f, 3.75f)
                lineTo(13.75f, 3.75f)
                curveTo(14.3f, 3.75f, 14.75f, 4.2f, 14.75f, 4.75f)
                lineTo(14.75f, 6.75f)
            }
            strokePath {
                moveTo(6.75f, 6.75f)
                lineTo(7.55f, 18.4f)
                curveTo(7.63f, 19.45f, 8.5f, 20.25f, 9.55f, 20.25f)
                lineTo(14.45f, 20.25f)
                curveTo(15.5f, 20.25f, 16.37f, 19.45f, 16.45f, 18.4f)
                lineTo(17.25f, 6.75f)
                moveTo(10.25f, 10.5f)
                lineTo(10.5f, 16.5f)
                moveTo(13.75f, 10.5f)
                lineTo(13.5f, 16.5f)
            }
        }
    }

    val Close: ImageVector by lazy {
        hairlineIcon("Close") {
            strokePath {
                moveTo(6.25f, 6.25f)
                lineTo(17.75f, 17.75f)
                moveTo(17.75f, 6.25f)
                lineTo(6.25f, 17.75f)
            }
        }
    }

    val Eye: ImageVector by lazy {
        hairlineIcon("Eye") {
            strokePath {
                moveTo(3.25f, 12f)
                curveTo(5.25f, 8.2f, 8.3f, 6.25f, 12f, 6.25f)
                curveTo(15.7f, 6.25f, 18.75f, 8.2f, 20.75f, 12f)
                curveTo(18.75f, 15.8f, 15.7f, 17.75f, 12f, 17.75f)
                curveTo(8.3f, 17.75f, 5.25f, 15.8f, 3.25f, 12f)
                close()
            }
            strokePath {
                moveTo(14.5f, 12f)
                arcTo(2.5f, 2.5f, 0f, true, true, 9.5f, 12f)
                arcTo(2.5f, 2.5f, 0f, true, true, 14.5f, 12f)
                close()
            }
        }
    }

    val EyeOff: ImageVector by lazy {
        hairlineIcon("EyeOff") {
            strokePath {
                moveTo(4f, 4f)
                lineTo(20f, 20f)
            }
            strokePath {
                moveTo(10.2f, 6.55f)
                curveTo(10.78f, 6.35f, 11.38f, 6.25f, 12f, 6.25f)
                curveTo(15.7f, 6.25f, 18.75f, 8.2f, 20.75f, 12f)
                curveTo(19.95f, 13.52f, 18.95f, 14.78f, 17.78f, 15.72f)
                moveTo(14.5f, 17.2f)
                curveTo(13.7f, 17.56f, 12.87f, 17.75f, 12f, 17.75f)
                curveTo(8.3f, 17.75f, 5.25f, 15.8f, 3.25f, 12f)
                curveTo(4.25f, 10.1f, 5.55f, 8.65f, 7.1f, 7.7f)
            }
        }
    }

    val Copy: ImageVector by lazy {
        hairlineIcon("Copy") {
            strokePath {
                moveTo(9f, 9f)
                lineTo(18.5f, 9f)
                curveTo(19.33f, 9f, 20f, 9.67f, 20f, 10.5f)
                lineTo(20f, 18.5f)
                curveTo(20f, 19.33f, 19.33f, 20f, 18.5f, 20f)
                lineTo(10.5f, 20f)
                curveTo(9.67f, 20f, 9f, 19.33f, 9f, 18.5f)
                close()
            }
            strokePath {
                moveTo(6.5f, 15f)
                lineTo(5.5f, 15f)
                curveTo(4.67f, 15f, 4f, 14.33f, 4f, 13.5f)
                lineTo(4f, 5.5f)
                curveTo(4f, 4.67f, 4.67f, 4f, 5.5f, 4f)
                lineTo(13.5f, 4f)
                curveTo(14.33f, 4f, 15f, 4.67f, 15f, 5.5f)
                lineTo(15f, 6.5f)
            }
        }
    }

    private fun hairlineIcon(
        name: String,
        block: ImageVector.Builder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = "PreLuvHairline.$name",
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply(block).build()

    private fun ImageVector.Builder.strokePath(block: PathBuilder.() -> Unit) {
        path(
            fill = null,
            stroke = StrokeBrush,
            strokeLineWidth = STROKE_WIDTH,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathFillType = PathFillType.NonZero,
            pathBuilder = block,
        )
    }
}
