package com.example.bkdiagnostic.lab

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Yêu cầu mở thẳng 1 sub-view của Diagnostic hub từ panel Lab
 * ("HUB" | "RAW_MONITOR" | "ACTIVE_TEST") khi hub đang mở sẵn.
 */
object LabToolNavigator {
    const val HUB = "HUB"
    const val RAW_MONITOR = "RAW_MONITOR"
    const val ACTIVE_TEST = "ACTIVE_TEST"

    /** Xe dùng cho trạm thực hành (bench Ford Ranger). */
    const val BRAND = "ford"
    const val MODEL = "ranger"

    private val _requests = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val requests: SharedFlow<String> = _requests.asSharedFlow()

    fun request(view: String) { _requests.tryEmit(view) }
}
