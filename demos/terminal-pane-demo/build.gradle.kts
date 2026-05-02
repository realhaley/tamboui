plugins {
    id("dev.tamboui.demo-project")
}

description = "Demonstrates the terminal pane scaffold with an in-memory emulator"

demo {
    displayName = "Terminal Pane Demo"
    tags = setOf("terminal", "toolkit", "demo")
}

dependencies {
    implementation(projects.tambouiToolkit)
    implementation(projects.tambouiTerminal)
}

application {
    mainClass = "dev.tamboui.demo.TerminalPaneDemo"
}
