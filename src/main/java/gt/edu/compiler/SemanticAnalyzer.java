package gt.edu.compiler;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.HashSet;
import java.util.Set;

public class SemanticAnalyzer extends ProjectManagerBaseVisitor<Void> {
    private final SymbolTable symbols = new SymbolTable();

    public SymbolTable getSymbols() {
        return symbols;
    }

    @Override
    public Void visitProgram(ProjectManagerParser.ProgramContext ctx) {
        symbols.setProjectName(cleanString(ctx.STRING().getText()));
        visitChildren(ctx);
        validateDependencies();
        validateAssignments();
        validateDependencyCycles();
        return null;
    }

    @Override
    public Void visitTaskDecl(ProjectManagerParser.TaskDeclContext ctx) {
        String taskName = ctx.ID().getText();
        int duration = Integer.parseInt(ctx.INT().getText());

        if (duration <= 0) {
            symbols.addError("La tarea '" + taskName + "' debe tener duración mayor a 0.");
        }

        Task task = new Task(taskName, duration);

        if (ctx.idList() != null) {
            for (var idNode : ctx.idList().ID()) {
                task.addDependency(idNode.getText());
            }
        }

        symbols.addTask(task);
        return null;
    }

    @Override
    public Void visitResourceDecl(ProjectManagerParser.ResourceDeclContext ctx) {
        String name = ctx.ID().getText();
        String role = ctx.STRING() != null ? cleanString(ctx.STRING().getText()) : "Sin rol";
        symbols.addResource(new Resource(name, role));
        return null;
    }
@Override
public Void visitAssignStmt(ProjectManagerParser.AssignStmtContext ctx) {
    String taskName = ctx.ID(0).getText();
    String resourceName = ctx.ID(1).getText();
    symbols.addAssignment(new Assignment(taskName, resourceName));
    return null;
}

    @Override
    public Void visitMilestoneDecl(ProjectManagerParser.MilestoneDeclContext ctx) {
        String name = ctx.ID().getText();
        String date = cleanString(ctx.STRING().getText());
        try {
            LocalDate.parse(date);
        } catch (DateTimeParseException ex) {
            symbols.addError("El hito '" + name + "' tiene fecha inválida. Usa formato YYYY-MM-DD.");
        }
        symbols.addMilestone(new Milestone(name, date));
        return null;
    }

    private void validateDependencies() {
        for (Task task : symbols.getTasks().values()) {
            for (String dependency : task.getDependencies()) {
                if (dependency.equals(task.getName())) {
                    symbols.addError("La tarea '" + task.getName() + "' no puede depender de sí misma.");
                }
                if (!symbols.getTasks().containsKey(dependency)) {
                    symbols.addError("La tarea '" + task.getName() + "' depende de '" + dependency + "', pero esa tarea no existe.");
                }
            }
        }
    }

    private void validateAssignments() {
        for (Assignment assignment : symbols.getAssignments()) {
            if (!symbols.getTasks().containsKey(assignment.getTaskName())) {
                symbols.addError("No se puede asignar la tarea '" + assignment.getTaskName() + "' porque no existe.");
            }
            if (!symbols.getResources().containsKey(assignment.getResourceName())) {
                symbols.addError("No se puede asignar el recurso '" + assignment.getResourceName() + "' porque no existe.");
            }
        }
    }

    private void validateDependencyCycles() {
        Set<String> visited = new HashSet<>();
        Set<String> active = new HashSet<>();

        for (String taskName : symbols.getTasks().keySet()) {
            if (hasCycle(taskName, visited, active)) {
                symbols.addError("Existe un ciclo de dependencias relacionado con la tarea '" + taskName + "'.");
                return;
            }
        }
    }

    private boolean hasCycle(String taskName, Set<String> visited, Set<String> active) {
        if (active.contains(taskName)) {
            return true;
        }
        if (visited.contains(taskName)) {
            return false;
        }

        visited.add(taskName);
        active.add(taskName);

        Task task = symbols.getTasks().get(taskName);
        if (task != null) {
            for (String dependency : task.getDependencies()) {
                if (symbols.getTasks().containsKey(dependency) && hasCycle(dependency, visited, active)) {
                    return true;
                }
            }
        }

        active.remove(taskName);
        return false;
    }

    private String cleanString(String text) {
        if (text == null || text.length() < 2) {
            return "";
        }
        return text.substring(1, text.length() - 1).replace("\\\"", "\"");
    }
}
