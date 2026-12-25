$ErrorActionPreference = 'Stop'
Set-Location (Join-Path $PSScriptRoot '..')
mvn clean test
if ($LASTEXITCODE -ne 0) { throw 'Tests failed' }
$out = 'target/CG-Task4'
New-Item -ItemType Directory -Path "$out/lib" | Out-Null
jar --create --file "$out/lib/viewer.jar" -C target/classes .
if ($LASTEXITCODE -ne 0) { throw 'JAR failed' }
Copy-Item packaging/Start.cmd $out
Copy-Item demo $out -Recurse
foreach ($mod in 'base','controls','graphics','fxml') {
    Invoke-WebRequest "https://repo.maven.apache.org/maven2/org/openjfx/javafx-$mod/17.0.0.1/javafx-$mod-17.0.0.1-win.jar" -OutFile "$out/lib/javafx-$mod.jar"
}
Invoke-WebRequest 'https://api.adoptium.net/v3/binary/latest/17/ga/windows/x64/jre/hotspot/normal/eclipse' -OutFile 'target/jre.zip'
Expand-Archive 'target/jre.zip' 'target/jre'
$runtime = Get-ChildItem 'target/jre' -Directory | Select-Object -First 1
Move-Item $runtime.FullName "$out/runtime"
Compress-Archive -Path $out -DestinationPath 'target/CG-Task4-Windows.zip'
