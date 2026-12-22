// Top-level build file
plugins {
    alias(libs.plugins.android.application) apply false

    // KSP untuk Room Database
    id("com.google.devtools.ksp") version "2.3.4" apply false
}
