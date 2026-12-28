# BaitLog (`com.northfield.baitlog`) — 日本語ガイド

**オフラインEPAタンク混合液希釈計算機、インタラクティブな外周ベイトステーションマップ、およびペストコントロール技術者のための現場コンプライアンス台帳。**

## 機能
- **オフラインEPA希釈エンジン**：1 gal B&G、4 galバックパック、50/100 galトラックパワーリグ、および直線フリートレンチ（`4 gal / 10 linear ft`）をサポートし、`fl oz / 1,000 sq ft`、`fl oz / gal`、`有効成分AI%`を自動EPA最小/最大ラベルガードレール付きで計算。
- **空間パン/ズームサイト外周キャンバス**：番号付きネズミベイトステーションピン（`S-01`, `S-02`...）をドロップ、状態（`正常`, `一部消費`, `空`, `破損`）をワンタップで変更、侵入マーカー（`E-01`）を配置し、外壁を描画。
- **コンプライアンス台帳と安全なエクスポート**：EPA登録番号、ロット/バッチ番号、対象害虫、施工方法を記録。フォーマット安全なCSV、テキストベースのサイトマップ、JSONバックアップをオフラインで出力。
- **動的アプリショートカット &amp; Glanceウィジェット**：シロアリトレンチ、外周ビフェントリン、室内ジェルプリセットへ直接起動し、ホーム画面でステーション件数を確認。
- **BaitLog Pro (Google Play Billing v8)**：Gemini 2.5 Flash EPA容器ラベルOCR、ライセンス番号 &amp; 署名ブロック付き州コンプライアンスPDFレポート、商業消費ヒートマップ、薬剤在庫アラート、オプションのFirebaseクラウド同期をアンロック。

## 技術スタック
- Kotlin, Jetpack Compose, Material 3 (`Archivo` + `Roboto Mono` `tnum`), Room (`exportSchema = true`), DataStore, Glance AppWidget, Google Play Billing v8 (`8.0.0`), Firebase AI Logic (`gemini-2.5-flash`), Identity Platform テナント認証 + Cloud Firestore。

## ライセンス &amp; プライバシー
- [MITライセンス](LICENSE)
- [プライバシーポリシー](PRIVACY_POLICY.md)
