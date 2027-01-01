$ErrorActionPreference = 'Stop'
Set-Location $PSScriptRoot
New-Item -ItemType Directory -Force build/classes | Out-Null
javac --release 8 -d build/classes src/main/java/io/offlinedecimal/kit/DecimalKit.java src/test/java/io/offlinedecimal/kit/DecimalKitTest.java
if ($LASTEXITCODE -ne 0) { exit $LASTEXITCODE }
java -cp build/classes io.offlinedecimal.kit.DecimalKitTest
exit $LASTEXITCODE
