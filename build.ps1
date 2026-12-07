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
    [string]$VersionName = '1.2',
    [int]$VersionCode = 3,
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

# --- Java-Quelle der Bruecke ---------------------------------------------------
$src = [System.IO.File]::ReadAllText((Join-Path $ProjectRoot 'android-src\MbBridge.java'))
$src = Replace-Once $src 'package __PACKAGE__;' "package $PackageId;" 'package-Platzhalter in MbBridge'
Write-TextNoBom -Path (Join-Path $javaDir 'MbBridge.java') -Content $src

# --- MainActivity.java -----------------------------------------------------
$mainActivityPath = Join-Path $javaDir 'MainActivity.java'
$java = [System.IO.File]::ReadAllText($mainActivityPath)

$java = Replace-Once $java 'webView.setWebViewClient(new LocalWebViewClient());' @'
webView.setWebViewClient(new LocalWebViewClient());

        // Native Bruecke: siehe morgenblatt\android-src\MbBridge.java.
        webView.addJavascriptInterface(new MbBridge(this, webView), "MbAndroid");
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
