# Kavshiri Extensions

Kotlin extensions for [Kavshiri](https://github.com/USLTD/kavshiri-app). The app starts empty. Open Extensions, choose Browse, review the APK, install it privately, then enable its switch. You can also download the APK and use **Import APK** inside Kavshiri.

[Catalog](https://raw.githubusercontent.com/USLTD/kavshiri-extensions/gh-pages/index.json) · [APKs](https://github.com/USLTD/kavshiri-extensions/tree/gh-pages/apk) · [Checksums](https://github.com/USLTD/kavshiri-extensions/blob/gh-pages/SHA256SUMS.txt)

## Source

The Tbilisi Loves You extension implements the network match, portal session and three modes. The app supplies the API at runtime. The module compiles against `:api` with `compileOnly` and has no launcher or device permissions of its own. A private APK runs in the host process and can use its permissions. Only install trusted code.

Use JDK 21 and Android SDK 36. Run

```sh
java -classpath gradle/wrapper/gradle-wrapper.jar org.gradle.wrapper.GradleWrapperMain :tbilisi:testReleaseUnitTest :tbilisi:assembleRelease
```

## Publishing

Pushes to `main` test and assemble the extension. A separate job signs the APK, verifies it and publishes versioned APKs, HTML, a JSON index and SHA-256 checksums on `gh-pages`. The app uses the raw branch, so GitHub Pages hosting is optional.

For a persistent publisher identity configure a dedicated extension signing key using the Actions secrets `ANDROID_KEYSTORE_BASE64`, `ANDROID_KEYSTORE_PASSWORD`, `ANDROID_KEY_ALIAS` and `ANDROID_KEY_PASSWORD`. Keep this key separate from the main app. Without signing secrets CI marks builds as development and generates a one-run key. A signer change requires removal and a new trust decision. Never use development keys for stable distribution.
