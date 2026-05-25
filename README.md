# GestorPro DSL Compiler

Compilador para un lenguaje específico de dominio orientado a gestión de proyectos.

Carnet usado: 0900-23-12437  
Terminación: 7  
Variación asignada: opción 4, lenguaje para gestión de proyectos.

## Requisitos

- Java JDK 17 o superior
- Maven
- ANTLR 4, configurado por Maven

## Ejecutar

```bash
mvn clean generate-sources compile
mvn exec:java -Dexec.args="examples/valido.gp"
```

Pruebas de errores:

```bash
mvn exec:java -Dexec.args="examples/error_lexico.gp"
mvn exec:java -Dexec.args="examples/error_sintactico.gp"
mvn exec:java -Dexec.args="examples/error_semantico.gp"
```

## Descripción del lenguaje

El lenguaje se llama GestorPro y sirve para declarar proyectos, tareas, dependencias, recursos, asignaciones e hitos.

Ejemplo:

```txt
proyecto "Sistema de Inventario" {
    tarea Analisis duracion 3;
    tarea Backend duracion 6 depende Analisis;
    recurso Carlos rol "Programador backend";
    asignar Backend a Carlos;
    hito EntregaFinal fecha "2026-06-30";
    reporte;
}
```

## Palabras reservadas

- proyecto
- tarea
- duracion
- depende
- recurso
- rol
- asignar
- a
- hito
- fecha
- reporte

## Tipos de datos

- ID: nombres de tareas, recursos e hitos.
- INT: duración de tareas en días.
- STRING: textos entre comillas.
- DATE: se maneja como STRING validado semánticamente con formato YYYY-MM-DD.

## Gramática EBNF resumida

```ebnf
programa       = "proyecto" STRING "{" sentencia* "}" EOF ;
sentencia      = tarea | recurso | asignacion | hito | reporte ;
tarea          = "tarea" ID "duracion" INT ["depende" listaIds] ";" ;
recurso        = "recurso" ID ["rol" STRING] ";" ;
asignacion     = "asignar" ID "a" ID ";" ;
hito           = "hito" ID "fecha" STRING ";" ;
reporte        = "reporte" ";" ;
listaIds       = ID {"," ID} ;
```

## Fases del compilador

### 1. Análisis léxico

ANTLR reconoce tokens como palabras reservadas, identificadores, enteros, cadenas, signos de puntuación y comentarios.

### 2. Análisis sintáctico

El parser valida que el programa cumpla la estructura definida en `ProjectManager.g4`.

### 3. Análisis semántico

Se implementa una tabla de símbolos y validaciones:

- No declarar tareas repetidas.
- No declarar recursos repetidos.
- No declarar hitos repetidos.
- Validar que las dependencias existan.
- Validar que una tarea no dependa de sí misma.
- Validar que las asignaciones usen tareas y recursos existentes.
- Validar fechas con formato YYYY-MM-DD.
- Detectar ciclos de dependencias.

### 4. Traducción dirigida por la sintaxis

El compilador genera:

- Código intermedio estilo instrucciones.
- JSON con proyecto, tareas, recursos, asignaciones, hitos y orden de ejecución.

## Estructura del proyecto

```txt
src/main/antlr4/gt/edu/compiler/ProjectManager.g4
src/main/java/gt/edu/compiler/Main.java
src/main/java/gt/edu/compiler/SemanticAnalyzer.java
src/main/java/gt/edu/compiler/CodeGenerator.java
src/main/java/gt/edu/compiler/SymbolTable.java
src/main/java/gt/edu/compiler/Task.java
src/main/java/gt/edu/compiler/Resource.java
src/main/java/gt/edu/compiler/Milestone.java
src/main/java/gt/edu/compiler/Assignment.java
examples/valido.gp
examples/error_lexico.gp
examples/error_sintactico.gp
examples/error_semantico.gp
```
