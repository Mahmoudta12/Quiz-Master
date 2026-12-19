@echo off
rem Builds and runs QuizMaster (needs JDK 11+)
cd /d "%~dp0"
if not exist out mkdir out
dir /s /b src\*.java > sources.txt
javac -encoding UTF-8 -d out @sources.txt
if errorlevel 1 (
  echo Build failed. Make sure the JDK is installed and javac is on your PATH.
  pause
  exit /b 1
)
del sources.txt
java -cp out quizapp.Main
