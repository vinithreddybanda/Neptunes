package com.vinithreddybanda.neptune

import android.app.Application

class NeptuneApplication : Application() {
    val services: NeptuneServiceGraph by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
        NeptuneServiceGraph(this)
    }
}
