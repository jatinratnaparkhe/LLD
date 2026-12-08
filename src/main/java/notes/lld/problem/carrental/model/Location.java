package notes.lld.problem.carrental.model;

public class Location {
    private String address;
    private String city;
    private String state;
    private String pin;

    public Location(String address, String city, String state, String pin) {
        this.address = address;
        this.city = city;
        this.state = state;
        this.pin = pin;
    }

    public String getCity() {
        return city;
    }

    @Override
    public String toString() {
        return "Location{" +
                "address='" + address + '\'' +
                ", city='" + city + '\'' +
                ", state='" + state + '\'' +
                ", pin='" + pin + '\'' +
                '}';
    }
}
