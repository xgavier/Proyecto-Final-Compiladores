package gt.edu.compiler;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CodeGenerator {
    private final SymbolTable symbols;

    public CodeGenerator(SymbolTable symbols) {
        this.symbols = symbols;
    }

    public String generateJson() {
        StringBuilder json = new StringBuilder();
        json.append("{\n");
        json.append("  \"proyecto\": \"").append(escape(symbols.getProjectName())).append("\",\n");

        json.append("  \"tareas\": [\n");
        int i = 0;
        for (Task task : symbols.getTasks().values()) {
            json.append("    {\n");
            json.append("      \"nombre\": \"").append(escape(task.getName())).append("\",\n");
            json.append("      \"duracion\": ").append(task.getDuration()).append(",\n");
            json.append("      \"dependencias\": ").append(toJsonArray(task.getDependencies())).append("\n");
            json.append("    }");
            if (++i < symbols.getTasks().size()) json.append(",");
            json.append("\n");
        }
        json.append("  ],\n");

        json.append("  \"recursos\": [\n");
        i = 0;
        for (Resource resource : symbols.getResources().values()) {
            json.append("    {\"nombre\": \"").append(escape(resource.getName()))
                    .append("\", \"rol\": \"").append(escape(resource.getRole())).append("\"}");
            if (++i < symbols.getResources().size()) json.append(",");
            json.append("\n");
        }
        json.append("  ],\n");

        json.append("  \"asignaciones\": [\n");
        i = 0;
        for (Assignment assignment : symbols.getAssignments()) {
            json.append("    {\"tarea\": \"").append(escape(assignment.getTaskName()))
                    .append("\", \"recurso\": \"").append(escape(assignment.getResourceName())).append("\"}");
            if (++i < symbols.getAssignments().size()) json.append(",");
            json.append("\n");
        }
        json.append("  ],\n");

        json.append("  \"hitos\": [\n");
        i = 0;
        for (Milestone milestone : symbols.getMilestones().values()) {
            json.append("    {\"nombre\": \"").append(escape(milestone.getName()))
                    .append("\", \"fecha\": \"").append(escape(milestone.getDate())).append("\"}");
            if (++i < symbols.getMilestones().size()) json.append(",");
            json.append("\n");
        }
        json.append("  ],\n");

        json.append("  \"ordenEjecucion\": ").append(toJsonArray(getExecutionOrder())).append("\n");
        json.append("}\n");
        return json.toString();
    }

    public String generateIntermediateCode() {
        StringBuilder code = new StringBuilder();
        code.append("// Código intermedio de tres direcciones / instrucciones\n");
        code.append("PROYECTO = \"").append(symbols.getProjectName()).append("\"\n");

        int temp = 1;
        for (Task task : symbols.getTasks().values()) {
            code.append("t").append(temp).append(" = CREAR_TAREA ")
                    .append(task.getName()).append(", ").append(task.getDuration()).append("\n");
            for (String dependency : task.getDependencies()) {
                code.append("AGREGAR_DEPENDENCIA ").append(task.getName()).append(", ").append(dependency).append("\n");
            }
            temp++;
        }

        for (Resource resource : symbols.getResources().values()) {
            code.append("CREAR_RECURSO ").append(resource.getName()).append(", \"").append(resource.getRole()).append("\"\n");
        }

        for (Assignment assignment : symbols.getAssignments()) {
            code.append("ASIGNAR ").append(assignment.getTaskName()).append(", ").append(assignment.getResourceName()).append("\n");
        }

        for (Milestone milestone : symbols.getMilestones().values()) {
            code.append("CREAR_HITO ").append(milestone.getName()).append(", ").append(milestone.getDate()).append("\n");
        }

        code.append("GENERAR_REPORTE\n");
        return code.toString();
    }

    private List<String> getExecutionOrder() {
        List<String> order = new ArrayList<>();
        Set<String> visited = new HashSet<>();
        for (String taskName : symbols.getTasks().keySet()) {
            dfs(taskName, visited, order);
        }
        return order;
    }

    private void dfs(String taskName, Set<String> visited, List<String> order) {
        if (visited.contains(taskName)) {
            return;
        }
        visited.add(taskName);
        Task task = symbols.getTasks().get(taskName);
        if (task != null) {
            for (String dependency : task.getDependencies()) {
                dfs(dependency, visited, order);
            }
        }
        order.add(taskName);
    }

    private String toJsonArray(List<String> values) {
        StringBuilder result = new StringBuilder("[");
        for (int i = 0; i < values.size(); i++) {
            result.append("\"").append(escape(values.get(i))).append("\"");
            if (i + 1 < values.size()) result.append(", ");
        }
        result.append("]");
        return result.toString();
    }

    private String escape(String value) {
        return value == null ? "" : value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
