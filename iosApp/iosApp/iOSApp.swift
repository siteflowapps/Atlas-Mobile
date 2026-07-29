import SwiftUI
import ComposeApp

@main
struct AtlasApp: App {

    init() {
        KoinInitializer().start(
            platformModules: [IosPlatformModuleKt.iosPlatformModule]
        )
    }

    var body: some Scene {
        WindowGroup {
            ContentView()
        }
    }
}