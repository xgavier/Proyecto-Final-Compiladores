package gt.edu.compiler;

public class Milestone {
    private final String name;
    private final String date;

    public Milestone(String name, String date) {
        this.name = name;
        this.date = date;
    }

    public String getName() {
        return name;
    }

    public String getDate() {
        return date;
    }
}
