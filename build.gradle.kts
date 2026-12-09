// File build level project. Di sini hanya mendaftarkan plugin beserta versinya.
plugins {
    id("com.android.application") version "8.7.3" apply false
    id("org.jetbrains.kotlin.android") version "2.1.0" apply false
    id("org.jetbrains.kotlin.plugin.compose") version "2.1.0" apply false
    // KSP dipakai Room untuk membuat kode database secara otomatis
    id("com.google.devtools.ksp") version "2.1.0-1.0.29" apply false
}
