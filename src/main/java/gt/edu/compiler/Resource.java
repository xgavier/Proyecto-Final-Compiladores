package gt.edu.compiler;

public class Resource {
    private final String name;
    private final String role;

    public Resource(String name, String role) {
        this.name = name;
        this.role = role;
    }

    public String getName() {
        return name;
    }

    public String getRole() {
        return role;
    }
}
