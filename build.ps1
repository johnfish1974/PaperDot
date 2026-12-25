$ErrorActionPreference='Stop'
Set-Location -LiteralPath $PSScriptRoot
if(!$env:ANDROID_HOME){throw 'Set ANDROID_HOME to your Android SDK directory'}
$sdk=$env:ANDROID_HOME
$bt=Join-Path $sdk 'build-tools\36.0.0'
$platform=if($env:PAPERDOT_ANDROID_PLATFORM){$env:PAPERDOT_ANDROID_PLATFORM}else{'android-36'}
$lib=Join-Path $sdk "platforms\$platform\android.jar"
if(!(Test-Path $lib)){throw 'Install Android SDK Platform 36 or configure PAPERDOT_ANDROID_PLATFORM'}
if($env:JAVA_HOME){$env:Path="$env:JAVA_HOME\bin;$env:Path"}
function Verify {if($LASTEXITCODE){throw "Build command failed"}}
$dir=Join-Path $env:TEMP ("paperdot-public-"+[guid]::NewGuid())
[IO.Directory]::CreateDirectory($dir)|Out-Null
$files=Get-ChildItem android -Filter *.java | Select-Object -ExpandProperty FullName
javac -encoding UTF-8 -source 8 -target 8 -cp "$lib" -d "$dir" $files
Verify
$classes=Get-ChildItem "$dir\net\paperdot" -Filter *.class | Select-Object -ExpandProperty FullName
& "$bt\d8.bat" --min-api 26 --lib "$lib" --output "$dir" $classes
Verify
& "$bt\aapt2.exe" compile --dir res -o "$dir\compiled-res.zip"
Verify
& "$bt\aapt2.exe" link -I "$lib" --manifest AndroidManifest.xml -o "$dir\resource.apk" "$dir\compiled-res.zip"
Verify
python merge_dex.py "$dir"
Verify
& "$bt\zipalign.exe" -f 4 "$dir\resource.apk" "$dir\aligned.apk"
Verify
# A local debug key only, NOT a distribution signing key.
$keypath=Join-Path $HOME '.android\paperdot-public-debug.keystore'
[IO.Directory]::CreateDirectory((Split-Path $keypath))|Out-Null
if (!(Test-Path $keypath)) {keytool -genkeypair -keystore "$keypath" -storepass android -keypass android -alias pd -keyalg RSA -keysize 3072 -dname "CN=PaperDot Public Development" -validity 10000; Verify}
& "$bt\apksigner.bat" sign --ks "$keypath" --ks-key-alias pd --ks-pass pass:android --key-pass pass:android --out PaperDot.apk "$dir\aligned.apk"
Verify
& "$bt\apksigner.bat" verify --verbose --print-certs PaperDot.apk
Verify
