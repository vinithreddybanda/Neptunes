package com.vinithreddybanda.neptune.core.player

import android.content.ComponentName
import android.content.Context
import androidx.media3.session.MediaController
import androidx.media3.session.SessionToken
import com.google.common.util.concurrent.ListenableFuture

class PlaybackControllerConnection(context: Context) {
    private val appContext = context.applicationContext
    private val token = SessionToken(
        appContext,
        ComponentName(appContext, NeptunePlaybackService::class.java)
    )

    val controllerFuture: ListenableFuture<MediaController> =
        MediaController.Builder(appContext, token).buildAsync()

    fun release() {
        MediaController.releaseFuture(controllerFuture)
    }
}
