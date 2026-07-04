@REM ============================================================================
@REM Maven Wrapper for Windows
@REM ============================================================================

@echo off
setlocal enabledelayedexpansion

set DIRNAME=%~dp0
if "%DIRNAME%"=="" set DIRNAME=.

set MAVEN_HOME=%DIRNAME%.mvn
set MAVEN_WRAPPER_JAR=%MAVEN_HOME%\wrapper\maven-wrapper.jar
set MAVEN_WRAPPER_PROPERTIES=%MAVEN_HOME%\wrapper\maven-wrapper.properties
set MAVEN_HOME_LOCAL=%MAVEN_HOME%\bin

if not exist "%MAVEN_WRAPPER_JAR%" (
    echo Downloading Maven...
    powershell -Command "(New-Object System.Net.ServicePointManager).SecurityProtocol = [System.Net.ServicePointManager]::SecurityProtocol -bor 3072; (New-Object System.Net.WebClient).DownloadFile('https://repo.maven.apache.org/maven2/org/apache/maven/wrapper/maven-wrapper/3.1.1/maven-wrapper-3.1.1.jar', '%MAVEN_WRAPPER_JAR%')"
)

set MAVEN_OPTS=
for /f "tokens=1,*" %%a in ('type "%MAVEN_WRAPPER_PROPERTIES%" 2^>nul ^| find "="') do (
    if "%%a"=="distributionUrl" set MAVEN_DIST_URL=%%b
)

if "%MAVEN_DIST_URL%"=="" set MAVEN_DIST_URL=https://repo.maven.apache.org/maven2/org/apache/maven/apache-maven/3.9.4/apache-maven-3.9.4-bin.zip

java -cp "%MAVEN_WRAPPER_JAR%" "-Dmaven.multiModuleProjectDirectory=%DIRNAME%" org.apache.maven.wrapper.MavenWrapperMain %*
endlocal
