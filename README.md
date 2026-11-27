# kmp-swift-export-beta-sandbox

DroidKaigi.collect #32 (2026 Recap) 5分LT向けの、**Kotlin 2.5.0-RC2** で Beta 昇格した **Swift export** と新 Gradle DSL を検証・実演するための最小構成 KMP マルチモジュールデモプロジェクトです。

## 検証ポイント（Kotlin 2.5.0-RC2 新 Swift export Gradle DSL）

1. **エントリポイントの変更**: `swiftExport {}` → `export { swift {} }`
2. **パッケージ展開プロパティの変更**: `flattenPackage` → `rootPackage`
3. **依存モジュールの自動エクスポート**: `export(project(":domain")) {}` の明示記述が不要に
4. **依存設定の上書き**: `xcodeIntegration { configure(...) {} }`

## モジュール構成

- [`:domain`](domain/build.gradle.kts) — サブモジュール（自動エクスポート検証用。データモデルと簡単な集計ロジック）
- [`:shared`](shared/build.gradle.kts) — メインのエクスポート対象モジュール（新 Swift export DSL ＋ `commonTest`）
- [`iosApp`](iosApp/iosApp/ContentView.swift) — SwiftUI の最小サンプルアプリ（`import Shared` / `import Domain` で直接呼び出し）
- [`docs/slides.md`](docs/slides.md) — 5分LT用スライド（Marp 形式・編集元）
- [`docs/slides.html`](docs/slides.html) — ビルド済みスライド（ブラウザでそのままプレゼン可能）

## 動作環境

- **Kotlin**: `2.5.0-RC2`
- **Gradle**: `9.3.0`（Gradle Wrapper 同梱）
- **JDK**: 17 以上（検証環境: OpenJDK 21）
- **Xcode**: 16 以上（検証環境: Xcode 26.6 / `IPHONEOS_DEPLOYMENT_TARGET = 18.0`）

## ビルド・デバッグ・動作確認手順

### 1. Android Studio で Kotlin コードをデバッグ実行

- プロジェクトを Android Studio で開く
- [`RecapShowcaseTest.kt`](shared/src/commonTest/kotlin/dev/droidkaigi/swiftexport/shared/RecapShowcaseTest.kt) を開き、[`RecapShowcase.kt`](shared/src/commonMain/kotlin/dev/droidkaigi/swiftexport/shared/RecapShowcase.kt) や [`SessionSummary.kt`](domain/src/commonMain/kotlin/dev/droidkaigi/swiftexport/domain/SessionSummary.kt) にブレークポイントを置いてガターの **Debug** ボタンから JVM 上で即座にステップ実行できます
- **Kotlin Multiplatform プラグイン** を導入している場合は、`Run/Debug Configurations` に **iOS Application**（`iosApp/iosApp.xcodeproj`）を追加することで、Android Studio から iOS Simulator 上の Kotlin コードもデバッグ可能です

コマンドラインからテストを実行する場合：

```bash
./gradlew :shared:jvmTest :shared:iosSimulatorArm64Test
```

### 2. iOS アプリのビルド・実行（Xcode）

1. `iosApp/iosApp.xcodeproj` を Xcode で開く
2. iOS Simulator を選択して Run（`Cmd + R`）
   - ビルドフェーズの Run Script で `./gradlew :shared:embedSwiftExportForXcode` が実行されます

## LT スライド（Marp）の編集・ビルド

[`docs/slides.md`](docs/slides.md)（本文）と [`docs/theme/droidkaigi-pop-dark.css`](docs/theme/droidkaigi-pop-dark.css)（ダークモード＆ポップ配色テーマ）を直接編集して、以下のコマンドで再ビルドできます。

```bash
# HTML ビルド（ブラウザで開いてそのまま発表可能）
npx @marp-team/marp-cli@latest docs/slides.md --theme-set docs/theme/droidkaigi-pop-dark.css --allow-local-files --html -o docs/slides.html

# ライブプレビュー（編集しながらリアルタイム確認）
npx @marp-team/marp-cli@latest -s docs/ --theme-set docs/theme/droidkaigi-pop-dark.css --html
```

## 参考

- [What's new in Kotlin 2.5.0-RC2（Kotlin 公式ドキュメント）](https://kotlinlang.org/docs/whatsnew-eap.html) / [GitHub Release v2.5.0-RC2](https://github.com/JetBrains/kotlin/releases/tag/v2.5.0-RC2)
- [Inside of Swift Export - KotlinとSwiftを繋ぐ新しい仕組み / Kotlin Fest 2025（giginet さん）](https://www.youtube.com/watch?v=SExOMqrxJ4Y)（[プロポーザル](https://fortee.jp/kotlin-fest-2025/proposal/36866307-c3ca-4cca-b1e4-f0259f293b5f)）
- [Aetherius | Mobile App Development Company（YouTube）](https://www.youtube.com/@AetheriusTech)
