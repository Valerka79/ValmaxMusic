package com.metrolist.android.widget

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path

internal enum class ValmaxMiniMode {
    BT,
    SPEAKER,
}

internal object ValmaxMiniRenderer {

    fun render(
        mode: ValmaxMiniMode,
        isPlaying: Boolean,
        duration: Long,
        position: Long,
        ringColor: Int = Color.rgb(0, 188, 212),
    ): Bitmap {
        val bitmap = Bitmap.createBitmap(
            192, 192, Bitmap.Config.ARGB_8888
        )

        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)

        paint.color = Color.rgb(32, 32, 32)
        canvas.drawCircle(96f, 96f, 92f, paint)

        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 8f
        paint.strokeCap = Paint.Cap.ROUND
        paint.color = Color.rgb(65, 65, 65)

        canvas.drawCircle(96f, 96f, 82f, paint)

        val progress =
            if (duration > 0)
                (position.toDouble() / duration)
                    .coerceIn(0.0, 1.0).toFloat()
            else 0f

        paint.color = ringColor

        if (progress > 0f) {
            canvas.drawArc(
                14f, 14f, 178f, 178f,
                -90f, 360f * progress,
                false, paint
            )
        }

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE

        if (isPlaying) {
            canvas.drawRoundRect(
                73f, 59f, 88f, 117f,
                3f, 3f, paint
            )
            canvas.drawRoundRect(
                104f, 59f, 119f, 117f,
                3f, 3f, paint
            )
        } else {
            val path = Path().apply {
                moveTo(77f, 57f)
                lineTo(126f, 88f)
                lineTo(77f, 119f)
                close()
            }
            canvas.drawPath(path, paint)
        }

        paint.color = ringColor
        paint.strokeWidth = 4f
        paint.strokeJoin = Paint.Join.ROUND

        if (mode == ValmaxMiniMode.BT) {
            paint.style = Paint.Style.STROKE

            val path = Path().apply {
                moveTo(96f, 131f)
                lineTo(105f, 139f)
                lineTo(87f, 153f)
                moveTo(87f, 139f)
                lineTo(105f, 153f)
                lineTo(96f, 161f)
                close()
            }

            canvas.drawPath(path, paint)
        } else {
            paint.style = Paint.Style.FILL

            val path = Path().apply {
                moveTo(81f, 140f)
                lineTo(90f, 140f)
                lineTo(100f, 132f)
                lineTo(100f, 160f)
                lineTo(90f, 152f)
                lineTo(81f, 152f)
                close()
            }

            canvas.drawPath(path, paint)

            paint.style = Paint.Style.STROKE

            canvas.drawArc(
                92f, 135f, 116f, 157f,
                -60f, 120f, false, paint
            )
        }

        return bitmap
    }
}
