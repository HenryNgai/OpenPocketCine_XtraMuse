import Foundation
import OpenCineDJIApple

private let isXtraMuseBuild = Bundle.main.object(forInfoDictionaryKey: "CameraProfile") as? String == "xtraMuse"

func acceptsCameraProfile(_ camera: DjiAppleSighting) -> Bool {
    guard isXtraMuseBuild else { return true }
    return camera.model.datalinkPort == 10004 && !camera.model.tcpPoke
        && (camera.modelId == 0x0020 || camera.name.localizedCaseInsensitiveContains("muse")
            || camera.model.name.localizedCaseInsensitiveContains("muse"))
}
