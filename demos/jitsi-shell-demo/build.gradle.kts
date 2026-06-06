plugins {
    id("dev.tamboui.demo-project")
}

description = "Non-browser Jitsi room shell demo for TamboUI"

demo {
    displayName = "Jitsi Room Shell"
    tags = setOf("jitsi", "meeting", "chat", "participants", "toolkit", "demo")
}

dependencies {
    implementation(projects.tambouiToolkit)
}

application {
    mainClass = "dev.tamboui.demo.jitsi.JitsiShellDemo"
}
