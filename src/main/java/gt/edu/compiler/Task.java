package gt.edu.compiler;

import java.util.ArrayList;
import java.util.List;

public class Task {
    private final String name;
    private final int duration;
    private final List<String> dependencies = new ArrayList<>();

    public Task(String name, int duration) {
        this.name = name;
        this.duration = duration;
    }

    public String getName() {
        return name;
    }

    public int getDuration() {
        return duration;
    }

    public List<String> getDependencies() {
        return dependencies;
    }

    public void addDependency(String dependency) {
        dependencies.add(dependency);
    }
}
