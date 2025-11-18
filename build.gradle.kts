// Top-level build file where you can add configuration options common to all sub-projects/modules.

plugins {
    // keep your existing aliases (if you use version catalog)
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false

    alias(libs.plugins.hilt) apply false
    alias(libs.plugins.android.dynamic.feature) apply false
}


