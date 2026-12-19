#!/bin/sh
# Builds and runs QuizMaster (needs JDK 11+)
cd "$(dirname "$0")"
mkdir -p out
javac -encoding UTF-8 -d out $(find src -name '*.java') && java -cp out quizapp.Main
