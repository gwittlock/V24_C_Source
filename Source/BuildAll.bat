
set cpvar=".;..\..\;C:\Program Files (x86)\Java\jdk1.8.0_191\lib\tools.jar;C:\Program Files (x86)\Java\jdk1.8.0_191\jre\lib\rt.jar"

echo Build the base Java
"c:\Program Files (x86)\Java\jdk1.8.0_191\bin\javac.exe" -Xlint:unchecked  -d ..\Classes -classpath %cpvar% *.java

echo Build the various Weng Java
"c:\Program Files (x86)\Java\jdk1.8.0_191\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Access\*.java

"c:\Program Files (x86)\Java\jdk1.8.0_191\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\CodeGen\*.java

"c:\Program Files (x86)\Java\jdk1.8.0_191\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Geometry\*.java

"c:\Program Files (x86)\Java\jdk1.8.0_191\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Math\*.java

"c:\Program Files (x86)\Java\jdk1.8.0_191\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Modeler\*.java

"c:\Program Files (x86)\Java\jdk1.8.0_191\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\System\*.java

"c:\Program Files (x86)\Java\jdk1.8.0_191\bin\javac.exe" -Xlint:unchecked  -d ..\Classes -classpath %cpvar% .\Weng\RTL\*.java

"c:\Program Files (x86)\Java\jdk1.8.0_191\bin\javac.exe" -Xlint:unchecked  -d ..\Classes -classpath %cpvar% .\Weng\DBAccess\*.java

echo Assemble into a JAR file
cd ..\Classes
"c:\Program Files (x86)\Java\jdk1.8.0_191\bin\jar.exe" cf ..\..\Debug\dlls\Weng.jar *
cd ..\Source
