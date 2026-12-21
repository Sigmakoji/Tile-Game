param(
    [string]$ToolsDir = "$env:LOCALAPPDATA\Temp\opencode\android-tools",
    [string]$OutApk = "",
    [string]$VersionName = "1.0.0",
    [int]$VersionCode = 1
)
$ErrorActionPreference = 'Stop'
$here = Split-Path -Parent $MyInvocation.MyCommand.Path
if (-not $OutApk) {
    # In the workspace the APK is written to <project>\outputs; in a plain checkout it lands next to build.ps1.
    $maybeOutputs = Join-Path (Split-Path -Parent (Split-Path -Parent $here)) 'outputs'
    if (Test-Path (Join-Path $maybeOutputs 'index.html')) { $OutApk = Join-Path $maybeOutputs 'Glowstep.apk' }
    else { $OutApk = Join-Path $here 'Glowstep.apk' }
}
$sdk = Join-Path $ToolsDir 'sdk'
$jdk = (Get-ChildItem (Join-Path $ToolsDir 'jdk') -Directory | Select-Object -First 1).FullName
$bt = Join-Path $sdk 'build-tools\34.0.0'
$platformJar = Join-Path $sdk 'platforms\android-34\android.jar'
$env:JAVA_HOME = $jdk
$env:PATH = "$jdk\bin;$bt;$env:PATH"
$env:ANDROID_HOME = $sdk
$env:ANDROID_SDK_ROOT = $sdk

$app = Join-Path $here 'app\src\main'
$build = Join-Path $here 'build'
if (Test-Path $build) { Remove-Item -Recurse -Force $build }
New-Item -ItemType Directory -Force -Path $build, (Join-Path $build 'gen'), (Join-Path $build 'classes'), (Join-Path $build 'dex') | Out-Null

function Step($name) { Write-Host "== $name" }
function Check($code, $what) { if ($code -ne 0) { throw "$what failed with exit code $code" } }

# 1. Compile resources
Step 'aapt2 compile'
& "$bt\aapt2.exe" compile --dir (Join-Path $app 'res') -o (Join-Path $build 'res.zip')
Check $LASTEXITCODE 'aapt2 compile'

# 2. Link resources + assets into base apk, generate R.java
Step 'aapt2 link'
& "$bt\aapt2.exe" link -o (Join-Path $build 'base.apk') `
    -I $platformJar `
    --manifest (Join-Path $app 'AndroidManifest.xml') `
    -R (Join-Path $build 'res.zip') `
    -A (Join-Path $app 'assets') `
    --java (Join-Path $build 'gen') `
    --auto-add-overlay `
    --version-code $VersionCode --version-name $VersionName
Check $LASTEXITCODE 'aapt2 link'

# 3. Compile Java
Step 'javac'
$sources = @()
$sources += (Get-ChildItem (Join-Path $build 'gen') -Recurse -Filter *.java | ForEach-Object { $_.FullName })
$sources += (Get-ChildItem (Join-Path $app 'java') -Recurse -Filter *.java | ForEach-Object { $_.FullName })
& "$jdk\bin\javac.exe" -encoding UTF-8 -source 8 -target 8 -Xlint:-options -classpath $platformJar -d (Join-Path $build 'classes') @sources
Check $LASTEXITCODE 'javac'

# 4. Dex
Step 'd8'
$classes = Get-ChildItem (Join-Path $build 'classes') -Recurse -Filter *.class | ForEach-Object { $_.FullName }
& "$bt\d8.bat" --release --min-api 24 --lib $platformJar --output (Join-Path $build 'dex') @classes
Check $LASTEXITCODE 'd8'

# 5. Add classes.dex into the apk
Step 'add classes.dex'
Push-Location (Join-Path $build 'dex')
try {
    & "$bt\aapt.exe" add (Join-Path $build 'base.apk') classes.dex
    Check $LASTEXITCODE 'aapt add'
} finally { Pop-Location }

# 6. Align
Step 'zipalign'
& "$bt\zipalign.exe" -f 4 (Join-Path $build 'base.apk') (Join-Path $build 'aligned.apk')
Check $LASTEXITCODE 'zipalign'

# 7. Sign (stable local release key so future builds can upgrade in place)
$ks = Join-Path $here 'glowstep-release.keystore'
$ksPass = 'glowstep2026'
if (-not (Test-Path $ks)) {
    Step 'keytool (create signing key)'
    & "$jdk\bin\keytool.exe" -genkeypair -keystore $ks -storepass $ksPass -keypass $ksPass -alias glowstep -keyalg RSA -keysize 2048 -validity 10000 -dname "CN=Glowstep, OU=Games, O=Sigmakoji, L=Local, ST=Local, C=US" -noprompt
    Check $LASTEXITCODE 'keytool'
}
Step 'apksigner sign'
& "$bt\apksigner.bat" sign --ks $ks --ks-key-alias glowstep --ks-pass "pass:$ksPass" --key-pass "pass:$ksPass" --out $OutApk (Join-Path $build 'aligned.apk')
Check $LASTEXITCODE 'apksigner sign'

Step 'verify'
& "$bt\apksigner.bat" verify --verbose --print-certs $OutApk
Check $LASTEXITCODE 'apksigner verify'
& "$bt\aapt.exe" dump badging $OutApk | Select-String -Pattern "^package:|^sdkVersion|^targetSdkVersion|^application-label:|^launchable-activity" | ForEach-Object { $_.Line }
Write-Host "APK: $OutApk ($([math]::Round((Get-Item $OutApk).Length / 1KB, 1)) KB)"
