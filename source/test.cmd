@echo off
rem SheetNav + EnglishPick + EnglishSpace unit tests (plain Java, no Android SDK / JUnit required)
rem 2026-12-15: also compile/run EnglishPickTest, the regression for picking an English
rem   candidate while a prefix is still on screen (JhfImeService.commitSmartCand +
rem   EnglishPick.dropLength). Details of the fix are logged in the Java file headers.
rem 2026-12-15: EnglishSpaceTest covers the "english_space_after_word" toggle logic
rem   (space insertion gating, double-space prevention, bigram re-trigger shape).
rem 2026-12-16: AssociationHabitTest covers the habit-learning core (contextKey /
rem   record / boost re-ranking / capacity eviction / serialize round-trip).
rem Requires: JAVA_HOME pointing to a JDK 17 install
setlocal
if not exist "%JAVA_HOME%\bin\javac.exe" (
    echo ERROR: set JAVA_HOME to a JDK 17 installation
    exit /b 1
)
set "PATH=%JAVA_HOME%\bin;%PATH%"
set ROOT=%~dp0
set OUT=%ROOT%out\test-classes
rmdir /s /q "%OUT%" 2>nul
mkdir "%OUT%" 2>nul
javac --release 11 -encoding UTF-8 -d "%OUT%" "%ROOT%app\src\main\java\com\jhf\jiehuafa\SheetNav.java" "%ROOT%app\src\test\java\com\jhf\jiehuafa\SheetNavTest.java" || exit /b 1
java -cp "%OUT%" com.jhf.jiehuafa.SheetNavTest || exit /b 1
javac --release 11 -encoding UTF-8 -d "%OUT%" "%ROOT%app\src\main\java\com\jhf\jiehuafa\association\EnglishPick.java" "%ROOT%app\src\test\java\com\jhf\jiehuafa\association\EnglishPickTest.java" || exit /b 1
java -cp "%OUT%" com.jhf.jiehuafa.association.EnglishPickTest || exit /b 1
javac --release 11 -encoding UTF-8 -d "%OUT%" "%ROOT%app\src\main\java\com\jhf\jiehuafa\association\EnglishPick.java" "%ROOT%app\src\test\java\com\jhf\jiehuafa\association\EnglishSpaceTest.java" || exit /b 1
java -cp "%OUT%" com.jhf.jiehuafa.association.EnglishSpaceTest || exit /b 1
javac --release 11 -encoding UTF-8 -d "%OUT%" "%ROOT%app\src\main\java\com\jhf\jiehuafa\association\AssociationHabit.java" "%ROOT%app\src\test\java\com\jhf\jiehuafa\association\AssociationHabitTest.java" || exit /b 1
java -cp "%OUT%" com.jhf.jiehuafa.association.AssociationHabitTest || exit /b 1
