rootProject.name = "yggraSpawnProtection"

include(
    "common",
    "wg6",
    "wg7",
    "plugin"
)

project(":wg6").projectDir = file("impl/wg6")
project(":wg7").projectDir = file("impl/wg7")