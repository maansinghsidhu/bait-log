# プライバシーポリシー — BaitLog (`com.northfield.baitlog`)

**発効日:** 2026年12月28日  
**開発者:** Northfield Software LTD (Maani Singh)  
**登録住所:** 89 Queens Head Road, Birmingham, UK  
**連絡先メール:** maanindersinghsidhu@gmail.com  
**オンラインポリシー:** https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#bait-log

## 1. オフラインファーストとローカルデータストレージ
BaitLogは、サービスサイト、ベイトステーションのピン座標、除外マーカー、EPA散布記録、化学薬品在庫、施工者ライセンスプロフィールを、Android RoomとDataStoreを使用して**デバイス上にローカル保存**します。タンク混合計算、外周マッピング、CSV/JSONエクスポート、PDFコンプライアンスレポートは、アカウントなしで100%オフラインで動作します。

## 2. オプションのGoogleサインインとクラウド同期（Pro）
デバイス間でレコードを同期するために設定でGoogleサインインを選択した場合、BaitLogはGoogle Credential Managerおよび独立したFirebase認証テナント（`bait-log-k8j5g`）を介して認証を行います。サイトプロパティとEPA散布記録は、認証されたユーザーID（`/users/{uid}/...`）の下でCloud Firestore（`bait-log`）に厳重に保存されます。いつでもサインアウトして、BaitLogをローカルで継続利用できます。

## 3. カメラとAIラベルスキャナー（Pro）
BaitLogは、AI EPAラベル &amp; 害虫証拠スキャナー内の [写真を撮影] をタップしたときのみ、`android.permission.CAMERA` を要求します。撮影またはギャラリーから選択された画像は、EPA登録番号、有効成分、希釈率、構造化された施工メモを抽出する目的でのみGoogle Firebase AI Logic（`gemini-2.5-flash`）に送信され、広告目的には使用されません。

## 4. 決済（Google Play Billing）
オプションのBaitLog Proサブスクリプション（`$5.99/月`、`$39.99/年`）および買い切り（`$69.99`）は、Google Play Billingによって排他的に処理されます。Northfield Software LTDがお客様の支払いカード詳細を受信または保存することはありません。

## 5. データ削除と連絡先
クラウド同期されたレコードの削除依頼やプライバシーに関するご質問は、**maanindersinghsidhu@gmail.com** までメールでお問い合わせください。
