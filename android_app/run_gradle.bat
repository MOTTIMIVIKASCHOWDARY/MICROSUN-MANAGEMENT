@echo off
set "JAVA_HOME=C:\Users\welcome\.jdks\jbr-21.0.11"
set "PATH=%JAVA_HOME%\bin;%PATH%"
call gradlew.bat %*
