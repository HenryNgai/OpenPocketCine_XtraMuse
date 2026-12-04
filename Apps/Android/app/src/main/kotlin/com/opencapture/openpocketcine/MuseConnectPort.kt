package com.opencapture.openpocketcine

import com.opencapture.opencine.dji.DjiConnectPort
import com.opencapture.opencine.vocabulary.FoundCamera
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

internal fun acceptsCameraProfile(camera: FoundCamera): Boolean =
    !BuildConfig.XTRA_MUSE_BUILD ||
        (camera.model.datalinkPort == 10004 && !camera.model.tcpPoke &&
            (camera.modelId == 0x0020 || camera.name.contains("muse", ignoreCase = true) ||
                camera.model.name.contains("muse", ignoreCase = true)))

internal class MuseConnectPort(
    private val port: DjiConnectPort,
    private val scope: CoroutineScope,
) : DjiConnectPort by port {
    override val found = port.found.map { cameras -> cameras.filter(::acceptsCameraProfile) }
        .stateIn(scope, SharingStarted.Eagerly, port.found.value.filter(::acceptsCameraProfile))
    private var reconnectJob: Job? = null

    override fun reconnect(id: String) {
        reconnectJob?.cancel()
        if (port.found.value.any { it.id == id && acceptsCameraProfile(it) }) {
            port.reconnect(id)
            return
        }
        port.startScan()
        reconnectJob = scope.launch {
            port.found.first { cameras -> cameras.any { it.id == id && acceptsCameraProfile(it) } }
            port.reconnect(id)
        }
    }

    override fun disconnect() {
        reconnectJob?.cancel()
        port.disconnect()
    }
}
