package gt.edu.compiler;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SymbolTable {
    private String projectName;
    private final Map<String, Task> tasks = new LinkedHashMap<>();
    private final Map<String, Resource> resources = new LinkedHashMap<>();
    private final Map<String, Milestone> milestones = new LinkedHashMap<>();
    private final List<Assignment> assignments = new ArrayList<>();
    private final List<String> semanticErrors = new ArrayList<>();

    public String getProjectName() {
        return projectName;
    }

    public void setProjectName(String projectName) {
        this.projectName = projectName;
    }

    public Map<String, Task> getTasks() {
        return tasks;
    }

    public Map<String, Resource> getResources() {
        return resources;
    }

    public Map<String, Milestone> getMilestones() {
        return milestones;
    }

    public List<Assignment> getAssignments() {
        return assignments;
    }

    public List<String> getSemanticErrors() {
        return semanticErrors;
    }

    public boolean hasErrors() {
        return !semanticErrors.isEmpty();
    }

    public void addError(String error) {
        semanticErrors.add(error);
    }

    public void addTask(Task task) {
        if (tasks.containsKey(task.getName())) {
            addError("La tarea '" + task.getName() + "' ya fue declarada.");
            return;
        }
        tasks.put(task.getName(), task);
    }

    public void addResource(Resource resource) {
        if (resources.containsKey(resource.getName())) {
            addError("El recurso '" + resource.getName() + "' ya fue declarado.");
            return;
        }
        resources.put(resource.getName(), resource);
    }

    public void addMilestone(Milestone milestone) {
        if (milestones.containsKey(milestone.getName())) {
            addError("El hito '" + milestone.getName() + "' ya fue declarado.");
            return;
        }
        milestones.put(milestone.getName(), milestone);
    }

    public void addAssignment(Assignment assignment) {
        assignments.add(assignment);
    }
}
