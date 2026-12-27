# プライバシーポリシー — QuarterSet

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (Maani Singh), 89 Queens Head Road, Birmingham, UK  
**連絡先:** `maanindersinghsidhu@gmail.com`  
**ウェブURL:** `https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#quarter-set`

## 1. ローカルファーストのデータ所有権
QuarterSetは、Android RoomとDataStoreを使用して、1099収入項目、スケジュールC控除、ホームオフィス平米数設定、およびオドメーター走行距離ログをデバイス上にローカル保存します。コアの税金計算とCSVエクスポートは、アカウント作成や広告トラッカーなしで100%オフラインで動作します。

## 2. 機密権限の不使用
QuarterSetは、**バックグラウンド位置情報、カメラ、連絡先、ストレージ権限を一切要求しません**。Pro AI分類用に領収書写真を任意で選択した場合、QuarterSetはAndroidシステムのフォトピッカー（`PickVisualMedia`）を使用するため、選択した写真のみが読み込まれます。

## 3. オプションのクラウドバックアップとAI分類（QuarterSet Pro）
- **オプションのGoogleサインイン＆Cloud Firestore同期**：設定からオプトインした場合、元帳レコードは当社のテナントロックされたFirebaseプロジェクト（`fleet-03-maani`）内の隔離されたユーザーパス（`/users/{uid}/...`）に保存されます。いつでもサインアウトしたり、データをエクスポート・削除したりできます。
- **Gemini 2.5 Flash領収書分類器**：分類のために明示的に送信した領収書のテキストまたは画像のみがFirebase AI Logicに送信されます。
- **Google Play Billing**：サブスクリプションおよび永続購入は、Google Playによって安全に処理されます。

## 4. データの保持と削除
ローカルレコードは、項目を削除するかアプリをアンインストールすると削除されます。オプションのクラウドバックアップレコードの削除をリクエストするには、`maanindersinghsidhu@gmail.com`までメールを送信するか、アカウント削除ページをご覧ください。
