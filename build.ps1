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
    [string]$VersionName = '2.0',
    [int]$VersionCode = 4,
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
foreach ($f in 'MbBridge', 'MbMorning', 'MbAi', 'HealthOsBridge') {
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
        <receiver android:name=".MbMorning" android:exported="false">
            <intent-filter>
                <action android:name="android.intent.action.BOOT_COMPLETED" />
                <action android:name="android.intent.action.MY_PACKAGE_REPLACED" />
            </intent-filter>
        </receiver>
'@.TrimEnd() '</activity>'
# Health-OS (seit 2.2): HealthLog sichtbar machen, damit der Briefkasten erreichbar ist
$appIdx = $manifest.IndexOf('<application')
if ($appIdx -lt 0) { throw "<application fehlt im Manifest" }
$manifest = $manifest.Substring(0, $appIdx) + "<queries><package android:name=`"com.daniel.healthlog`" /></queries>`n    " + $manifest.Substring($appIdx)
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
