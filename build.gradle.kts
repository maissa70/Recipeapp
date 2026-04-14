// Top-level build file where you can add configuration options common to all sub-projects/modules.
plugins {
    alias(libs.plugins.android.application) apply false
    // si dans ton projet tu as aussi ces alias, laisse-les (sinon commente-les) :
    // alias(libs.plugins.android.library) apply false
    // alias(libs.plugins.kotlin.android) apply false

    // Plugin Google Services pour Firebase
    id("com.google.gms.google-services") version "4.4.4" apply false
}