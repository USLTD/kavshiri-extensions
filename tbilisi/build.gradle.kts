plugins { id("com.android.application") }

android {
    namespace = "ge.usltd.kavshiri.extension.tbilisi"
    compileSdk = 36
    defaultConfig {
        minSdk = 31
        targetSdk = 36
        versionCode = System.getenv("GITHUB_RUN_NUMBER")?.toInt() ?: 1
        versionName = "1.0." + versionCode
    }
    buildTypes { release { isMinifyEnabled = false } }
}

dependencies {
    compileOnly(project(":api"))
    testImplementation(project(":api"))
    testImplementation("junit:junit:4.13.2")
}
