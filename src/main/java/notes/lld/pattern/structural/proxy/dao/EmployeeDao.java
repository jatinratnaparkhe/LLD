package notes.lld.pattern.structural.proxy.dao;

import notes.lld.pattern.structural.proxy.model.EmployeeDo;

public interface EmployeeDao {
    void create(String client, EmployeeDo employee) throws Exception;
    void delete(String client, int employeeId) throws Exception;
    EmployeeDo get(String client, int employeeId) throws Exception;
}
