$ErrorActionPreference='Stop'
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force obj/source/assets,obj/source/res/drawable | Out-Null
Copy-Item 0.jpg,1.jpg,2.jpg obj/source/assets -Force
Copy-Item mark.png obj/source/res/drawable -Force
New-Item -ItemType Directory -Force ./outputs | Out-Null
$env:JAVA_HOME=(Resolve-Path ./jdk17*).Path
$env:Path="$env:JAVA_HOME\bin;$PWD\android-14;$env:Path"
$jar='./android-34/android.jar'
New-Item -ItemType Directory -Force ./obj | Out-Null
function Check-Build {if($LASTEXITCODE){throw 'Build failed'}}
if(!(Test-Path ./orbit.jks)){
$pw=[guid]::NewGuid().ToString()
Set-Content ./pass.txt $pw -Encoding ascii
keytool -genkeypair -alias orbit -keyalg RSA -keystore ./orbit.jks -storepass $pw -dname CN=Orbit -validity 10000
Check-Build}
aapt2 compile --dir obj/source/res -o ./compiled.zip
Check-Build
aapt2 link -I $jar --manifest AndroidManifest.xml -A obj/source/assets -o ./obj/base.apk ./compiled.zip
Check-Build
javac -encoding UTF-8 -source 8 -target 8 -bootclasspath $jar -d ./obj Deck.java
Check-Build
$files=(Get-ChildItem ./obj/local/orbit/deck/*.class).FullName
java -cp ./android-14/lib/d8.jar com.android.tools.r8.D8 --lib $jar --min-api 26 --output ./obj $files
Check-Build
Set-Location ./obj
jar uf base.apk classes.dex
Check-Build
zipalign -f 4 base.apk aligned.apk
Check-Build
java -jar ../android-14/lib/apksigner.jar sign --ks ../orbit.jks --ks-pass file:../pass.txt --v4-signing-enabled false --out ../outputs/Orbit.apk aligned.apk
Check-Build
java -jar ../android-14/lib/apksigner.jar verify ../outputs/Orbit.apk
Check-Build
