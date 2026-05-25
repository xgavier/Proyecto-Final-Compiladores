package gt.edu.compiler;

public class Assignment {
    private final String taskName;
    private final String resourceName;

    public Assignment(String taskName, String resourceName) {
        this.taskName = taskName;
        this.resourceName = resourceName;
    }

    public String getTaskName() {
        return taskName;
    }

    public String getResourceName() {
        return resourceName;
    }
}
