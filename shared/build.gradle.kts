import org.jetbrains.kotlin.gradle.plugin.mpp.export.SwiftExportVisibility
import org.jetbrains.kotlin.gradle.swiftexport.ExperimentalSwiftExportDsl

plugins {
    alias(libs.plugins.kotlinMultiplatform)
}

kotlin {
    // Android Studio 上での高速なテスト・デバッグ実行用
    jvm()

    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            // 依存グラフ上のモジュール（:domain）は自動的に Swift export 対象になる
            // ※ 旧DSLでは swiftExport { export(project(":domain")) {} } の明示記述が必要だった
            api(project(":domain"))
        }
        commonTest.dependencies {
            implementation(kotlin("test"))
        }
    }

    // =========================================================================
    // Kotlin 2.5.0-RC2 (Beta) 新 Swift export Gradle DSL
    //
    // 【旧DSLとの主な変更点】
    // 1. エントリポイント: swiftExport { ... }         -> export { swift { ... } }
    // 2. パッケージ展開  : flattenPackage = "..."      -> rootPackage = "..."
    // 3. サブモジュール  : export(project(":domain"))  -> 依存関係から自動エクスポート（明示不要）
    // 4. 依存設定の上書き: xcodeIntegration { configure(...) { ... } }
    // =========================================================================
    export {
        @OptIn(ExperimentalSwiftExportDsl::class)
        swift {
            moduleName = "Shared"
            rootPackage = "dev.droidkaigi.swiftexport.shared" // 旧: flattenPackage

            // Xcode ビルド連携（embedSwiftExportForXcode タスクを登録）
            xcodeIntegration {
                // 依存モジュール側の設定を上書きしたい場合のみ記述（不要なら空ブロックでOK）
                configure(project(":domain")) {
                    // 公開範囲の制御（EXPOSED / HIDDEN）などを依存先ごとに上書き可能
                    visibility = SwiftExportVisibility.EXPOSED
                }
            }
        }
    }
}

