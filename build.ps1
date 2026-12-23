<#
.SYNOPSIS
    Baut Morgenblatt ueber apk-builder.
.DESCRIPTION
    Erste App mit INTERNET-Berechtigung (-Online): die native Bruecke "MbAndroid"
    (android-src\MbBridge.java) laedt die RSS-Feeds, weil der WebView fremde
    Feeds wegen CORS nicht lesen darf. Dazu Teilen und Zwischenablage.
    Muster wie zirkus\build.ps1: apps\Morgenblatt wird bei jedem Lauf per -Force
    neu aus dem Template erzeugt, der Patch laeuft jedes Mal erneut; aendert sich
    das Template, bricht der Build laut ab (Replace-Once).

    Mit -Release landet die signierte APK als dist\morgenblatt-<Version>.apk
    (aeltere dist-APKs werden entfernt).
.EXAMPLE
    .\build.ps1 -VersionName 1.0 -VersionCode 1 -Release
#>
[CmdletBinding()]
param(
    [string]$VersionName = '2.11.3',
    [int]$VersionCode = 23,
    [switch]$Release,
    [switch]$Install
)

$ErrorActionPreference = 'Stop'

# javac lehnt eine UTF-8-BOM ab; PS 5.1 schreibt mit -Encoding utf8 immer eine.
$Utf8NoBom = New-Object System.Text.UTF8Encoding($false)
function Write-TextNoBom {
    param([string]$Path, [string]$Content)
    [System.IO.File]::WriteAllText($Path, $Content, $Utf8NoBom)
}
function Replace-Once {
    param([string]$Text, [string]$Needle, [string]$Replacement, [string]$What)
    $idx = $Text.IndexOf($Needle)
    if ($idx -lt 0) {
        throw "Patchziel '$What' nicht gefunden - hat sich das apk-builder-Template geaendert?"
    }
    return $Text.Substring(0, $idx) + $Replacement + $Text.Substring($idx + $Needle.Length)
}

$ProjectRoot = $PSScriptRoot
# Seit 2.5: Bedeutungsmodell muss da sein (gitignored, aus ..\second-brain\web kopieren)
foreach ($need in 'web\models\Xenova\multilingual-e5-small\onnx\model_quantized.onnx', 'web\vendor\transformers.min.js', 'web\vendor\ort-wasm-simd-threaded.wasm') {
    if (-not (Test-Path (Join-Path $PSScriptRoot $need))) { throw "$need fehlt - aus ..\second-brain\web kopieren (siehe CLAUDE.md)" }
}
$ApkBuilder  = "D:\claude code projects\apk-builder"
$PackageId   = "com.daniel.morgenblatt"
$AppName     = "Morgenblatt"
$appDir      = Join-Path $ApkBuilder "apps\$AppName"

& "$ApkBuilder\new-app.ps1" -Name $AppName -PackageId $PackageId `
    -WebRoot (Join-Path $ProjectRoot 'web') `
    -Icon (Join-Path $ProjectRoot 'icon.xml') `
    -IconBackground "#F5F3EE" -Portrait -Online `
    -VersionName $VersionName -VersionCode $VersionCode -Force

$javaDir = Join-Path $appDir ("app\src\main\java\" + $PackageId.Replace('.', '\'))

# --- Java-Quellen: Bruecke, Morgenausgabe (seit 2.0), Gemini Nano (seit 2.0),
#     Health-OS-Tagesbericht (seit 2.2; Original in ..health-loggerandroid-src) ----
# AssetHost + MbMigrate (seit 2.5): Seite unter https://appassets.androidplatform.net (Bedeutungsmodell)
# MbSpeak + MbWatch (seit 2.8): Vorlesen, Waechter tagsueber
# MbEvening (seit 2.11): Feierabend-Ausgabe, Termin-Radar am Vortag
foreach ($f in 'MbBridge', 'MbMorning', 'MbAi', 'HealthOsBridge', 'AssetHost', 'MbMigrate', 'MbNews', 'MbSpeak', 'MbWatch', 'MbEvening') {
    $src = [System.IO.File]::ReadAllText((Join-Path $ProjectRoot "android-src\$f.java"))
    $src = Replace-Once $src 'package __PACKAGE__;' "package $PackageId;" "package-Platzhalter in $f"
    Write-TextNoBom -Path (Join-Path $javaDir "$f.java") -Content $src
}

# --- Manifest: Benachrichtigung, Neustart, Empfaenger der Morgenausgabe -------
$manifestPath = Join-Path $appDir 'app\src\main\AndroidManifest.xml'
$manifest = [System.IO.File]::ReadAllText($manifestPath)
$manifest = Replace-Once $manifest '<uses-permission android:name="android.permission.INTERNET" />' @'
<uses-permission android:name="android.permission.INTERNET" />
    <!-- Morgenausgabe (seit 2.0): Benachrichtigung um 7 Uhr, nach Neustart neu planen -->
    <uses-permission android:name="android.permission.POST_NOTIFICATIONS" />
    <uses-permission android:name="android.permission.RECEIVE_BOOT_COMPLETED" />
'@.TrimEnd() 'INTERNET-Berechtigung'
$manifest = Replace-Once $manifest '</activity>' @'
</activity>

        <!-- Morgenausgabe (seit 2.0): Alarm, Neustart und App-Update (MbMorning.java) -->
        <!-- Seit 2.6: Meldungsliste fuer Fundus (Signatur-Check im Provider) -->
        <provider android:name=".MbNews" android:authorities="com.daniel.morgenblatt.news" android:exported="true" />
        <receiver android:name=".MbMorning" android:exported="false">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />
            </intent-filter>
        </receiver>
        <!-- Seit 2.8: Waechter tagsueber (MbWatch.java) -->
        <receiver android:name=".MbWatch" android:exported="false">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />
            </intent-filter>
        </receiver>
        <!-- Seit 2.11: Feierabend-Ausgabe und Termin-Radar (MbEvening.java) -->
        <receiver android:name=".MbEvening" android:exported="false">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />
            </intent-filter>
        </receiver>
'@.TrimEnd() '</activity>'
# Health-OS (seit 2.2): HealthLog sichtbar machen, damit der Briefkasten erreichbar ist
# Seit 2.8: Sprachausgabe (TTS_SERVICE) sichtbar machen, sonst findet TextToSpeech ab Android 11 keine Engine
$appIdx = $manifest.IndexOf('<application')
if ($appIdx -lt 0) { throw "<application fehlt im Manifest" }
$manifest = $manifest.Substring(0, $appIdx) + "<queries><package android:name=`"com.daniel.healthlog`" /><package android:name=`"com.daniel.fundus`" /><intent><action android:name=`"android.intent.action.TTS_SERVICE`" /></intent></queries>`n    " + $manifest.Substring($appIdx)
Write-TextNoBom -Path $manifestPath -Content $manifest

# --- Gradle: AndroidX + ML Kit (Gemini Nano), minSdk 26 (Muster: second-brain) --
$propsPath = Join-Path $appDir 'gradle.properties'
$props = [System.IO.File]::ReadAllText($propsPath)
$props = Replace-Once $props 'android.useAndroidX=false' 'android.useAndroidX=true' 'useAndroidX'
Write-TextNoBom -Path $propsPath -Content $props

$gradlePath = Join-Path $appDir 'app\build.gradle.kts'
$gradle = [System.IO.File]::ReadAllText($gradlePath)
$gradle = Replace-Once $gradle 'minSdk = 24' 'minSdk = 26' 'minSdk'
$gradle = Replace-Once $gradle 'dependencies {' @'
// Bedeutungsmodell und WebAssembly unkomprimiert (seit 2.5, wie second-brain)
android.androidResources.noCompress += listOf("onnx", "wasm")

dependencies {
    // Gemini Nano auf dem Geraet (ML Kit GenAI Prompt API, nutzt Android AICore) - Kurzfassungen
    implementation("com.google.mlkit:genai-prompt:1.0.0-beta5")
'@.TrimEnd() 'dependencies-Block'
Write-TextNoBom -Path $gradlePath -Content $gradle

# --- MainActivity.java -----------------------------------------------------
$mainActivityPath = Join-Path $javaDir 'MainActivity.java'
$java = [System.IO.File]::ReadAllText($mainActivityPath)

$java = Replace-Once $java 'webView.setWebViewClient(new LocalWebViewClient());' @'
webView.setWebViewClient(new LocalWebViewClient());

        // Native Bruecke: siehe morgenblatt\android-src\MbBridge.java.
        webView.addJavascriptInterface(new MbBridge(this, webView), "MbAndroid");
        // Health-OS-Tagesbericht (seit 2.2): MORGENBLATT-Zeile still an HealthLog
        webView.addJavascriptInterface(new HealthOsBridge(this), "HealthOS");
'@.TrimEnd() 'setWebViewClient'

# Seit 2.5: Seite ueber https://appassets.androidplatform.net statt file:// (AssetHost.java);
# erster Start einmal ueber www/migrate.html (MbMigrate.java), damit localStorage mitkommt.
$java = Replace-Once $java 'webView.loadUrl(START_URL);' 'webView.loadUrl(MbMigrate.startUrl(this));' 'loadUrl'
$java = Replace-Once $java 'settings.setSupportZoom(false);' @'
settings.setSupportZoom(false);
        // Vorschaubilder einzelner Feeds kommen noch ueber http (seit 2.5 ist die Seite https)
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
'@.TrimEnd() 'setSupportZoom'
$java = Replace-Once $java 'public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {' @'
public android.webkit.WebResourceResponse shouldInterceptRequest(WebView view, WebResourceRequest request) {
            return AssetHost.serve(MainActivity.this, request);
        }

        @Override
        public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
            if (AssetHost.isLocal(request.getUrl())) {
                return false;
            }
'@.TrimEnd() 'shouldOverrideUrlLoading'

Write-TextNoBom -Path $mainActivityPath -Content $java
Write-Host "  [ok] Native Bruecke eingebaut" -ForegroundColor Green

$buildArgs = @{ App = $AppName }
if ($Release) { $buildArgs.Release = $true }
if ($Install) { $buildArgs.Install = $true }
& "$ApkBuilder\build-apk.ps1" @buildArgs

if ($Release) {
    $latest = Get-ChildItem (Join-Path $ApkBuilder 'out') -Filter "$AppName-release-*.apk" |
        Sort-Object LastWriteTime -Descending | Select-Object -First 1
    if (-not $latest) { throw "Keine Release-APK in apk-builder\out gefunden" }
    $dist = Join-Path $ProjectRoot 'dist'
    if (-not (Test-Path $dist)) { New-Item -ItemType Directory -Path $dist | Out-Null }
    Get-ChildItem $dist -Filter 'morgenblatt-*.apk' | Remove-Item -Force
    $target = Join-Path $dist "morgenblatt-$VersionName.apk"
    Copy-Item $latest.FullName $target -Force
    Write-Host "  [ok] $target" -ForegroundColor Green
}
