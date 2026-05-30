plugins {
    id("dev.tamboui.demo-project")
}

description = "Terminalcam-style demo showcasing live image rendering in TamboUI"

demo {
    displayName = "TerminalCam"
    tags = setOf("camera", "image", "terminal", "demo", "interactive", "tamboui")
}

java {
    sourceCompatibility = JavaVersion.VERSION_1_8
    targetCompatibility = JavaVersion.VERSION_1_8
}

dependencies {
    implementation(projects.tambouiImage)
    implementation(projects.tambouiWidgets)
}

application {
    mainClass.set("dev.tamboui.demo.terminalcam.TerminalCamDemo")
}
