package notes.lld.problem.carrental.model;

import java.util.Objects;

public class User {
    private final int userId;
    private String userName;
    private String drivingLicence;

    public User(int userId, String userName, String drivingLicence) {
        this.userId = userId;
        this.userName = Objects.requireNonNull(userName);
        this.drivingLicence = Objects.requireNonNull(drivingLicence);
    }
}
