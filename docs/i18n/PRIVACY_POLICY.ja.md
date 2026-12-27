# プライバシーポリシー — WaxMatrix

**発効日:** 2026年12月27日  
**開発者:** Northfield Software LTD (`Maani Singh`)  
**登録住所:** 89 Queens Head Road, Birmingham, UK  
**連絡先メールアドレス:** maanindersinghsidhu@gmail.com  
**オンラインポリシーURL:** [https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#wax-matrix)

---

## 1. ローカル優先のオフラインストレージ

WaxMatrixは、アカウントやインターネット接続を必要とせず、完全にオフラインで動作するように設計されています：

- デッドワックス・マトリクスの解析、プレスリングの照合、ゴールドマインの欠陥査定、クレートの評価額算定は、お使いの端末上でローカルに実行されます。
- 保存されたレコードとユーザー設定（Material Youの動的カラーなど）は、Android RoomとJetpack DataStoreを使用してデバイス内にローカルに保存されます。
- WaxMatrixには、**サードパーティの広告SDK**や**行動分析トラッカー**は一切含まれていません。

## 2. カメラおよび写真へのアクセス（オプション）

- **カメラ権限（`android.permission.CAMERA`）**: ゴールドマイン査定ラボで「写真を撮影」をタップし、レコードのランアウト溝やセンターレーベルを撮影する場合にのみ要求されます。
- **フォトピッカー**: Androidのプライバシー保護フォトピッカーを使用するため、WaxMatrixがアクセスできるのはユーザーが選択した特定画像のみとなります。
- 選択した画像は、明示的に **Pro Gemini 2.5 Flash AIスキャン** を実行しない限り、デバイス内に留まります。

## 3. オプションのAIデッドワックス・マクロリーダー（Pro機能）

- **WaxMatrix Pro** に加入しており、手動で「デッドワックス写真を分析」をタップした場合、選択した写真とオプションのメモ帳ヒントが、Firebase AI Logic経由のTLSによりGoogleの `gemini-2.5-flash` モデルに送信され、デッドワックスマトリクス文字列、プレス工場詳細、リングゲージヒントの抽出にのみ使用されます。
- オフラインの場合や写真を用意していない場合、WaxMatrixはデータを送信することなく、デバイス内のプレビューデコーダーにフォールバックします。

## 4. オプションのクラウド同期と認証

- Android Credential Manager（Identity Platformテナント `wax-matrix-cxeg5`）を介したGoogleアカウントによるオプションのサインインを選択し、Crate Vaultを専用のCloud Firestoreデータベース（`wax-matrix`）にバックアップできます。
- クラウド同期データは、`wax-matrix` テナントおよびデータベース内の、認証されたユーザーID（`uid`）に厳密にスコープされます。
- 設定からいつでもサインアウトできるほか、`maanindersinghsidhu@gmail.com` までご連絡いただくことで、クラウド同期されたレコードの削除をリクエストできます。

## 5. Google Play課金

- アプリ内定期購入（`waxmatrix_pro_monthly`, `waxmatrix_pro_yearly`）および買い切りパス（`waxmatrix_pro_lifetime`）は、**Google Play 課金**によって安全に処理されます。WaxMatrixは、支払いカード番号や請求先住所を収集・保存しません。

## 6. お子様のプライバシーと連絡先

- WaxMatrixは一般の聴衆およびコレクターを対象としており、13歳未満（またはお住まいの地域で適用される年齢）のお子様から意図的に個人情報を収集することはありません。

プライバシーに関するご質問、データ削除のご依頼、またはサポートについては、以下までご連絡ください：  
**Northfield Software LTD**  
89 Queens Head Road, Birmingham, UK  
メール: `maanindersinghsidhu@gmail.com`
