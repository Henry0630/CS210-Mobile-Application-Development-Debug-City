$ErrorActionPreference='Stop'
Push-Location (Join-Path $PSScriptRoot '..')
try{
    $src='app/src/main/java/city/debug/demo'
    & "$env:JAVA_HOME/bin/javac.exe" -encoding UTF-8 -d build/checks checks/Check.java checks/FieldCheck.java "$src/Jobs.java" "$src/Field.java"
    if($LASTEXITCODE){throw "Models did not compile"}
    foreach($suite in 'Check','FieldCheck'){
        & "$env:JAVA_HOME/bin/java.exe" -cp build/checks "city.debug.demo.$suite"
        if($LASTEXITCODE){throw "$suite failed"}
    }
    & "$env:JAVA_HOME/bin/javac.exe" -encoding UTF-8 -d build/civic checks/CivicCheck.java "$src/Field.java" "$src/Civic.java"
    if($LASTEXITCODE){throw "Civic did not compile"}
    & "$env:JAVA_HOME/bin/java.exe" -cp build/civic city.debug.demo.CivicCheck
    if($LASTEXITCODE){throw "CivicCheck failed"}
    & "$env:JAVA_HOME/bin/javac.exe" -encoding UTF-8 -d build/traffic checks/TrafficCheck.java "$src/Traffic.java"
    if($LASTEXITCODE){throw "Traffic did not compile"}
    & "$env:JAVA_HOME/bin/java.exe" -cp build/traffic city.debug.demo.TrafficCheck
    if($LASTEXITCODE){throw "TrafficCheck failed"}
    & "$env:JAVA_HOME/bin/javac.exe" -encoding UTF-8 -d build/notebook checks/NotebookCheck.java "$src/Notebook.java" "$src/Lessons.java" "$src/Jobs.java" "$src/Field.java"
    if($LASTEXITCODE){throw "Notebook did not compile"}
    & "$env:JAVA_HOME/bin/java.exe" -cp build/notebook city.debug.demo.NotebookCheck
    if($LASTEXITCODE){throw "NotebookCheck failed"}
}finally{Pop-Location}
