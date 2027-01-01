
set cpvar=".;..\..\;C:\\Program Files\\Java\jdk1.8.0_201\\lib\\tools.jar;C:\\Program Files\Java\\jdk1.8.0_201\\jre\lib\\rt.jar"

echo Build the base Java
"C:\\Program Files\\Java\\jdk1.8.0_201\\bin\\javac.exe" -Xlint:unchecked  -d ..\Classes -classpath %cpvar% *.java

echo Build the various Weng Java
"C:\\Program Files\\Java\\jdk1.8.0_201\\bin\\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Access\*.java

"C:\\Program Files\\Java\\jdk1.8.0_201\\bin\\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\CodeGen\*.java

"C:\\Program Files\\Java\\jdk1.8.0_201\\bin\\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Geometry\*.java

"C:\\Program Files\\Java\\jdk1.8.0_201\\bin\\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Math\*.java

"C:\\Program Files\\Java\\jdk1.8.0_201\\bin\\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\Modeler\*.java

"C:\\Program Files\\Java\\jdk1.8.0_201\\bin\\javac.exe" -Xlint:unchecked   -d ..\Classes -classpath %cpvar% .\Weng\System\*.java

"C:\\Program Files\\Java\\jdk1.8.0_201\\bin\\javac.exe" -Xlint:unchecked  -d ..\Classes -classpath %cpvar% .\Weng\RTL\*.java

"C:\\Program Files\\Java\\jdk1.8.0_201\\bin\\javac.exe" -Xlint:unchecked  -d ..\Classes -classpath %cpvar% .\Weng\DBAccess\*.java

echo Assemble into a JAR file
cd ..\Classes
"C:\\Program Files\\Java\\jdk1.8.0_201\\bin\\jar.exe" cf ..\..\\Debug\\dlls\\Weng.jar *
cd ..\\Source
