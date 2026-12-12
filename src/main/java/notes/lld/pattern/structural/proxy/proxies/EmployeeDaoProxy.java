package notes.lld.pattern.structural.proxy.proxies;

import notes.lld.pattern.structural.proxy.dao.EmployeeDao;
import notes.lld.pattern.structural.proxy.dao.EmployeeDaoImpl;
import notes.lld.pattern.structural.proxy.model.EmployeeDo;

public class EmployeeDaoProxy implements EmployeeDao {
    private EmployeeDao employeeDaoObj;
    public EmployeeDaoProxy() {
        this.employeeDaoObj = new EmployeeDaoImpl();
    }

    @Override
    public void create(String client, EmployeeDo employee) throws Exception {
        if(client.equals("ADMIN")) {
            employeeDaoObj.create(client, employee);
            return;
        }
        throw new Exception("Access Denied");
    }

    @Override
    public void delete(String client, int employeeId) throws Exception {
        if(client.equals("ADMIN")) {
            employeeDaoObj.delete(client, employeeId);
            return;
        }
        throw new Exception("Access Denied");
    }

    @Override
    public EmployeeDo get(String client, int employeeId) throws Exception {
        if(client.equals("ADMIN") || client.equals("USER")) {
            return employeeDaoObj.get(client, employeeId);
        }
        throw new Exception("Access Denied");
    }
}
