import org.jetbrains.kotlin.gradle.swiftexport.ExperimentalSwiftExportDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

kotlin {
    // Android Studio 上での高速なテスト・デバッグ実行用
    jvm()

    iosArm64()
    iosSimulatorArm64()

    // =========================================================================
    // サブモジュール側で自身の Swift export 設定（moduleName / rootPackage）を定義
    // 依存元の :shared から自動的に解決されるため、:shared 側での明示的な
    // export(project(":domain")) { ... } は不要になる
    // =========================================================================
    export {
        @OptIn(ExperimentalSwiftExportDsl::class)
        swift {
            moduleName = "Domain"
            rootPackage = "dev.droidkaigi.swiftexport.domain" // 旧: flattenPackage
        }
    }
}

