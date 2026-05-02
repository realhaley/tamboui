plugins {
    id("dev.tamboui.java-library")
}

description = "JLine-backed terminal session provider for TamboUI"

dependencies {
    api(projects.tambouiTerminal)
    api(libs.jline)
}
