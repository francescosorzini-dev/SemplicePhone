plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "app.semplicephone"
    compileSdk = 37

    defaultConfig {
        applicationId = "app.semplicephone"
        minSdk = 29
        targetSdk = 36 // Play: almeno 36 dal 31/8/2026. Il 37 (Android 17) cambia l'audio in background
        // (squillo dalla famiglia, volume durante le chiamate) e la rete locale: va provato a parte.
        // Versione scritta qui (non calcolata in CI): F-Droid la legge da questo file e ricompila
        // lo stesso APK. A ogni release: versionName = tag senza «v», versionCode +10.
        versionCode = 540
        versionName = "0.26.1"

        // Valori predefiniti per la config remota (vuoti = da inserire nel telefono),
        // sovrascrivibili da gradle.properties o -P per build dedicate.
        val remoteUrl = (project.findProperty("semplice.remoteUrl") as String?) ?: ""
        val remotePubkey = (project.findProperty("semplice.remotePubkey") as String?) ?: ""
        buildConfigField("String", "REMOTE_URL", "\"$remoteUrl\"")
        buildConfigField("String", "REMOTE_PUBKEY", "\"$remotePubkey\"")
    }

    // Dalla 0.21 le funzioni sono le stesse ovunque; restano solo le differenze imposte dal canale.
    // standard: «SemplicePhone» di GitHub e F-Droid. Chiamate perse dal filtro chiamate (registro
    //           proprio, niente READ_CALL_LOG), pallini e messaggi letti ad alta voce.
    // play:     come standard, per Google Play. Niente invio di SMS finché Google non concede
    //           l'eccezione «emergenze» (l'SOS apre Messaggi già compilato), niente sveglie
    //           USE_EXACT_ALARM, aggiornamenti solo dal Play Store.
    // completo: «SemplicePhone Avanzata», solo GitHub, da installare con ADB: in più comando SMS,
    //           aggiornamento silenzioso, posizione in background e registro chiamate di sistema.
    // Stesso applicationId e stessa chiave: si passa da un'edizione all'altra installando sopra.
    flavorDimensions += "edizione"
    val releases = "https://github.com/francescosorzini-dev/SemplicePhone/releases/latest/download"
    productFlavors {
        create("standard") {
            dimension = "edizione"
            buildConfigField("String", "EDITION", "\"standard\"")
            buildConfigField("boolean", "FULL", "false")
            buildConfigField("boolean", "NOTIFICATIONS", "true")
            buildConfigField("boolean", "SEND_SMS", "true")
            buildConfigField("boolean", "CALL_LOG", "false")
            val u = (project.findProperty("semplice.updateUrl") as String?) ?: "$releases/update.json"
            buildConfigField("String", "UPDATE_URL", "\"$u\"")
        }
        create("completo") {
            dimension = "edizione"
            buildConfigField("String", "EDITION", "\"completo\"")
            buildConfigField("boolean", "FULL", "true")
            buildConfigField("boolean", "NOTIFICATIONS", "true")
            buildConfigField("boolean", "SEND_SMS", "true")
            buildConfigField("boolean", "CALL_LOG", "true")
            val u = (project.findProperty("semplice.updateUrlFull") as String?) ?: "$releases/update-completo.json"
            buildConfigField("String", "UPDATE_URL", "\"$u\"")
        }
        create("play") {
            dimension = "edizione"
            buildConfigField("String", "EDITION", "\"play\"")
            buildConfigField("boolean", "FULL", "false")
            buildConfigField("boolean", "NOTIFICATIONS", "true")
            // SMS automatico dell'SOS: solo quando Google avrà concesso l'eccezione «emergenze»
            // (-Psemplice.playSms=true; serve anche togliere la rimozione di SEND_SMS da src/play).
            val playSms = (project.findProperty("semplice.playSms") as String?) == "true"
            buildConfigField("boolean", "SEND_SMS", playSms.toString())
            buildConfigField("boolean", "CALL_LOG", "false")
            buildConfigField("String", "UPDATE_URL", "\"\"")
        }
    }

    // Il blocco «dipendenze» firmato da Google non serve nell'APK (F-Droid lo rifiuta);
    // resta nell'AAB per la Play Console.
    dependenciesInfo {
        includeInApk = false
        includeInBundle = true
    }

    // Firma release da variabili d'ambiente (secrets GitHub); senza, l'APK release resta non firmato.
    val keystorePath = System.getenv("SIGNING_KEYSTORE")
    if (keystorePath != null && file(keystorePath).exists()) {
        signingConfigs {
            create("release") {
                storeFile = file(keystorePath)
                // trim(): uno spazio copiato per errore nei secrets non deve rompere la firma.
                storePassword = System.getenv("SIGNING_STORE_PASSWORD")?.trim()
                keyAlias = System.getenv("SIGNING_KEY_ALIAS")?.trim()
                keyPassword = System.getenv("SIGNING_KEY_PASSWORD")?.trim()
            }
        }
    }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            signingConfigs.findByName("release")?.let { signingConfig = it }
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"), "proguard-rules.pro")
            // Simboli delle librerie native nell'AAB: Play mostra arresti anomali leggibili.
            ndk { debugSymbolLevel = "SYMBOL_TABLE" }
        }
    }

    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }

    // Lingue dell'app: Android 13+ mostra «Lingua dell'app» nelle impostazioni di sistema.
    androidResources {
        generateLocaleConfig = true
    }

    buildFeatures {
        compose = true
        buildConfig = true
    }

    testOptions {
        unitTests.isReturnDefaultValues = true
    }
}

// Nessun toolchain fisso: si compila con il JDK in uso (21, come il buildserver di F-Droid,
// così la build resta riproducibile) e il bytecode resta Java 17.
kotlin {
    compilerOptions {
        jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2025.06.00")
    implementation(composeBom)
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.foundation:foundation")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-core")
    debugImplementation("androidx.compose.ui:ui-tooling")
    implementation("androidx.compose.ui:ui-tooling-preview")

    implementation("androidx.core:core-ktx:1.16.0")
    implementation("androidx.activity:activity-compose:1.10.1")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.9.1")
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.8.1")
    implementation("androidx.work:work-runtime-ktx:2.10.0")
    // Lente d'ingrandimento: anteprima della fotocamera con zoom e luce.
    implementation("androidx.camera:camera-camera2:1.4.2")
    implementation("androidx.camera:camera-lifecycle:1.4.2")
    implementation("androidx.camera:camera-view:1.4.2")
    // Solo la verifica Ed25519 (API di sistema solo da Android 13); R8 toglie il resto.
    implementation("org.bouncycastle:bcprov-jdk18on:1.78.1")
    // androidx.fragment arriva solo come dipendenza indiretta, in una versione segnalata obsoleta da Play
    // (1.1.0): si impone una versione recente.
    constraints {
        implementation("androidx.fragment:fragment:1.8.6") { because("Play: fragment 1.1.0 obsoleta") }
    }

    testImplementation("junit:junit:4.13.2")
}

// Il profilo ART di base (assets/dexopt/baseline.prof) non esce sempre identico tra due build:
// F-Droid confronta l'APK byte per byte, quindi non lo generiamo (lo indica la guida F-Droid
// sulle build riproducibili). Android ottimizza comunque l'app dopo i primi avvii.
tasks.configureEach {
    if (name.contains("ArtProfile")) enabled = false
}
