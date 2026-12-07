## 這才是我寫的 readme

每個分支各有特色 但就是選不出我最滿意的 乾脆自己改一個 是從 
[mpvRx](https://github.com/Riteshp2001/mpvRx) 
[v1.4.1-final](https://github.com/Riteshp2001/mpvRx/releases/tag/v1.4.1-final) 
開始改的 (不是說final 不會再有新版了 結果後面怎麼又出了一堆?)

反正全憑我個人使用習慣與喜好改的 不接受任何修改要求 要用就用 不用拉倒

本來還寫了幾個自訂 button 現在全塞進去原來的功能裡面了 我就只有用到這些功能 其他的我就不改了 
![](圖片/1818_0.jpg)

這畫面看起來就是他X的清爽啊
![](圖片/1817_0.jpg)

先這樣 '261207




## This is the README I actually wrote

Every branch had its own vibe, but none of them hit the sweet spot, so I just went ahead and modified one myself. It’s forked from 
[mpvRx](https://github.com/Riteshp2001/mpvRx) 
[v1.4.1-final](https://github.com/Riteshp2001/mpvRx/releases/tag/v1.4.1-final) 
(I thought "final" meant no more new versions, so why the hell did a bunch more pop up later?).

Anyway, I customized everything purely based on my own habits and preferences. No feature requests accepted—take it or leave it.

I originally added a few custom buttons, but now I've crammed them all into the original functions. I only use these features anyway, so I'm not touching the rest.
![](圖片/1818_0.jpg)

Now this layout looks f***ing refreshing.
![](圖片/1817_0.jpg)

That's it for now. '261207




## I don't know if this can be deleted, so I'll just leave it here


## Build

### Requirements

- JDK 17
- Android SDK with modern build tools installed
- Git

### Debug Build

```powershell
./gradlew.bat :app:assembleStandardDebug
```

### Release Variants

| Variant | Description |
|---|---|
| `standard` | Main release with in-app update support |

### APK Variants

| Variant | Description |
|---|---|
| `universal` | Works on all supported devices |
| `arm64-v8a` | Recommended for most current Android devices |
| `armeabi-v7a` | For older 32-bit ARM devices |
| `x86` | For 32-bit Intel and AMD Android devices |
| `x86_64` | For 64-bit Intel and AMD Android devices |

---

## Release Notes For Maintainers

To cut a signed GitHub release through Actions, configure these repository secrets:

| Secret Name | Description |
|---|---|
| `SIGNING_KEYSTORE` | Base64-encoded keystore file (`.jks` or `.keystore`) |
| `SIGNING_KEY_ALIAS` | Key alias inside the keystore |
| `SIGNING_STORE_PASSWORD` | Password for the keystore |
| `KEY_PASSWORD` | Password for the signing key |

Then bump `versionCode` and `versionName` in `app/build.gradle.kts`, create a tag, and push it:

```bash
git tag -a v1.3.1 -m "Release version 1.3.1"
git push origin v1.3.1
```

Preview releases use the same flow with preview tags such as:

```bash
git tag -a v1.3.1-preview.1 -m "Preview release"
git push origin v1.3.1-preview.1
```

---

## License

Distributed under the **Apache License 2.0**. See `LICENSE` for more information.

