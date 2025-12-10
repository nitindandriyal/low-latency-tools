@echo off
rem build-rdtsc.bat — run once
echo Building rdtsc.dll...
cl /O2 /MD /LD "src\main\c\rdtsc.c" /Fe:rdtsc.dll ^
   /I"%JAVA_HOME%\include" /I"%JAVA_HOME%\include\win32" ^
   /link /DLL /MACHINE:X64

if %errorlevel%==0 (
    echo SUCCESS → rdtsc.dll created
    copy rdtsc.dll target\classes\ >nul
    echo Copied to target\classes
) else (
    echo FAILED – do you have Visual Studio 2022 with C++ tools?
)
pause