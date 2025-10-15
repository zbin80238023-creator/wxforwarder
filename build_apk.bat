@echo off
echo Building WxForwarder APK...

REM 检查是否有 Android SDK
if not exist "%ANDROID_HOME%" (
    echo Error: ANDROID_HOME not set. Please install Android Studio or set ANDROID_HOME.
    pause
    exit /b 1
)

REM 检查是否有 Java
java -version >nul 2>&1
if errorlevel 1 (
    echo Error: Java not found. Please install JDK 17 or later.
    pause
    exit /b 1
)

REM 创建 Gradle Wrapper（如果不存在）
if not exist "gradlew.bat" (
    echo Creating Gradle Wrapper...
    gradle wrapper --gradle-version 8.6
)

REM 构建 APK
echo Building Debug APK...
call gradlew.bat assembleDebug

if exist "app\build\outputs\apk\debug\app-debug.apk" (
    echo.
    echo SUCCESS! APK generated at:
    echo %CD%\app\build\outputs\apk\debug\app-debug.apk
    echo.
    echo You can now install this APK on your OPPO A58.
) else (
    echo.
    echo ERROR: APK not generated. Check the build output above.
)

pause
