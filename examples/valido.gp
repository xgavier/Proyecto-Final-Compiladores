proyecto "Sistema de Inventario" {
    tarea Analisis duracion 3;
    tarea Diseno duracion 2 depende Analisis;
    tarea Backend duracion 6 depende Diseno;
    tarea Frontend duracion 5 depende Diseno;
    tarea Pruebas duracion 4 depende Backend, Frontend;

    recurso Carlos rol "Programador backend";
    recurso Maria rol "Programadora frontend";
    recurso Ana rol "QA";

    asignar Backend a Carlos;
    asignar Frontend a Maria;
    asignar Pruebas a Ana;

    hito EntregaFinal fecha "2026-06-30";
    reporte;
}
