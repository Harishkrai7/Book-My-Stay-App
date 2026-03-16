import java.util.*;

// Room Model
class Room {

    String type;
    double price;
    String amenities;

    public Room(String type, double price, String amenities) {
        this.type = type;
        this.price = price;
        this.amenities = amenities;
    }

    public void displayRoom() {
        System.out.println("Room Type: " + type);
        System.out.println("Price: " + price);
        System.out.println("Amenities: " + amenities);
        System.out.println("----------------------");
    }
}


// UC3 Inventory
class RoomInventory {

    private HashMap<String, Integer> inventory = new HashMap<>();

    public void addRoomType(String type, int count) {
        inventory.put(type, count);
    }

    public int getAvailability(String type) {
        return inventory.getOrDefault(type, 0);
    }

    public void updateAvailability(String type, int count) {
        inventory.put(type, count);
    }

    public void displayInventory() {
        System.out.println("Room Inventory:");
        for (String type : inventory.keySet()) {
            System.out.println(type + " : " + inventory.get(type));
        }
        System.out.println();
    }
}


// UC4 Search
class RoomSearchService {

    public static void searchRooms(RoomInventory inventory, List<Room> rooms) {

        System.out.println("\nAvailable Rooms\n");

        for (Room room : rooms) {

            int available = inventory.getAvailability(room.type);

            if (available > 0) {
                room.displayRoom();
                System.out.println("Available Count: " + available);
                System.out.println();
            }
        }
    }
}


// UC5 Reservation
class Reservation {

    String guestName;
    String roomType;

    public Reservation(String guestName, String roomType) {
        this.guestName = guestName;
        this.roomType = roomType;
    }

    public void display() {
        System.out.println(guestName + " requested " + roomType);
    }
}


// UC5 Queue
class BookingRequestQueue {

    Queue<Reservation> queue = new LinkedList<>();

    public void addRequest(Reservation r) {
        queue.add(r);
        System.out.println("Booking request added:");
        r.display();
    }

    public Queue<Reservation> getQueue() {
        return queue;
    }
}


// UC6 Allocation
class RoomAllocationService {

    private HashMap<String, Set<String>> allocatedRooms = new HashMap<>();
    private Set<String> allRoomIds = new HashSet<>();
    private int counter = 1;

    public void processBookings(BookingRequestQueue bookingQueue, RoomInventory inventory) {

        Queue<Reservation> queue = bookingQueue.getQueue();

        while (!queue.isEmpty()) {

            Reservation r = queue.poll();

            int available = inventory.getAvailability(r.roomType);

            if (available > 0) {

                String roomId = generateRoomId(r.roomType);

                allocatedRooms.putIfAbsent(r.roomType, new HashSet<>());
                allocatedRooms.get(r.roomType).add(roomId);

                inventory.updateAvailability(r.roomType, available - 1);

                System.out.println("\nReservation Confirmed");
                System.out.println("Guest: " + r.guestName);
                System.out.println("Room: " + r.roomType);
                System.out.println("Room ID: " + roomId);

            } else {

                System.out.println("\nNo room available for " + r.guestName);
            }
        }
    }

    private String generateRoomId(String type) {

        String id;

        do {
            id = type.substring(0,1).toUpperCase() + counter++;
        } while(allRoomIds.contains(id));

        allRoomIds.add(id);
        return id;
    }
}


// Main Class
public class BookMyStay {

    public static void main(String[] args) {

        RoomInventory inventory = new RoomInventory();

        inventory.addRoomType("Single",5);
        inventory.addRoomType("Double",3);
        inventory.addRoomType("Suite",2);

        inventory.displayInventory();

        List<Room> rooms = new ArrayList<>();

        rooms.add(new Room("Single",2000,"WiFi, TV"));
        rooms.add(new Room("Double",3500,"WiFi, TV, AC"));
        rooms.add(new Room("Suite",6000,"WiFi, TV, AC, MiniBar"));

        RoomSearchService.searchRooms(inventory,rooms);

        BookingRequestQueue queue = new BookingRequestQueue();

        queue.addRequest(new Reservation("Harish","Single"));
        queue.addRequest(new Reservation("Rahul","Double"));
        queue.addRequest(new Reservation("Anita","Suite"));

        RoomAllocationService service = new RoomAllocationService();

        service.processBookings(queue,inventory);

        System.out.println("\nUpdated Inventory:");
        inventory.displayInventory();
    }
}