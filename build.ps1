param(
  [string]$OutJar = (Join-Path $PSScriptRoot "build\gtsrage-2.0.0-forge-1.20.1.jar"),
  [string]$JdkDir = "$env:USERPROFILE/AppData/Roaming/.minecraft/runtime/java/zulu-openjdk-17/windows-x64/zulu-openjdk-17/bin",
  [string]$McDir = "$env:USERPROFILE/Desktop/.minecraft",
  [string]$ForgeVersionDir = "1.20.1-Forge_47.4.32"
)

$ErrorActionPreference = "Stop"
$jdk = $JdkDir
$javac = "$jdk\javac.exe"
$jarExe = "$jdk\jar.exe"
$mc = $McDir
$fvd = $ForgeVersionDir

$eventbus = Get-ChildItem "$mc\libraries\net\minecraftforge\eventbus" -Recurse -Filter "*.jar" | Select-Object -First 1 -ExpandProperty FullName
$forgespi = Get-ChildItem "$mc\libraries\net\minecraftforge\forgespi" -Recurse -Filter "*.jar" | Select-Object -First 1 -ExpandProperty FullName
$fmlloader = Get-ChildItem "$mc\libraries\net\minecraftforge\fmlloader" -Recurse -Filter "*.jar" | Select-Object -First 1 -ExpandProperty FullName
$mergetool = Get-ChildItem "$mc\libraries\net\minecraftforge\mergetool" -Recurse -Filter "*-api.jar" | Select-Object -First 1 -ExpandProperty FullName
$nettyBuf = Get-ChildItem "$mc\libraries\io\netty\netty-buffer" -Recurse -Filter "*.jar" | Select-Object -First 1 -ExpandProperty FullName
$nettyCommon = Get-ChildItem "$mc\libraries\io\netty\netty-common" -Recurse -Filter "*.jar" | Select-Object -First 1 -ExpandProperty FullName
$cpList = @(
  "$mc\versions\$fvd\mods\Giantess-Toki-and-More-4.3.0-forge-1.20.1.jar",
  "$mc\versions\$fvd\mods\geckolib-forge-1.20.1-4.8.6.jar",
  "$mc\libraries\net\minecraftforge\forge\1.20.1-47.4.32\forge-1.20.1-47.4.32-universal.jar",
  "$mc\libraries\net\minecraftforge\forge\1.20.1-47.4.32\forge-1.20.1-47.4.32-client.jar",
  "$mc\libraries\net\minecraft\client\1.20.1-20230612.114412\client-1.20.1-20230612.114412-srg.jar",
  "$mc\libraries\org\spongepowered\mixin\0.8.5\mixin-0.8.5.jar",
  $eventbus,
  $forgespi,
  $fmlloader,
  $mergetool,
  $nettyBuf,
  $nettyCommon,
  "$mc\libraries\net\minecraftforge\fmlcore\1.20.1-47.4.32\fmlcore-1.20.1-47.4.32.jar",
  "$mc\libraries\net\minecraftforge\javafmllanguage\1.20.1-47.4.32\javafmllanguage-1.20.1-47.4.32.jar",
  "$mc\libraries\com\mojang\brigadier\1.1.8\brigadier-1.1.8.jar",
  "$mc\libraries\com\mojang\logging\1.1.1\logging-1.1.1.jar",
  "$mc\libraries\org\slf4j\slf4j-api\2.0.1\slf4j-api-2.0.1.jar",
  "$mc\libraries\com\electronwill\night-config\core\3.6.4\core-3.6.4.jar",
  "$mc\libraries\com\electronwill\night-config\toml\3.6.4\toml-3.6.4.jar",
  "$mc\libraries\org\apache\logging\log4j\log4j-api\2.19.0\log4j-api-2.19.0.jar"
)
$cp = ($cpList | Where-Object { $_ -and (Test-Path $_) }) -join ";"

$root = $PSScriptRoot
$outClasses = Join-Path $root "build\classes"
$resDir = Join-Path $root "src\main\resources"

if (Test-Path $outClasses) { Remove-Item $outClasses -Recurse -Force }
New-Item -ItemType Directory -Path $outClasses -Force | Out-Null

$sources = Get-ChildItem (Join-Path $root "src\main\java") -Recurse -Filter "*.java" | Select-Object -ExpandProperty FullName
& $javac -encoding UTF-8 --release 17 -proc:none -cp $cp -d $outClasses $sources
if ($LASTEXITCODE -ne 0) { throw "javac failed ($LASTEXITCODE)" }

Copy-Item "$resDir\*" $outClasses -Recurse -Force
& $jarExe cfm $OutJar "$resDir\META-INF\MANIFEST.MF" -C $outClasses .
if ($LASTEXITCODE -ne 0) { throw "jar failed ($LASTEXITCODE)" }

Write-Host "Built: $OutJar"
