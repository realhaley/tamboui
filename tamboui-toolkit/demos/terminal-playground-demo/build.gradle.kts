plugins {
    id("dev.tamboui.demo-project")
}

description = "Draggable multi-terminal playground demo"

demo {
    displayName = "Terminal Playground Demo"
    tags = setOf("terminal", "toolkit", "drag", "floating", "demo")
}

dependencies {
    implementation(projects.tambouiToolkit)
}

application {
    mainClass = "dev.tamboui.demo.TerminalPlaygroundDemo"
}
