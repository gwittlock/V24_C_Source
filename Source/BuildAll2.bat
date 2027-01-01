
set cpvar=".;..\..\;C:\jdk1.7.0_51\lib\tools.jar;C:\jdk1.7.0_51\jre\lib\rt.jar"

echo Build the base Java
"C:\jdk1.7.0_51\bin\javac.exe" -Xlint:unchecked  -d ..\Classes -classpath %cpvar% *.java

echo Build the various Weng Java
"C:\jdk1.7.0_51\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Access\*.java

"C:\jdk1.7.0_51\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\CodeGen\*.java

"C:\jdk1.7.0_51\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Geometry\*.java

"C:\jdk1.7.0_51\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Math\*.java

"C:\jdk1.7.0_51\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Modeler\*.java

"C:\jdk1.7.0_51\bin\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\System\*.java

"C:\jdk1.7.0_51\bin\javac.exe" -Xlint:unchecked  -d ..\Classes -classpath %cpvar% .\Weng\RTL\*.java

echo Assemble into a JAR file
cd ..\Classes
"C:\jdk1.7.0_51\bin\jar.exe" cf ..\..\Debug\dlls\Weng.jar *
cd ..\Source
