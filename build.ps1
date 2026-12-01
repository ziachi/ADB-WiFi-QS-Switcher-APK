param(
    [switch]$Install,
    [string]$Adb = 'adb'
)

$ErrorActionPreference = 'Stop'
$root   = Split-Path -Parent $MyInvocation.MyCommand.Path
$sdk    = Join-Path $env:LOCALAPPDATA 'Android\Sdk'
$bt     = Join-Path $sdk 'build-tools\34.0.0'
$jar    = Join-Path $sdk 'platforms\android-34\android.jar'
$build  = Join-Path $root 'build'
$apkOut = Join-Path $root 'adbtile.apk'
$pkg    = 'com.ziachi.adbtile'

foreach ($p in @($bt, $jar)) {
    if (-not (Test-Path $p)) { throw "Not found: $p (install build-tools 34.0.0 and platform android-34)" }
}

if (Test-Path $build) { Remove-Item $build -Recurse -Force }
New-Item -ItemType Directory -Path $build, "$build\gen", "$build\classes", "$build\dex" | Out-Null

Write-Host "[1/6] aapt2 compile"
& "$bt\aapt2.exe" compile --dir (Join-Path $root 'res') -o "$build\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 compile failed" }

Write-Host "[2/6] aapt2 link"
& "$bt\aapt2.exe" link -o "$build\base.apk" -I $jar `
    --manifest (Join-Path $root 'AndroidManifest.xml') `
    --java "$build\gen" --min-sdk-version 26 --target-sdk-version 34 `
    "$build\res.zip"
if ($LASTEXITCODE -ne 0) { throw "aapt2 link failed" }

Write-Host "[3/6] javac"
$sources = @(Get-ChildItem (Join-Path $root 'src') -Recurse -Filter *.java | ForEach-Object FullName)
$sources += @(Get-ChildItem "$build\gen" -Recurse -Filter *.java | ForEach-Object FullName)
& javac --release 11 -classpath $jar -d "$build\classes" @sources
if ($LASTEXITCODE -ne 0) { throw "javac failed" }

Write-Host "[4/6] d8"
$classes = @(Get-ChildItem "$build\classes" -Recurse -Filter *.class | ForEach-Object FullName)
& "$bt\d8.bat" --release --min-api 26 --lib $jar --output "$build\dex" @classes
if ($LASTEXITCODE -ne 0) { throw "d8 failed" }

Write-Host "[5/6] pack + zipalign"
Copy-Item "$build\base.apk" "$build\unsigned.apk"
Add-Type -AssemblyName System.IO.Compression.FileSystem
$zip = [System.IO.Compression.ZipFile]::Open("$build\unsigned.apk", 'Update')
[System.IO.Compression.ZipFileExtensions]::CreateEntryFromFile(
    $zip, "$build\dex\classes.dex", 'classes.dex',
    [System.IO.Compression.CompressionLevel]::Optimal) | Out-Null
$zip.Dispose()
& "$bt\zipalign.exe" -f 4 "$build\unsigned.apk" "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "zipalign failed" }

Write-Host "[6/6] sign"
$ks = Join-Path $root 'debug.keystore'
if (-not (Test-Path $ks)) {
    & keytool -genkeypair -keystore $ks -storepass android -keypass android `
        -alias androiddebugkey -keyalg RSA -keysize 2048 -validity 10000 `
        -dname "CN=Android Debug,O=Android,C=US"
    if ($LASTEXITCODE -ne 0) { throw "keytool failed" }
}
& "$bt\apksigner.bat" sign --ks $ks --ks-pass pass:android --key-pass pass:android `
    --out $apkOut "$build\aligned.apk"
if ($LASTEXITCODE -ne 0) { throw "apksigner failed" }

& "$bt\apksigner.bat" verify --print-certs $apkOut | Select-Object -First 3
Write-Host "APK: $apkOut"

if ($Install) {
    Write-Host "Installing and granting permission"
    & $Adb -e install -r $apkOut
    if ($LASTEXITCODE -ne 0) { throw "adb install failed (is a device connected?)" }
    & $Adb -e shell pm grant $pkg android.permission.WRITE_SECURE_SETTINGS
    Write-Host "Done. Add the 'ADB WiFi' tile from the Quick Settings panel."
}
