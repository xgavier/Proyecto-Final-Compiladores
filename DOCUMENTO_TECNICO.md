# Documento técnico: GestorPro DSL

## 1. Datos generales

**Proyecto:** Diseño e implementación de un compilador para un lenguaje específico de dominio.  
**Carnet:** 0900-23-12437.  
**Terminación:** 7.  
**Variación asignada:** Lenguaje para gestión de proyectos.  
**Nombre del lenguaje:** GestorPro.

## 2. Objetivo del lenguaje

GestorPro permite describir proyectos mediante tareas, duración, dependencias, recursos humanos, asignaciones e hitos. El compilador valida el programa fuente y genera una salida útil en forma de código intermedio y JSON.

## 3. Sintaxis del lenguaje

Un programa inicia con la palabra reservada `proyecto`, seguida del nombre del proyecto y un bloque entre llaves.

```txt
proyecto "Nombre del proyecto" {
    tarea Analisis duracion 3;
    recurso Carlos rol "Backend";
    asignar Analisis a Carlos;
    hito Entrega fecha "2026-06-30";
    reporte;
}
```

## 4. Palabras reservadas

| Palabra | Uso |
|---|---|
| proyecto | Inicia la definición del proyecto |
| tarea | Declara una tarea |
| duracion | Define duración en días |
| depende | Define dependencias entre tareas |
| recurso | Declara un recurso/persona |
| rol | Define el rol de un recurso |
| asignar | Asigna una tarea a un recurso |
| a | Conecta tarea con recurso en una asignación |
| hito | Declara un hito del proyecto |
| fecha | Define la fecha de un hito |
| reporte | Solicita generación de reporte |

## 5. Tipos de datos

| Tipo | Descripción | Ejemplo |
|---|---|---|
| ID | Identificador | Backend |
| INT | Número entero | 5 |
| STRING | Texto entre comillas | "Programador backend" |
| DATE | Fecha validada como texto | "2026-06-30" |

## 6. EBNF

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

## 7. Análisis léxico

El lexer reconoce palabras reservadas, identificadores, enteros, cadenas, símbolos y comentarios. Los espacios y saltos de línea se ignoran.

Ejemplos de tokens:

| Token | Patrón |
|---|---|
| ID | `[a-zA-Z_][a-zA-Z0-9_]*` |
| INT | `[0-9]+` |
| STRING | Texto entre comillas dobles |
| SEMI | `;` |
| COMMA | `,` |
| LBRACE | `{` |
| RBRACE | `}` |

## 8. Análisis sintáctico

El parser comprueba que el programa cumpla la gramática. Por ejemplo, una tarea debe tener esta forma:

```txt
tarea Backend duracion 6 depende Diseno;
```

Si falta el punto y coma o una palabra reservada, el parser genera error sintáctico.

## 9. Análisis semántico

La clase `SemanticAnalyzer` crea una tabla de símbolos y valida reglas que no se pueden comprobar solo con gramática:

- Tareas duplicadas.
- Recursos duplicados.
- Hitos duplicados.
- Dependencias inexistentes.
- Tareas que dependen de sí mismas.
- Asignaciones a tareas inexistentes.
- Asignaciones a recursos inexistentes.
- Fechas inválidas.
- Ciclos de dependencias.

## 10. Tabla de símbolos

La tabla de símbolos almacena:

- Nombre del proyecto.
- Mapa de tareas.
- Mapa de recursos.
- Mapa de hitos.
- Lista de asignaciones.
- Lista de errores semánticos.

## 11. Traducción dirigida por la sintaxis

El compilador genera dos salidas:

### Código intermedio

```txt
PROYECTO = "Sistema de Inventario"
t1 = CREAR_TAREA Analisis, 3
AGREGAR_DEPENDENCIA Backend, Diseno
CREAR_RECURSO Carlos, "Programador backend"
ASIGNAR Backend, Carlos
GENERAR_REPORTE
```

### JSON

```json
{
  "proyecto": "Sistema de Inventario",
  "tareas": [],
  "recursos": [],
  "asignaciones": [],
  "hitos": [],
  "ordenEjecucion": []
}
```

## 12. Programas de prueba

### Programa válido

Archivo: `examples/valido.gp`

### Programa con error léxico

Archivo: `examples/error_lexico.gp`

### Programa con error sintáctico

Archivo: `examples/error_sintactico.gp`

### Programa con error semántico

Archivo: `examples/error_semantico.gp`

## 13. Conclusión

GestorPro cumple las fases principales de un compilador: análisis léxico, análisis sintáctico, análisis semántico y generación de código. El lenguaje es pequeño, claro y adecuado para demostrar los conceptos de compiladores aplicados a gestión de proyectos.
