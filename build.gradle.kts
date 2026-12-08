
plugins {
    id("com.gtnewhorizons.gtnhconvention")
}
tasks.configureEach {
    if (name.startsWith("spotless") && name.endsWith("Check")) {
        enabled = false
    }
}
