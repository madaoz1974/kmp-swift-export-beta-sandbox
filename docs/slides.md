---
marp: true
theme: droidkaigi-pop-dark
paginate: true
size: 16:9
footer: "DroidKaigi.collect #32 — 2026 Recap | Kotlin 2.5.0-RC2 Swift Export Beta"
---

<!-- _class: lead -->
<!-- _footer: "" -->

<span class="pill pill-droid">DroidKaigi.collect #32</span> <span class="pill pill-kotlin">Kotlin 2.5.0-RC2</span> <span class="pill pill-swift">Swift Export Beta</span>

# Inside of Swift Export (Beta)
## 新 Gradle DSL と生成コードの中身をゆるっと覗いてみた

> Inspired by **giginet** さん「Inside of Swift Export - KotlinとSwiftを繋ぐ新しい仕組み」（Kotlin Fest 2025）

---

<!-- =======================================================================
     ★ 自己紹介スライド（ここを自由に書き換えて使ってください！）
     アイコン画像を置く場合: docs/images/icon.png に保存して下のコメントを外す
     ======================================================================= -->

## 自己紹介

<div class="grid-2">
<div class="card card-droid">

<!-- 画像を入れたい場合は下の1行のコメントを外してください -->
<!-- ![w:140](images/icon.png) -->

### お名前（@your_handle）
- 所属 / 役割：（例：Android / KMP エンジニア）
- SNS / GitHub：`@your_handle`

</div>
<div class="card card-kotlin">

### 2026年のひとこと・最近の関心
- （例：KMP と Swift Export が気になって検証中！）
- （例：普段は Android アプリ開発をしています）
- （例：今日は5分LTなのでゆるく聞いてください🙌）

</div>
</div>

---

## 今日お話しすること

**Kotlin 2.5.0-RC2** には注目のアップデートがたくさん入っています！

<div class="grid-2">
<div class="card card-kotlin">

### Kotlin 2.5.0-RC2 の主要アップデート
- Name-Based Destructuring の Stable 化
- Companion Extensions / Full Value Classes（Experimental）
- KMP の新しい配布形式 `.kar`
- **Swift export（Beta 昇格）& 新 Gradle DSL** ✨

</div>
<div class="card card-droid">

### 今日の5分LTのテーマ
この中から今日は **「Swift export」と新しい Gradle DSL** に絞って、

1. 旧 DSL から何が変わったか
2. **生成コードの中身** はどうなっているか
3. iOS シミュレータで動くところまで

を **検証・実演** します！

</div>
</div>

---

## Swift export って何が嬉しいの？

<div class="grid-2">
<div class="card card-swift">

### これまでの Obj-C Export
- KMP → iOS は **Obj-C ヘッダー経由**
- `enum` / `sealed` / トップレベル関数が不自然
- `Int?` が `KotlinInt?` になりがち
- SKIE 等の外部ツールに頼りがち

</div>
<div class="card card-droid">

### Swift Export（2.5.0-RC2 Beta!）
- Kotlin から **Swift を直接生成**
- Obj-C 制約から解放され自然な Swift API に
- Kotlin Fest 2025 で giginet さんが内部構造を解説
- **2026年ついに Beta 昇格＆DSL刷新！**

</div>
</div>

---

## Kotlin 2.5.0-RC2 (Beta) で Gradle DSL が刷新

| 観点 | 旧 DSL (Deprecated) | 新 DSL (Kotlin 2.5.0-RC2) |
| :--- | :--- | :--- |
| エントリポイント | `swiftExport { ... }` | `export { swift { ... } }` |
| パッケージ展開 | `flattenPackage = "..."` | `rootPackage = "..."` |
| サブモジュール公開 | `export(project(":domain")) {}` を明示 | **依存グラフから自動エクスポート** |
| 依存設定の上書き | モジュールごとに個別指定 | `xcodeIntegration { configure(...) {} }` |

> `:domain` が自身の `moduleName` / `rootPackage` を定義しておけば、`:shared` は `api(project(":domain"))` だけで自動解決！

---

## 実際の `:shared/build.gradle.kts`

```kotlin
kotlin {
    jvm() // Android Studio での高速テスト・デバッグ用
    iosArm64()
    iosSimulatorArm64()

    sourceSets {
        commonMain.dependencies {
            api(project(":domain")) // ← 自動エクスポート対象！
        }
    }

    export {
        @OptIn(ExperimentalSwiftExportDsl::class)
        swift {
            moduleName = "Shared"
            rootPackage = "dev.droidkaigi.swiftexport.shared"
            xcodeIntegration {
                configure(project(":domain")) {
                    visibility = SwiftExportVisibility.EXPOSED // or HIDDEN
                }
            }
        }
    }
}
```

---

## Inside of Swift Export ①：生成される「3点セット」

`embedSwiftExportForXcode` で生成されるのは **`*.swift` / `*.h` / `*.kt`** の 3 ファイル！

<div class="grid-3">
<div class="card card-swift">

### 1. `Shared.swift`
`import Domain` で自動分離！
`KotlinBase` を継承して C 関数を呼ぶ

```swift
import Domain
public func eventTitle() -> String {
  dev_..._eventTitle(
    self.__externalRCRef()
  )
}
```

</div>
<div class="card card-kotlin">

### 2. `Shared.h`
Obj-C クラスではなく
**純粋な C 関数ブリッジ**

```c
NSString *
dev_..._eventTitle(
  void * self
);

void *
dev_..._loadStats(
  void * self
);
```

</div>
<div class="card card-droid">

### 3. `Shared.kt`
`@ExportedBridge` で
ポインタから実体を復元

```kotlin
@ExportedBridge("dev_...")
fun ..._eventTitle(
  self: NativePtr
): NativePtr =
  (dereferenceExternalRCRef(self)
    as RecapShowcase)
    .eventTitle().objcPtr()
```

</div>
</div>

---

## Inside of Swift Export ②：`rootPackage` と `enum` の正体

<div class="grid-2">
<div class="card card-kotlin">

### `rootPackage` の正体
パッケージ階層に生成しつつ、トップレベルへ `typealias` を張ってフラット化！

```swift
public typealias RecapShowcase =
  ExportedKotlinPackages
    .dev.droidkaigi.swiftexport
    .shared.RecapShowcase

extension ExportedKotlinPackages
  .dev.droidkaigi.swiftexport.shared {
  public final class RecapShowcase
    : KotlinRuntime.KotlinBase { ... }
}
```

</div>
<div class="card card-swift">

### Kotlin `enum` → 本物の Swift `enum`
`Domain.swift` にネイティブ Swift `enum` を生成し、内部で `ordinal` を C 経由で変換！

```swift
public enum ExportFeatureStatus:
  _KotlinBridgeable,
  CaseIterable,
  LosslessStringConvertible,
  RawRepresentable {
    case ALPHA
    case BETA
    case STABLE
}
```

</div>
</div>

---

## 開発体験：Android Studio デバッグ → SwiftUI 直呼び

<div class="grid-2">
<div class="card card-droid">

### 1. Android Studio でデバッグ
- `jvm()` + `commonTest` でブレークポイントを貼って **JVM 上で爆速デバッグ**
- KMP プラグインを入れれば **Android Studio から iOS Simulator の Kotlin コードもそのままデバッグ可能**

</div>
<div class="card card-swift">

### 2. SwiftUI からそのまま呼ぶ

```swift
import SwiftUI
import Shared
import Domain // 自動エクスポート！

let showcase = RecapShowcase()
let stats: RecapStats =
    showcase.loadStats()
// status は本物の Swift enum！
```

</div>
</div>

---

<!-- _class: demo -->

## デモ：iOS Simulator 実行画面

![bg right:36% fit](images/simulator-demo.png)

<div class="card card-kotlin" style="margin-bottom: 14px;">

### 上段：`import Shared`
`RecapShowcase` からタイトル・Kotlin バージョン・集計文言を取得

</div>

<div class="card card-droid">

### 下段：`import Domain`（自動エクスポート）
- `:domain` の `SessionTopic` を一覧表示
- Kotlin `enum class` がネイティブ Swift `enum`（`BETA` バッジ）として動作！

</div>

<!--
【カンペ：スクショ解説（約20秒）】
- 上段: 「ここは :shared モジュールを import Shared で直接呼んでます」
- 下段: 「ここは別モジュールの :domain。新 DSL なので明示 export ゼロで自動公開されて import Domain できてます」
- 右の BETA バッジ: 「これは Kotlin の enum class が本物の Swift enum として渡って表示されてます」

【カンペ：ライブデモする場合の1行ネタ】
- パターン①: domain/SessionSummary.kt の ExportFeatureStatus に 1 ケース追加 → Xcode で switch の網羅性チェックエラー！
- パターン②: shared/RecapShowcase.kt の status を ALPHA(橙) / STABLE(緑) に変更 → Cmd+R で集計数とバッジ色が即変化！
-->

---

## 試してみて分かった注意点・ハマりどころ

<div class="card card-swift" style="margin-bottom: 14px;">

- **`IPHONEOS_DEPLOYMENT_TARGET >= 18.0` が必須**
  - `17.0` だと `validateDeploymentTargetForEmbedSwiftExportForXcode` で即エラー
- **`@OptIn(ExperimentalSwiftExportDsl::class)` がまだ必要**
  - `SwiftExportVisibility` は別パッケージ（`org.jetbrains.kotlin.gradle.plugin.mpp.export`）
- **Xcode Run Script の環境トラップ**
  - `ENABLE_USER_SCRIPT_SANDBOXING = NO` が必要
  - Xcode GUI 実行時に `JAVA_HOME` が通らない環境では JBR フォールバックが必要

</div>

---

<!-- _class: ending -->

## まとめ & 参考リンク

> **「ロジックは Kotlin、UI は純粋な SwiftUI」の最後の壁が崩れ始めた！**
> ネイティブ品質を妥協せず、Android / iOS アプリをこれまで以上にサクサク作れる未来がいよいよ **実戦フェーズ（Beta）** へ。

<div class="card card-droid" style="margin-bottom: 14px;">

- **Kotlin 2.5.0-RC2** で Swift export が **Beta 昇格** ＆ 新 DSL でマルチモジュール対応がスッキリ
- 生成物（`*.swift` / `*.h` / `*.kt`）を覗くと **C ブリッジ + `@ExportedBridge` + `typealias`** の仕組みが見える
- まずは `:shared` + `:domain` の最小構成で手元ビルドして触り始めてみるのがおすすめ！

</div>

- **参考**:
  - What's new in Kotlin 2.5.0-RC2（公式） — https://kotlinlang.org/docs/whatsnew-eap.html
  - giginet さん「Inside of Swift Export」(Kotlin Fest 2025) — https://www.youtube.com/watch?v=SExOMqrxJ4Y
  - Aetherius | Mobile App Development Company — https://www.youtube.com/@AetheriusTech
- **デモリポジトリ**: `https://github.com/<your-account>/kmp-swift-export-beta-sandbox`
