package com.example.core.util

import android.content.Context
import android.util.AttributeSet
import android.widget.VideoView

class CenterCropVideoView(context: Context, attrs: AttributeSet? = null) :
    VideoView(context, attrs) {

    private var videoWidth = 0
    private var videoHeight = 0

    fun setVideoSize(width: Int, height: Int) {
        videoWidth = width
        videoHeight = height
        requestLayout()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        if (videoWidth <= 0 || videoHeight <= 0) {
            super.onMeasure(widthMeasureSpec, heightMeasureSpec)
            return
        }
        val viewWidth = getDefaultSize(videoWidth, widthMeasureSpec)
        val viewHeight = getDefaultSize(videoHeight, heightMeasureSpec)
        val scale = maxOf(
            viewWidth.toFloat() / videoWidth,
            viewHeight.toFloat() / videoHeight
        )
        setMeasuredDimension((videoWidth * scale).toInt(), (videoHeight * scale).toInt())
    }
}
