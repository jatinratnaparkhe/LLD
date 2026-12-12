package notes.lld.pattern.structural.proxy.model;

import java.util.ArrayList;
import java.util.List;

public class EmployeeManager {
    public static List<EmployeeDo> employees = new ArrayList<>();

    public static EmployeeDo getEmployee(int employeeId) {
        for(EmployeeDo employee: employees) {
            if(employee.getId() == employeeId) {
                return employee;
            }
        }
        throw new IllegalArgumentException("No such employee present in the system");
    }

    public static void printEmployees() {
        for(EmployeeDo employee: employees) {
            System.out.println(employee);
        }
    }
}
