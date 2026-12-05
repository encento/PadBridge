$ErrorActionPreference = 'Stop'
$ProgressPreference = 'SilentlyContinue'
Set-Location $PSScriptRoot
$cache = Join-Path $env:LOCALAPPDATA 'PadBridgeTV-build'
New-Item -ItemType Directory -Force $cache | Out-Null
function Fetch($url, $dest) { if (!(Test-Path $dest)) { Write-Host "Downloading $url"; Invoke-WebRequest -UseBasicParsing $url -OutFile "$dest.partial"; Move-Item "$dest.partial" $dest -Force } }
function Unpack($zip,$dest) { New-Item -ItemType Directory -Force $dest | Out-Null; Expand-Archive -Path $zip -DestinationPath $dest -Force }
try {
 $jdk = Join-Path $cache 'jdk17'
 $java = Get-ChildItem $jdk -Filter java.exe -Recurse -ErrorAction SilentlyContinue | Select-Object -First 1
 if (!$java) { $z=Join-Path $cache 'jdk17.zip'; Fetch 'https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jdk/hotspot/normal/eclipse' $z; Unpack $z $jdk; $java=Get-ChildItem $jdk -Filter java.exe -Recurse | Select-Object -First 1 }
 $env:JAVA_HOME = Split-Path (Split-Path $java.FullName -Parent) -Parent
 $env:PATH = "$env:JAVA_HOME\bin;$env:PATH"
 $sdk=Join-Path $cache 'sdk'; $env:ANDROID_HOME=$sdk; $env:ANDROID_SDK_ROOT=$sdk
 $tools=Join-Path $sdk 'cmdline-tools\latest'; $manager=Join-Path $tools 'bin\sdkmanager.bat'
 if (!(Test-Path $manager)) { $z=Join-Path $cache 'android-tools.zip'; Fetch 'https://dl.google.com/android/repository/commandlinetools-win-11076708_latest.zip' $z; $tmp=Join-Path $cache 'android-tools'; Unpack $z $tmp; New-Item -ItemType Directory -Force (Split-Path $tools -Parent) | Out-Null; Move-Item (Join-Path $tmp 'cmdline-tools') $tools }
 if (!(Test-Path (Join-Path $sdk 'platforms\android-35\android.jar')) -or !(Test-Path (Join-Path $sdk 'build-tools\35.0.0\aapt2.exe'))) {
  Write-Host 'Android SDK licenses: read and accept the licenses to install the build tools.'
  & $manager "--sdk_root=$sdk" --licenses; if ($LASTEXITCODE -ne 0) {throw 'SDK license step failed'}
  & $manager "--sdk_root=$sdk" 'platforms;android-35' 'build-tools;35.0.0' 'platform-tools'; if ($LASTEXITCODE -ne 0) {throw 'SDK installation failed'}
 }
 $gradle=Join-Path $cache 'gradle-8.9\bin\gradle.bat'
 if (!(Test-Path $gradle)) { $z=Join-Path $cache 'gradle-8.9-bin.zip'; Fetch 'https://services.gradle.org/distributions/gradle-8.9-bin.zip' $z; Unpack $z $cache }
 & $gradle --no-daemon assembleDebug; if ($LASTEXITCODE -ne 0) {throw 'Gradle build failed'}
 Copy-Item 'app\build\outputs\apk\debug\app-debug.apk' 'PadBridge-TV-FullBrowser.apk' -Force
 Write-Host "APK: $PSScriptRoot\PadBridge-TV-FullBrowser.apk" -ForegroundColor Green
 Invoke-Item $PSScriptRoot
} catch { Write-Host $_ -ForegroundColor Red; exit 1 }
