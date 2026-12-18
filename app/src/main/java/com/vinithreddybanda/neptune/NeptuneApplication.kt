package com.vinithreddybanda.neptune

import android.app.Application
import coil3.ImageLoader
import coil3.SingletonImageLoader
import coil3.disk.DiskCache
import coil3.memory.MemoryCache
import okio.Path.Companion.toOkioPath

class NeptuneApplication : Application() {
    val services: NeptuneServiceGraph by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        NeptuneServiceGraph(this)
    }

    override fun onCreate() {
        super.onCreate()
        SingletonImageLoader.setSafe {
            ImageLoader.Builder(this)
                .memoryCache {
                    MemoryCache.Builder()
                        .maxSizePercent(this, 0.20)
                        .build()
                }
                .diskCache {
                    DiskCache.Builder()
                        .directory(cacheDir.resolve("neptune_artwork").toOkioPath())
                        .maxSizePercent(0.03)
                        .build()
                }
                .build()
        }
    }
}
