package notes.lld.problem.hashmap;

public class Main {
    public static void main(String[] args) {
        MyHashMap<Integer, String> map = new MyHashMap<>(16);

        // Insertion and collisions: all three keys map to bucket 1.
        map.put(1, "Java");
        map.put(17, "Spring");
        map.put(33, "Kafka");
        System.out.println("Key 1: " + map.get(1));
        System.out.println("Key 17: " + map.get(17));
        System.out.println("Key 33: " + map.get(33));

        map.put(17, "Spring Boot");
        System.out.println("Updated key 17: " + map.get(17));
        System.out.println("Contains key 33: " + map.containsKey(33));
        System.out.println("Missing key 99: " + map.get(99));
        System.out.println("Contains key 99: " + map.containsKey(99));

        map.put(null, "Null key");
        System.out.println("Null key: " + map.get(null));
        System.out.println("Contains null key: " + map.containsKey(null));
        map.put(2, null);
        System.out.println("Key 2: " + map.get(2));
        System.out.println("Contains key 2: " + map.containsKey(2));

        map.put(-100, "Negative key");
        System.out.println("Negative key: " + map.get(-100));

        MyHashMap<String, Integer> words = new MyHashMap<>();
        words.put(new String("Java"), 100);
        words.put(new String("Java"), 200);
        System.out.println("Equal string key update: " + words.get("Java"));

        MyHashMap<Integer, String> small = new MyHashMap<>(0);
        small.put(1, "Works");
        System.out.println("Zero initial capacity: " + small.get(1));

        try {
            new MyHashMap<Integer, String>(-1);
        } catch (IllegalArgumentException e) {
            System.out.println("Invalid capacity: " + e.getMessage());
        }

        MyHashMap<Integer, String> mapper = new MyHashMap<>();

        for (int i = 1; i <= 13; i++) {
            mapper.put(i, "Value " + i);

            System.out.println(
                    "Size: " + mapper.size()
                            + ", Capacity: " + mapper.capacity()
            );
        }

        System.out.println(mapper.get(5));
        System.out.println(mapper.get(13));

        mapper.put(5, "Updated value");

        System.out.println("Size: " + mapper.size());
        System.out.println(mapper.get(5));
    }
}
