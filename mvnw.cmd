@REM Maven Wrapper startup batch script
@echo off
setlocal enabledelayedexpansion

set MAVEN_VERSION=3.9.9
set WRAPPER_DIR=%USERPROFILE%\.m2\wrapper\dists\apache-maven-%MAVEN_VERSION%-bin
set MAVEN_HOME=!WRAPPER_DIR!\apache-maven-%MAVEN_VERSION%

if not exist "!MAVEN_HOME!\bin\mvn.cmd" (
    echo [INFO] Downloading Apache Maven %MAVEN_VERSION%...
    set MAVEN_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/%MAVEN_VERSION%/apache-maven-%MAVEN_VERSION%-bin.zip
    set MAVEN_ZIP=%TEMP%\apache-maven-%MAVEN_VERSION%-bin.zip
    powershell -Command "Invoke-WebRequest -Uri '!MAVEN_URL!' -OutFile '!MAVEN_ZIP!'"
    if not exist "!WRAPPER_DIR!" mkdir "!WRAPPER_DIR!"
    powershell -Command "Expand-Archive -Path '!MAVEN_ZIP!' -DestinationPath '!WRAPPER_DIR!' -Force"
    del "!MAVEN_ZIP!"
    echo [INFO] Maven downloaded successfully.
)

"!MAVEN_HOME!\bin\mvn.cmd" %*
