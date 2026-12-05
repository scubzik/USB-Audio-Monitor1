$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
if (-not $env:ANDROID_HOME) { $env:ANDROID_HOME = "$env:LOCALAPPDATA\Android\Sdk" }
if (-not (Test-Path "$env:ANDROID_HOME\platforms\android-34\android.jar")) { throw 'Zainstaluj SDK Platform 34 w Android Studio (SDK Manager).' }
if (-not $env:JAVA_HOME -and (Test-Path "$env:ProgramFiles\Android\Android Studio\jbr\bin\java.exe")) { $env:JAVA_HOME = "$env:ProgramFiles\Android\Android Studio\jbr" }
if (-not $env:JAVA_HOME) { throw 'Ustaw JAVA_HOME na JDK 17.' }
$gradle = Join-Path $PSScriptRoot '.tools\gradle-8.7\bin\gradle.bat'
if (-not (Test-Path $gradle)) {
    $toolDir=Join-Path $PSScriptRoot '.tools'; New-Item -ItemType Directory -Force $toolDir | Out-Null
    $url='https://services.gradle.org/distributions/gradle-8.7-bin.zip'
    $zip=Join-Path $toolDir 'gradle-8.7-bin.zip'
    Invoke-WebRequest $url -OutFile $zip
    $expected=(Invoke-RestMethod "$url.sha256").ToString().Trim().Split(' ')[0]
    if ((Get-FileHash $zip -Algorithm SHA256).Hash -ne $expected) { throw 'Nieprawidlowa suma SHA256 Gradle.' }
    Expand-Archive $zip $toolDir -Force
}
& $gradle --no-daemon :app:assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Kompilacja nie powiodla sie.' }
Copy-Item 'app\build\outputs\apk\debug\app-debug.apk' 'USB_Audio_Monitor_v1.0.apk' -Force
Write-Host 'Gotowe: USB_Audio_Monitor_v1.0.apk'
