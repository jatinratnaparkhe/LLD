package notes.lld.pattern.structural.proxy.model;

public class EmployeeDo {
    private static int idCounter = 0;
    private final int id;
    private final String name;

    public EmployeeDo() {
        this.id = ++idCounter;
        this.name = "Employee_" + id;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return "EmployeeDo{" +
                "id=" + id +
                ", name='" + name + '\'' +
                '}';
    }
}
