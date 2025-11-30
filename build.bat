@echo off
REM Build script for Windows

echo Building ToDo List App for Windows...
call gradlew.bat clean buildAll

echo.
echo Build complete! Executable JAR created at:
echo   build\libs\ToDoList-1.0-all.jar
echo.
echo To run the application:
echo   java -jar build\libs\ToDoList-1.0-all.jar

pause

