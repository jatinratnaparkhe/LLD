package notes.lld.pattern.structural.proxy.dao;

import notes.lld.pattern.structural.proxy.model.EmployeeDo;
import notes.lld.pattern.structural.proxy.model.EmployeeManager;

public class EmployeeDaoImpl implements EmployeeDao {
    @Override
    public void create(String client, EmployeeDo employee) throws Exception {
        System.out.println(client + " CREATE Operation: {" + employee.getId() + ": " + employee.getName() + "}");
        EmployeeManager.employees.add(employee);
        System.out.println("CREATION SUCCESSFUL");
    }

    @Override
    public void delete(String client, int employeeId) throws Exception {
        System.out.println(client + " DELETE Operation: {" + employeeId + ": " + EmployeeManager.getEmployee(employeeId).getName() + "}");
        EmployeeManager.employees.remove(EmployeeManager.getEmployee(employeeId));
        System.out.println("DELETION SUCCESSFUL");
    }

    @Override
    public EmployeeDo get(String client, int employeeId) throws Exception {
        System.out.println(client + " GET Operation: {" + employeeId + ": " + EmployeeManager.getEmployee(employeeId).getName() + "}");
        System.out.println("FETCH SUCCESSFUL");
        return EmployeeManager.getEmployee(employeeId);
    }
}
