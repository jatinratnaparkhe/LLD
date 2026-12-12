package notes.lld.pattern.structural.proxy;

import notes.lld.pattern.structural.proxy.dao.EmployeeDao;
import notes.lld.pattern.structural.proxy.model.EmployeeDo;
import notes.lld.pattern.structural.proxy.model.EmployeeManager;
import notes.lld.pattern.structural.proxy.proxies.EmployeeDaoProxy;

public class Main {
    public static void main(String[] args) {
        try {
            EmployeeDao employeeDaoObj = new EmployeeDaoProxy();
            employeeDaoObj.create("ADMIN", new EmployeeDo());
            employeeDaoObj.create("ADMIN", new EmployeeDo());
            employeeDaoObj.create("ADMIN", new EmployeeDo());
            employeeDaoObj.delete("ADMIN", 2);
            employeeDaoObj.get("USER", 3);
            EmployeeManager.printEmployees();
        }
        catch (Exception e) {
            System.out.println(e.getMessage());
        }
    }
}
