package notes.lld.problem.carrental;

import notes.lld.problem.carrental.model.Store;
import notes.lld.problem.carrental.model.User;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class CarRentalSystem {
    private final List<Store> stores;
    private final List<User> users;

    public CarRentalSystem(List<Store> stores, List<User> users) {
        this.stores = Objects.requireNonNull(stores);
        this.users = Objects.requireNonNull(users);
    }

    public void getStores() {
        for(Store store : stores) {
            System.out.println(store);
        }
    }

    public Store getStore(int storeId) {
        for(Store store : stores) {
            if(store.getStoreId() == storeId) {
                return store;
            }
        }
        throw new IllegalArgumentException("No such store found");
    }

    public List<Store> getStoresByCity(String city) {
        List<Store> result = new ArrayList<>();
        for(Store store : stores) {
            if(store.getLocation().getCity().equalsIgnoreCase(city)) {
                result.add(store);
            }
        }
        if(result.isEmpty()) {
            throw new IllegalArgumentException("No stores available in this city");
        }
        return result;
    }
}
