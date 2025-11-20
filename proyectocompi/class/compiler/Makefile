# Generar el scanner
scanner:
	jflex scanner/Scanner.flex
	move scanner\Scanner.java scanner\Scanner.java

# Compilar todo el proyecto
build: scanner
	javac compiler/*.java scanner/*.java

# Ejecutar el programa (requiere build previo)
run:
	java compiler.Main test.minic

# Limpieza de .class y scanner generado
clean:
	del /Q compiler\*.class
	del /Q scanner\*.class
