# HeadsUp Alerts

[English](README.md) | **日本語**

Fabric用のクライアント専用QoL modです。サーバー側への導入は不要です。

- **耐久値の警告**: 手持ち・オフハンド・防具の耐久が残り10%以下になると、メッセージと音で知らせます。
- **死亡地点の表示**: 死亡すると、座標とディメンションを自分のチャット欄にだけ表示します。
- **ゲーム内設定**: 設定ファイルを編集する必要はありません。

対応言語は英語と日本語で、ゲームの言語設定に合わせて切り替わります。

## 導入

Fabric Loader と Fabric API を入れたうえで、使っている版に合うjarを `mods` フォルダーに入れます。

| Minecraft | jar | Java |
|---|---|---|
| 1.21 〜 1.21.11 | [`dist/headsup-alerts-1.1.0+mc1.21.x.jar`](dist/headsup-alerts-1.1.0+mc1.21.x.jar) | 21以上 |
| 26.1 〜 26.4.1 | [`dist/headsup-alerts-1.1.0+mc26.x.jar`](dist/headsup-alerts-1.1.0+mc26.x.jar) | 25以上 |

## 設定

ゲーム内のチャットで `/headsup` と入力すると、設定画面が開きます。[Mod Menu](https://modrinth.com/mod/modmenu) (任意) を入れている場合は、mod一覧の設定ボタンからも開けます。

耐久値の警告、警告する残り耐久の割合 (1〜50%)、警告音、死亡地点の表示を変えられます。変更はすぐに反映され、画面を閉じると `config/headsup_alerts.properties` に保存されます。

## 互換性

Mixin、キー割り当て、独自のHUD描画を使わず、アイテムやブロックも追加しないため、他のmodと競合しにくい作りです。

## ビルド (JDK 25)

```sh
./gradlew build
```

ゲーム内の自動テスト (ゲームが起動します):

```sh
./gradlew :mc26:runClientGameTest -Pgametest
```

## ライセンス

[MIT](LICENSE)
