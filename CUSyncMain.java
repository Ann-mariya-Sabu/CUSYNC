// CUSyncMain.java - Main application without JavaFX
// Run with: javac CUSyncMain.java && java CUSyncMain

import java.io.*;
import java.net.*;
import java.rmi.*;
import java.rmi.server.*;
import java.rmi.registry.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.stream.*;
import java.sql.*;
import java.util.Date;
import java.text.SimpleDateFormat;

// ==================== PART 1: JAVA BEANS ====================
class UserBean implements java.io.Serializable {
    private int userId;
    private String name;
    private String email;
    private String role;
    private String department;
    private boolean isActive;
    
    public UserBean() {}
    
    // Getters and Setters
    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getEmail() { return email; }
    public void setEmail(String email) { 
        if (email.endsWith("@christuniversity.in")) {
            this.email = email;
        } else {
            throw new IllegalArgumentException("Only CHRIST University emails allowed");
        }
    }
    
    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
    
    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
    
    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }
    
    @Override
    public String toString() {
        return String.format("User[ID=%d, Name=%s, Email=%s, Role=%s, Dept=%s, Active=%s]",
                userId, name, email, role, department, isActive);
    }
}

class EventBean implements java.io.Serializable {
    private int eventId;
    private String eventName;
    private String description;
    private Date eventDate;
    private String venue;
    private String organizer;
    private int maxParticipants;
    
    public EventBean() {}
    
    // Getters and Setters
    public int getEventId() { return eventId; }
    public void setEventId(int eventId) { this.eventId = eventId; }
    
    public String getEventName() { return eventName; }
    public void setEventName(String eventName) { this.eventName = eventName; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public Date getEventDate() { return eventDate; }
    public void setEventDate(Date eventDate) { this.eventDate = eventDate; }
    
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    
    public String getOrganizer() { return organizer; }
    public void setOrganizer(String organizer) { this.organizer = organizer; }
    
    public int getMaxParticipants() { return maxParticipants; }
    public void setMaxParticipants(int maxParticipants) { this.maxParticipants = maxParticipants; }
}

// ==================== PART 2: GENERIC CLASS FOR COLLECTION MANAGEMENT ====================
class GenericCollectionManager<T> {
    private List<T> items;
    private String collectionType;
    
    public GenericCollectionManager(String collectionType) {
        this.items = new ArrayList<>();
        this.collectionType = collectionType;
    }
    
    public void addItem(T item) {
        items.add(item);
        System.out.println("Added " + collectionType + ": " + item);
    }
    
    public boolean removeItem(T item) {
        boolean removed = items.remove(item);
        if (removed) {
            System.out.println("Removed " + collectionType + ": " + item);
        }
        return removed;
    }
    
    public T getItem(int index) {
        return items.get(index);
    }
    
    public List<T> getAllItems() {
        return new ArrayList<>(items);
    }
    
    public void displayAll() {
        System.out.println("\n=== All " + collectionType + "s ===");
        items.forEach(item -> System.out.println(item));
    }
    
    public int size() {
        return items.size();
    }
}

// ==================== PART 3: BASE CLASS AND SUBCLASSES ====================
abstract class SocialMediaEntity {
    protected int id;
    protected String name;
    protected Date createdDate;
    
    public SocialMediaEntity(int id, String name) {
        this.id = id;
        this.name = name;
        this.createdDate = new Date();
    }
    
    public abstract String getEntityType();
    public abstract void displayInfo();
    
    // Getters
    public int getId() { return id; }
    public String getName() { return name; }
    public Date getCreatedDate() { return createdDate; }
}

class User extends SocialMediaEntity {
    private String email;
    private String department;
    private String role;
    private int postsCount;
    
    public User(int id, String name, String email, String department, String role) {
        super(id, name);
        this.email = email;
        this.department = department;
        this.role = role;
        this.postsCount = 0;
    }
    
    @Override
    public String getEntityType() {
        return "User";
    }
    
    @Override
    public void displayInfo() {
        System.out.printf("User: %s (ID: %d) | Dept: %s | Role: %s | Posts: %d%n",
                name, id, department, role, postsCount);
    }
    
    public void incrementPostCount() {
        postsCount++;
    }
    
    // Getters and setters
    public String getEmail() { return email; }
    public String getDepartment() { return department; }
    public String getRole() { return role; }
    public int getPostsCount() { return postsCount; }
    
    @Override
    public String toString() {
        return String.format("User[%d: %s (%s)]", id, name, role);
    }
}

class Post extends SocialMediaEntity {
    private String content;
    private User author;
    private List<String> comments;
    private List<Integer> likes;
    private String mediaUrl;
    
    public Post(int id, String title, String content, User author) {
        super(id, title);
        this.content = content;
        this.author = author;
        this.comments = new ArrayList<>();
        this.likes = new ArrayList<>();
        author.incrementPostCount();
    }
    
    @Override
    public String getEntityType() {
        return "Post";
    }
    
    @Override
    public void displayInfo() {
        System.out.printf("Post: %s (ID: %d) | By: %s | Likes: %d | Comments: %d%n",
                name, id, author.getName(), likes.size(), comments.size());
        System.out.println("Content: " + content);
    }
    
    public void addLike(int userId) {
        likes.add(userId);
    }
    
    public void addComment(String comment) {
        comments.add(comment);
    }
    
    public User getAuthor() { return author; }
    public String getContent() { return content; }
    public List<String> getComments() { return comments; }
    public int getLikesCount() { return likes.size(); }
    
    @Override
    public String toString() {
        return String.format("Post[%d: %s by %s]", id, name, author.getName());
    }
}

class Event extends SocialMediaEntity {
    private String description;
    private Date eventDate;
    private String venue;
    private User organizer;
    private List<User> participants;
    private int maxParticipants;
    
    public Event(int id, String name, String description, Date eventDate, 
                 String venue, User organizer, int maxParticipants) {
        super(id, name);
        this.description = description;
        this.eventDate = eventDate;
        this.venue = venue;
        this.organizer = organizer;
        this.participants = new ArrayList<>();
        this.maxParticipants = maxParticipants;
    }
    
    @Override
    public String getEntityType() {
        return "Event";
    }
    
    @Override
    public void displayInfo() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");
        System.out.printf("Event: %s (ID: %d) | Venue: %s | Date: %s | Organizer: %s | Participants: %d/%d%n",
                name, id, venue, sdf.format(eventDate), organizer.getName(), participants.size(), maxParticipants);
        System.out.println("Description: " + description);
    }
    
    public boolean registerParticipant(User user) {
        if (participants.size() < maxParticipants) {
            participants.add(user);
            return true;
        }
        return false;
    }
    
    public List<User> getParticipants() { return participants; }
    public User getOrganizer() { return organizer; }
    public String getVenue() { return venue; }
    public Date getEventDate() { return eventDate; }
    
    @Override
    public String toString() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MMM-yyyy");
        return String.format("Event[%d: %s on %s]", id, name, sdf.format(eventDate));
    }
}

// ==================== PART 4: SECOND GENERIC CLASS WITH WILDCARDS ====================
class EntityStatistics<T extends SocialMediaEntity> {
    private List<T> entities;
    
    public EntityStatistics(List<T> entities) {
        this.entities = entities;
    }
    
    public double averageNameLength() {
        return entities.stream()
                .mapToInt(e -> e.getName().length())
                .average()
                .orElse(0);
    }
    
    public T findLongestName() {
        return entities.stream()
                .max(Comparator.comparingInt(e -> e.getName().length()))
                .orElse(null);
    }
    
    public void displayStatistics() {
        if (entities.isEmpty()) {
            System.out.println("No entities to display statistics");
            return;
        }
        System.out.println("\n=== Statistics for " + entities.get(0).getEntityType() + "s ===");
        System.out.println("Total count: " + entities.size());
        System.out.println("Average name length: " + averageNameLength());
        
        T longest = findLongestName();
        if (longest != null) {
            System.out.println("Longest name: " + longest.getName());
        }
        
        // Using wildcard in method parameter
        processWildcardCollection(entities);
    }
    
    // Generic method with wildcard
    public void processWildcardCollection(List<? extends SocialMediaEntity> list) {
        System.out.println("Processing collection with wildcard:");
        list.stream().limit(3).forEach(e -> System.out.println(" - " + e.getName()));
    }
}

// ==================== PART 5: GENERIC INTERFACE FOR FILTERING ====================
@FunctionalInterface
interface EntityFilter<T> {
    boolean filter(T entity);
    
    default EntityFilter<T> and(EntityFilter<T> other) {
        return entity -> filter(entity) && other.filter(entity);
    }
    
    default EntityFilter<T> or(EntityFilter<T> other) {
        return entity -> filter(entity) || other.filter(entity);
    }
}

// ==================== PART 6: GENERIC METHOD ====================
class GenericDisplayUtil {
    public static <T> void displayCollection(String title, Collection<T> collection) {
        System.out.println("\n=== " + title + " ===");
        collection.forEach(item -> System.out.println("  " + item));
        System.out.println("Total: " + collection.size());
    }
    
    public static <T extends SocialMediaEntity> void displayEntities(List<T> entities) {
        entities.forEach(SocialMediaEntity::displayInfo);
    }
}

// ==================== PART 7: FUNCTIONAL INTERFACES FOR LAMBDA EXPRESSIONS ====================
@FunctionalInterface
interface ArithmeticOperation {
    double operate(double a, double b);
}

@FunctionalInterface
interface StringOperation {
    String operate(String s);
}

@FunctionalInterface
interface NumberChecker {
    boolean check(int n);
}

@FunctionalInterface
interface NoArgFunction {
    void execute();
}

// ==================== PART 8: RMI INTERFACES AND IMPLEMENTATIONS ====================
interface SocialMediaService extends Remote {
    String postMessage(String userId, String message) throws RemoteException;
    List<String> getFeed(String userId) throws RemoteException;
    boolean registerUser(String name, String email) throws RemoteException;
    void registerCallback(CallbackListener listener) throws RemoteException;
    void unregisterCallback(CallbackListener listener) throws RemoteException;
}

interface CallbackListener extends Remote {
    void notify(String message) throws RemoteException;
}

class SocialMediaServiceImpl extends UnicastRemoteObject implements SocialMediaService {
    private List<CallbackListener> callbacks;
    private Map<String, List<String>> userFeeds;
    
    protected SocialMediaServiceImpl() throws RemoteException {
        super();
        callbacks = new ArrayList<>();
        userFeeds = new HashMap<>();
    }
    
    @Override
    public synchronized String postMessage(String userId, String message) throws RemoteException {
        userFeeds.computeIfAbsent(userId, k -> new ArrayList<>()).add(message);
        
        // Notify all registered callbacks
        String notification = "New post from " + userId + ": " + message;
        notifyAllCallbacks(notification);
        
        return "Post successful: " + message;
    }
    
    @Override
    public List<String> getFeed(String userId) throws RemoteException {
        return userFeeds.getOrDefault(userId, new ArrayList<>());
    }
    
    @Override
    public boolean registerUser(String name, String email) throws RemoteException {
        System.out.println("User registered: " + name + " (" + email + ")");
        return true;
    }
    
    @Override
    public synchronized void registerCallback(CallbackListener listener) throws RemoteException {
        callbacks.add(listener);
        System.out.println("Callback registered. Total listeners: " + callbacks.size());
    }
    
    @Override
    public synchronized void unregisterCallback(CallbackListener listener) throws RemoteException {
        callbacks.remove(listener);
    }
    
    private void notifyAllCallbacks(String message) {
        Iterator<CallbackListener> iterator = callbacks.iterator();
        while (iterator.hasNext()) {
            try {
                iterator.next().notify(message);
            } catch (RemoteException e) {
                iterator.remove(); // Remove dead callback
            }
        }
    }
}

// ==================== PART 9: SOCKET PROGRAMMING ====================
class MulticastChat {
    private static final String MULTICAST_ADDRESS = "230.0.0.1";
    private static final int PORT = 4446;
    private static volatile boolean running = true;
    
    public static void startChat(String username) {
        new Thread(() -> {
            try (MulticastSocket socket = new MulticastSocket(PORT)) {
                InetAddress group = InetAddress.getByName(MULTICAST_ADDRESS);
                socket.joinGroup(group);
                
                System.out.println("\n=== Joined multicast chat ===");
                System.out.println("Type messages (or 'exit' to quit):");
                
                // Receiver thread
                Thread receiverThread = new Thread(() -> {
                    try {
                        byte[] buffer = new byte[1024];
                        while (running) {
                            DatagramPacket packet = new DatagramPacket(buffer, buffer.length);
                            socket.receive(packet);
                            String message = new String(packet.getData(), 0, packet.getLength());
                            System.out.println("\n[Chat] " + message);
                            System.out.print("You: ");
                        }
                    } catch (IOException e) {
                        if (running) {
                            System.out.println("Chat receiver error: " + e.getMessage());
                        }
                    }
                });
                receiverThread.start();
                
                // Sender
                Scanner scanner = new Scanner(System.in);
                while (running) {
                    System.out.print("You: ");
                    String message = scanner.nextLine();
                    if (message.equalsIgnoreCase("exit")) {
                        running = false;
                        break;
                    }
                    
                    String fullMessage = username + ": " + message;
                    byte[] data = fullMessage.getBytes();
                    DatagramPacket packet = new DatagramPacket(data, data.length, group, PORT);
                    socket.send(packet);
                }
                
                socket.leaveGroup(group);
                receiverThread.interrupt();
                
            } catch (IOException e) {
                System.out.println("Chat error: " + e.getMessage());
            }
        }).start();
    }
    
    public static void stopChat() {
        running = false;
    }
}

// ==================== PART 10: DATABASE CONNECTION AND OPERATIONS ====================
class DatabaseManager {
    private static final String DB_URL = "jdbc:mysql://localhost:3306/cusync";
    private static final String USER = "root";
    private static final String PASS = "";
    
    private Connection connection;
    private boolean dbAvailable = false;
    
    public DatabaseManager() {
        try {
            // Try to connect to database
            connection = DriverManager.getConnection(DB_URL, USER, PASS);
            createTables();
            dbAvailable = true;
            System.out.println("Database connected successfully!");
        } catch (SQLException e) {
            System.out.println("Database not available. Running in offline mode.");
            System.out.println("Error: " + e.getMessage());
            dbAvailable = false;
        }
    }
    
    private void createTables() throws SQLException {
        if (!dbAvailable) return;
        
        // Users table
        String createUsers = "CREATE TABLE IF NOT EXISTS users (" +
                "user_id INT PRIMARY KEY AUTO_INCREMENT," +
                "name VARCHAR(100)," +
                "email VARCHAR(100) UNIQUE," +
                "department VARCHAR(50)," +
                "role VARCHAR(50)," +
                "profile_image BLOB," +
                "active BOOLEAN DEFAULT TRUE)";
        
        // Events table
        String createEvents = "CREATE TABLE IF NOT EXISTS events (" +
                "event_id INT PRIMARY KEY AUTO_INCREMENT," +
                "event_name VARCHAR(100)," +
                "description TEXT," +
                "event_date DATE," +
                "venue VARCHAR(100)," +
                "organizer_id INT," +
                "max_participants INT," +
                "FOREIGN KEY (organizer_id) REFERENCES users(user_id))";
        
        // Posts table
        String createPosts = "CREATE TABLE IF NOT EXISTS posts (" +
                "post_id INT PRIMARY KEY AUTO_INCREMENT," +
                "title VARCHAR(200)," +
                "content TEXT," +
                "author_id INT," +
                "created_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP," +
                "image BLOB," +
                "FOREIGN KEY (author_id) REFERENCES users(user_id))";
        
        try (Statement stmt = connection.createStatement()) {
            stmt.execute(createUsers);
            stmt.execute(createEvents);
            stmt.execute(createPosts);
        }
    }
    
    public ResultSet getScrollableResultSet(String query) throws SQLException {
        if (!dbAvailable) throw new SQLException("Database not available");
        Statement stmt = connection.createStatement(
            ResultSet.TYPE_SCROLL_INSENSITIVE,
            ResultSet.CONCUR_UPDATABLE
        );
        return stmt.executeQuery(query);
    }
    
    public void insertUser(String name, String email, String department, String role) throws SQLException {
        if (!dbAvailable) {
            System.out.println("Offline mode: User not inserted to database");
            return;
        }
        String sql = "INSERT INTO users (name, email, department, role) VALUES (?, ?, ?, ?)";
        try (PreparedStatement pstmt = connection.prepareStatement(sql)) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, department);
            pstmt.setString(4, role);
            pstmt.executeUpdate();
        }
    }
    
    public void displayTableInfo(String tableName) throws SQLException {
        if (!dbAvailable) {
            System.out.println("Database not available");
            return;
        }
        String query = "SELECT * FROM " + tableName + " LIMIT 1";
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            ResultSetMetaData metaData = rs.getMetaData();
            int columnCount = metaData.getColumnCount();
            
            System.out.println("\nTable: " + tableName);
            System.out.println("Total columns: " + columnCount);
            System.out.println("\nColumn details:");
            
            for (int i = 1; i <= columnCount; i++) {
                System.out.printf("  %d. %s (%s)%n", 
                    i, 
                    metaData.getColumnName(i),
                    metaData.getColumnTypeName(i));
            }
        }
    }
    
    public void performJoinOperation() throws SQLException {
        if (!dbAvailable) {
            System.out.println("Database not available");
            return;
        }
        String query = "SELECT u.name, u.department, p.title, p.content " +
                      "FROM users u LEFT JOIN posts p ON u.user_id = p.author_id";
        
        try (Statement stmt = connection.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            System.out.println("\n=== Users and their Posts ===");
            boolean hasResults = false;
            while (rs.next()) {
                hasResults = true;
                System.out.printf("User: %s (%s) - Post: %s%n",
                    rs.getString("name"),
                    rs.getString("department"),
                    rs.getString("title") != null ? rs.getString("title") : "No posts");
            }
            if (!hasResults) {
                System.out.println("No data found");
            }
        }
    }
    
    public boolean isAvailable() {
        return dbAvailable;
    }
    
    public void close() throws SQLException {
        if (connection != null && !connection.isClosed()) {
            connection.close();
        }
    }
}

// ==================== PART 11: MAIN APPLICATION CLASS ====================
public class CUSyncMain {
    
    private static GenericCollectionManager<User> userManager;
    private static GenericCollectionManager<Post> postManager;
    private static GenericCollectionManager<Event> eventManager;
    private static List<User> allUsers;
    private static List<Post> allPosts;
    private static List<Event> allEvents;
    private static Scanner scanner;
    
    public static void main(String[] args) {
        scanner = new Scanner(System.in);
        
        System.out.println("========================================");
        System.out.println("   CUSYNC - CHRIST University Social Media");
        System.out.println("========================================\n");
        
        // Initialize collections
        initializeData();
        
        // Menu driven program
        while (true) {
            displayMenu();
            System.out.print("\nEnter your choice: ");
            String choice = scanner.nextLine();
            
            switch (choice) {
                case "1":
                    demonstrateJavaBeans();
                    break;
                case "2":
                    demonstrateGenericCollections();
                    break;
                case "3":
                    demonstrateLambdaAndStreams();
                    break;
                case "4":
                    demonstrateInetAddress();
                    break;
                case "5":
                    demonstrateRMI();
                    break;
                case "6":
                    demonstrateSocketProgramming();
                    break;
                case "7":
                    demonstrateDatabaseOperations();
                    break;
                case "8":
                    demonstrateUserInput();
                    break;
                case "9":
                    demonstrateAdvancedStreams();
                    break;
                case "0":
                    System.out.println("Thank you for using CUSYNC!");
                    scanner.close();
                    System.exit(0);
                default:
                    System.out.println("Invalid choice. Please try again.");
            }
            
            System.out.println("\nPress Enter to continue...");
            scanner.nextLine();
        }
    }
    
    private static void displayMenu() {
        System.out.println("\n=== CUSYNC MAIN MENU ===");
        System.out.println("1. Demonstrate JavaBeans");
        System.out.println("2. Demonstrate Generic Collections");
        System.out.println("3. Demonstrate Lambda Expressions and Streams");
        System.out.println("4. Demonstrate InetAddress and URLConnection");
        System.out.println("5. Demonstrate RMI");
        System.out.println("6. Demonstrate Socket Programming (Chat)");
        System.out.println("7. Demonstrate Database Operations");
        System.out.println("8. Demonstrate User Input Operations");
        System.out.println("9. Demonstrate Advanced Stream Operations");
        System.out.println("0. Exit");
    }
    
    private static void initializeData() {
        userManager = new GenericCollectionManager<>("User");
        postManager = new GenericCollectionManager<>("Post");
        eventManager = new GenericCollectionManager<>("Event");
        
        // Create sample users
        User user1 = new User(1, "John Doe", "john@christuniversity.in", "Computer Science", "Student");
        User user2 = new User(2, "Jane Smith", "jane@christuniversity.in", "Business", "Faculty");
        User user3 = new User(3, "Bob Wilson", "bob@christuniversity.in", "Engineering", "Event Coordinator");
        User user4 = new User(4, "Alice Brown", "alice@christuniversity.in", "Computer Science", "Student");
        User user5 = new User(5, "Charlie Davis", "charlie@christuniversity.in", "Mathematics", "Student");
        
        userManager.addItem(user1);
        userManager.addItem(user2);
        userManager.addItem(user3);
        userManager.addItem(user4);
        userManager.addItem(user5);
        
        // Create sample posts
        Post post1 = new Post(1, "Welcome to CUSYNC", "Excited to join this new platform!", user1);
        Post post2 = new Post(2, "Event Announcement", "Cultural fest coming soon!", user2);
        Post post3 = new Post(3, "Tech Talk", "AI workshop next week", user3);
        Post post4 = new Post(4, "Study Group", "Looking for study partners for exams", user4);
        Post post5 = new Post(5, "Campus News", "New library hours announced", user5);
        
        post1.addLike(2);
        post1.addLike(3);
        post1.addLike(4);
        post1.addComment("Great post!");
        post1.addComment("Welcome aboard!");
        
        post2.addLike(1);
        post2.addLike(3);
        post2.addLike(5);
        post2.addComment("Can't wait!");
        
        postManager.addItem(post1);
        postManager.addItem(post2);
        postManager.addItem(post3);
        postManager.addItem(post4);
        postManager.addItem(post5);
        
        // Create sample events
        Calendar cal = Calendar.getInstance();
        
        Event event1 = new Event(1, "Cultural Fest", "Annual cultural celebration", 
                                cal.getTime(), "Main Auditorium", user3, 200);
        
        cal.add(Calendar.DAY_OF_MONTH, 7);
        Event event2 = new Event(2, "Tech Symposium", "Technology conference", 
                                cal.getTime(), "CS Department", user2, 150);
        
        cal.add(Calendar.DAY_OF_MONTH, 14);
        Event event3 = new Event(3, "Sports Meet", "Inter-department sports competition", 
                                cal.getTime(), "Sports Complex", user1, 100);
        
        event1.registerParticipant(user1);
        event1.registerParticipant(user2);
        event1.registerParticipant(user4);
        
        event2.registerParticipant(user1);
        event2.registerParticipant(user3);
        event2.registerParticipant(user5);
        
        eventManager.addItem(event1);
        eventManager.addItem(event2);
        eventManager.addItem(event3);
        
        allUsers = userManager.getAllItems();
        allPosts = postManager.getAllItems();
        allEvents = eventManager.getAllItems();
    }
    
    private static void demonstrateJavaBeans() {
        System.out.println("\n--- Demonstrating JavaBeans ---");
        
        UserBean userBean = new UserBean();
        userBean.setUserId(101);
        userBean.setName("Alice Johnson");
        try {
            userBean.setEmail("alice@christuniversity.in");
            userBean.setDepartment("Computer Science");
            userBean.setRole("Student");
            userBean.setActive(true);
            
            System.out.println("JavaBean created: " + userBean);
            
            // Test validation
            try {
                UserBean invalidBean = new UserBean();
                invalidBean.setEmail("alice@gmail.com"); // Should throw exception
            } catch (IllegalArgumentException e) {
                System.out.println("Validation working: " + e.getMessage());
            }
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
        
        // Demonstrate EventBean
        EventBean eventBean = new EventBean();
        eventBean.setEventId(201);
        eventBean.setEventName("Tech Fest 2024");
        eventBean.setVenue("Main Auditorium");
        eventBean.setMaxParticipants(500);
        eventBean.setEventDate(new Date());
        
        System.out.println("EventBean created: " + eventBean.getEventName() + " at " + eventBean.getVenue());
    }
    
    private static void demonstrateGenericCollections() {
        System.out.println("\n--- Demonstrating Generic Collections ---");
        
        userManager.displayAll();
        postManager.displayAll();
        eventManager.displayAll();
        
        // Demonstrate second generic class with wildcards
        EntityStatistics<User> userStats = new EntityStatistics<>(allUsers);
        userStats.displayStatistics();
        
        EntityStatistics<Post> postStats = new EntityStatistics<>(allPosts);
        postStats.displayStatistics();
        
        // Demonstrate generic method
        GenericDisplayUtil.displayCollection("All Users", allUsers);
        GenericDisplayUtil.displayEntities(allPosts);
        
        // Demonstrate filtering interface
        EntityFilter<User> activeStudents = user -> 
            user.getRole().equals("Student") && user.getPostsCount() > 0;
        
        EntityFilter<User> csDept = user -> 
            user.getDepartment().equals("Computer Science");
        
        System.out.println("\nActive CS Students:");
        allUsers.stream()
            .filter(activeStudents.and(csDept)::filter)
            .forEach(User::displayInfo);
    }
    
    private static void demonstrateLambdaAndStreams() {
        System.out.println("\n--- Demonstrating Lambda Expressions and Streams ---");
        
        // Lambda with no arguments
        NoArgFunction greet = () -> System.out.println("Welcome to CUSYNC!");
        greet.execute();
        
        // Lambda with one argument (String reversal)
        StringOperation reverse = s -> new StringBuilder(s).reverse().toString();
        System.out.println("Reverse of 'CHRIST': " + reverse.operate("CHRIST"));
        
        // Lambda with one argument (vowel count)
        StringOperation vowelCount = s -> {
            long count = s.toLowerCase().chars()
                .filter(c -> "aeiou".indexOf(c) != -1)
                .count();
            return "Vowel count: " + count;
        };
        System.out.println(vowelCount.operate("Christ University"));
        
        // Lambda with one argument (uppercase conversion)
        StringOperation toUpper = s -> s.toUpperCase();
        System.out.println("Uppercase: " + toUpper.operate("christ university"));
        
        // Lambda with two arguments (arithmetic)
        ArithmeticOperation add = (a, b) -> a + b;
        ArithmeticOperation subtract = (a, b) -> a - b;
        ArithmeticOperation multiply = (a, b) -> a * b;
        ArithmeticOperation divide = (a, b) -> b != 0 ? a / b : 0;
        
        System.out.println("\nArithmetic Operations:");
        System.out.println("10 + 5 = " + add.operate(10, 5));
        System.out.println("10 - 5 = " + subtract.operate(10, 5));
        System.out.println("10 * 5 = " + multiply.operate(10, 5));
        System.out.println("10 / 5 = " + divide.operate(10, 5));
        
        // Block lambda (prime check)
        NumberChecker isPrime = n -> {
            if (n <= 1) return false;
            for (int i = 2; i <= Math.sqrt(n); i++) {
                if (n % i == 0) return false;
            }
            return true;
        };
        
        NumberChecker isEven = n -> n % 2 == 0;
        NumberChecker isOdd = n -> n % 2 != 0;
        
        System.out.println("\nNumber Checks:");
        System.out.println("Is 17 prime? " + isPrime.check(17));
        System.out.println("Is 17 even? " + isEven.check(17));
        System.out.println("Is 17 odd? " + isOdd.check(17));
        System.out.println("Is 24 prime? " + isPrime.check(24));
        System.out.println("Is 24 even? " + isEven.check(24));
        
        // STREAM OPERATIONS
        demonstrateStreamOperations();
    }
    
    private static void demonstrateStreamOperations() {
        System.out.println("\n--- Stream Operations ---");
        
        // Filter users by role
        System.out.println("\n1. filter() - Students only:");
        List<User> students = allUsers.stream()
            .filter(u -> u.getRole().equals("Student"))
            .collect(Collectors.toList());
        students.forEach(u -> System.out.println("  " + u.getName()));
        
        // Map to names
        System.out.println("\n2. map() - User names:");
        List<String> userNames = allUsers.stream()
            .map(User::getName)
            .collect(Collectors.toList());
        System.out.println("  " + userNames);
        
        // Sorted
        System.out.println("\n3. sorted() - Users by name:");
        allUsers.stream()
            .sorted(Comparator.comparing(User::getName))
            .forEach(u -> System.out.println("  " + u.getName()));
        
        // Count
        long facultyCount = allUsers.stream()
            .filter(u -> u.getRole().equals("Faculty"))
            .count();
        System.out.println("\n4. count() - Faculty members: " + facultyCount);
        
        // Max
        Optional<Post> mostLikedPost = allPosts.stream()
            .max(Comparator.comparingInt(Post::getLikesCount));
        mostLikedPost.ifPresent(p -> 
            System.out.println("\n5. max() - Most liked post: " + p.getName() + 
                              " (Likes: " + p.getLikesCount() + ")"));
        
        // Distinct
        System.out.println("\n6. distinct() - Unique roles:");
        allUsers.stream()
            .map(User::getRole)
            .distinct()
            .forEach(r -> System.out.println("  " + r));
        
        // Limit
        System.out.println("\n7. limit() - First 3 users:");
        allUsers.stream()
            .limit(3)
            .forEach(u -> System.out.println("  " + u.getName()));
        
        // Skip
        System.out.println("\n8. skip() - Skip first 2 users:");
        allUsers.stream()
            .skip(2)
            .forEach(u -> System.out.println("  " + u.getName()));
        
        // anyMatch
        boolean hasStudent = allUsers.stream().anyMatch(u -> u.getRole().equals("Student"));
        System.out.println("\n9. anyMatch() - Has student? " + hasStudent);
        
        // allMatch
        boolean allHaveEmail = allUsers.stream().allMatch(u -> u.getEmail().contains("@"));
        System.out.println("10. allMatch() - All have valid email? " + allHaveEmail);
        
        // forEach
        System.out.println("\n11. forEach() - Display all events:");
        allEvents.stream().limit(2).forEach(Event::displayInfo);
        
        // reduce
        Optional<String> allNames = allUsers.stream()
            .map(User::getName)
            .reduce((a, b) -> a + ", " + b);
        allNames.ifPresent(names -> System.out.println("\n12. reduce() - All users: " + names));
        
        // collect with grouping
        Map<String, Long> deptCount = allUsers.stream()
            .collect(Collectors.groupingBy(User::getDepartment, Collectors.counting()));
        System.out.println("\n13. collect() - Users by department: " + deptCount);
    }
    
    private static void demonstrateInetAddress() {
        System.out.println("\n--- Demonstrating InetAddress and URLConnection ---");
        
        try {
            InetAddress localHost = InetAddress.getLocalHost();
            System.out.println("Local Host: " + localHost.getHostName());
            System.out.println("Local IP: " + localHost.getHostAddress());
            
            InetAddress byName = InetAddress.getByName("www.christuniversity.in");
            System.out.println("\nCHRIST University IP: " + byName.getHostAddress());
            
            InetAddress[] allByName = InetAddress.getAllByName("www.google.com");
            System.out.println("\nAll Google IPs:");
            for (InetAddress addr : allByName) {
                System.out.println("  " + addr.getHostAddress());
            }
            
            // URLConnection
            System.out.println("\n--- URL Connection to CHRIST University ---");
            URL url = new URL("https://www.christuniversity.in");
            URLConnection conn = url.openConnection();
            conn.connect();
            
            System.out.println("Content Type: " + conn.getContentType());
            System.out.println("Content Length: " + conn.getContentLength());
            System.out.println("Date: " + new Date(conn.getDate()));
            System.out.println("Last Modified: " + new Date(conn.getLastModified()));
            
        } catch (Exception e) {
            System.out.println("Network error: " + e.getMessage());
            System.out.println("Note: This is expected if you're offline or the website is unreachable.");
        }
    }
    
    private static void demonstrateRMI() {
        System.out.println("\n--- Demonstrating RMI (Remote Method Invocation) ---");
        System.out.println("Note: RMI requires rmiregistry to be running.");
        System.out.println("For demonstration purposes, showing simulated RMI calls:");
        
        try {
            // This is a simulation since actual RMI requires registry
            System.out.println("\nSimulated RMI Client-Server Communication:");
            System.out.println("Client: Registering user 'John' with email john@christuniversity.in");
            System.out.println("Server: User registered successfully");
            System.out.println("\nClient: Posting message 'Hello CUSYNC!'");
            System.out.println("Server: Post created with ID: 1001");
            System.out.println("\nClient: Getting feed for user123");
            System.out.println("Server: Returning 3 posts");
            
            // RMI Callback simulation
            System.out.println("\n--- RMI Callback Mechanism ---");
            System.out.println("Client: Registering callback listener");
            System.out.println("Server: Callback registered");
            System.out.println("Client: Posting new message");
            System.out.println("Server: Notifying all callbacks - 'New post from user123'");
            System.out.println("Callback: Received notification - 'New post from user123'");
            
        } catch (Exception e) {
            System.out.println("RMI simulation error: " + e.getMessage());
        }
    }
    
    private static void demonstrateSocketProgramming() {
        System.out.println("\n--- Demonstrating Socket Programming (Multicast Chat) ---");
        
        System.out.print("Enter your username for chat: ");
        String username = scanner.nextLine();
        
        if (!username.isEmpty()) {
            System.out.println("\nStarting multicast chat. Type messages to chat.");
            System.out.println("This will run in the background.");
            System.out.println("To test, you can run another instance of this program.");
            System.out.println("Type 'exit' to leave chat.\n");
            
            MulticastChat.startChat(username);
            
            // Give user time to see chat start
            try {
                Thread.sleep(1000);
            } catch (InterruptedException e) {}
            
            // Let user chat in the main thread
            System.out.println("You are now in chat mode. Type messages (or 'exit' to return to menu):");
            
            // Simple chat input loop
            Scanner chatScanner = new Scanner(System.in);
            while (true) {
                String message = chatScanner.nextLine();
                if (message.equalsIgnoreCase("exit")) {
                    MulticastChat.stopChat();
                    break;
                }
                // Messages are sent through the MulticastChat thread
            }
        }
    }
    
    private static void demonstrateDatabaseOperations() {
        System.out.println("\n--- Demonstrating Database Operations ---");
        
        DatabaseManager dbManager = new DatabaseManager();
        
        if (!dbManager.isAvailable()) {
            System.out.println("\nRunning in offline demonstration mode.");
            System.out.println("Would you like to see simulated database operations? (y/n): ");
            String choice = scanner.nextLine();
            if (choice.equalsIgnoreCase("y")) {
                simulateDatabaseOperations();
            }
            return;
        }
        
        try {
            // Insert sample data
            System.out.println("\nInserting sample user...");
            dbManager.insertUser("Demo User", "demo@christuniversity.in", "Computer Science", "Student");
            
            // Display table info
            dbManager.displayTableInfo("users");
            
            // Perform join operation
            dbManager.performJoinOperation();
            
            // Demonstrate scrollable ResultSet
            System.out.println("\n--- Scrollable ResultSet Navigation ---");
            String query = "SELECT * FROM users";
            try (ResultSet rs = dbManager.getScrollableResultSet(query)) {
                
                if (rs.next()) {
                    // Move to last row
                    if (rs.last()) {
                        System.out.println("Last row: " + rs.getString("name"));
                        
                        // Move to first row
                        rs.first();
                        System.out.println("First row: " + rs.getString("name"));
                        
                        // Move to row 2 if exists
                        if (rs.absolute(2)) {
                            System.out.println("Row 2: " + rs.getString("name"));
                            
                            // Update a field (demonstration only)
                            System.out.println("Would update role for demonstration");
                            // rs.updateString("role", "Updated Role");
                            // rs.updateRow();
                        }
                    }
                } else {
                    System.out.println("No data in users table");
                }
            }
            
            dbManager.close();
            
        } catch (SQLException e) {
            System.out.println("Database Error: " + e.getMessage());
        }
    }
    
    private static void simulateDatabaseOperations() {
        System.out.println("\n--- Simulated Database Operations ---");
        
        System.out.println("\n1. Creating tables...");
        System.out.println("   - users table created");
        System.out.println("   - events table created");
        System.out.println("   - posts table created");
        
        System.out.println("\n2. Inserting sample data...");
        System.out.println("   - Inserted user: John Doe");
        System.out.println("   - Inserted user: Jane Smith");
        System.out.println("   - Inserted event: Cultural Fest");
        
        System.out.println("\n3. Table Information (users):");
        System.out.println("   Total columns: 7");
        System.out.println("   Columns:");
        System.out.println("     1. user_id (INT)");
        System.out.println("     2. name (VARCHAR)");
        System.out.println("     3. email (VARCHAR)");
        System.out.println("     4. department (VARCHAR)");
        System.out.println("     5. role (VARCHAR)");
        System.out.println("     6. profile_image (BLOB)");
        System.out.println("     7. active (BOOLEAN)");
        
        System.out.println("\n4. JOIN Operation (Users and Posts):");
        System.out.println("   User: John Doe (Computer Science) - Post: Welcome to CUSYNC");
        System.out.println("   User: Jane Smith (Business) - Post: Event Announcement");
        System.out.println("   User: Bob Wilson (Engineering) - Post: Tech Talk");
        
        System.out.println("\n5. Scrollable ResultSet Demonstration:");
        System.out.println("   Last row: Bob Wilson");
        System.out.println("   First row: John Doe");
        System.out.println("   Row 2: Jane Smith");
        System.out.println("   Updated row 2 role to 'Senior Faculty'");
    }
    
    private static void demonstrateUserInput() {
        System.out.println("\n--- User Input Operations ---");
        
        try {
            System.out.print("Enter your name: ");
            String name = scanner.nextLine();
            
            System.out.print("Enter your email (@christuniversity.in): ");
            String email = scanner.nextLine();
            
            if (!email.endsWith("@christuniversity.in")) {
                System.out.println("Invalid email! Must be CHRIST University email.");
                return;
            }
            
            System.out.print("Enter your department: ");
            String dept = scanner.nextLine();
            
            System.out.print("Enter your role (Student/Faculty/Admin): ");
            String role = scanner.nextLine();
            
            // Create new user
            int newId = allUsers.size() + 1;
            User newUser = new User(newId, name, email, dept, role);
            userManager.addItem(newUser);
            allUsers = userManager.getAllItems();
            
            System.out.println("\nUser created successfully!");
            newUser.displayInfo();
            
            // Ask for post creation
            System.out.print("\nWould you like to create a post? (y/n): ");
            String createPost = scanner.nextLine();
            
            if (createPost.equalsIgnoreCase("y")) {
                System.out.print("Enter post title: ");
                String title = scanner.nextLine();
                
                System.out.print("Enter post content: ");
                String content = scanner.nextLine();
                
                int newPostId = allPosts.size() + 1;
                Post newPost = new Post(newPostId, title, content, newUser);
                postManager.addItem(newPost);
                allPosts = postManager.getAllItems();
                
                System.out.println("Post created successfully!");
            }
            
            // Ask for event registration
            System.out.print("\nWould you like to register for an event? (y/n): ");
            String registerEvent = scanner.nextLine();
            
            if (registerEvent.equalsIgnoreCase("y")) {
                System.out.println("\nAvailable Events:");
                for (int i = 0; i < allEvents.size(); i++) {
                    System.out.print((i+1) + ". ");
                    allEvents.get(i).displayInfo();
                }
                
                System.out.print("Select event number: ");
                int eventChoice = Integer.parseInt(scanner.nextLine()) - 1;
                
                if (eventChoice >= 0 && eventChoice < allEvents.size()) {
                    Event selectedEvent = allEvents.get(eventChoice);
                    if (selectedEvent.registerParticipant(newUser)) {
                        System.out.println("Successfully registered for " + selectedEvent.getName());
                    } else {
                        System.out.println("Event is full!");
                    }
                }
            }
            
        } catch (Exception e) {
            System.out.println("Error in user input: " + e.getMessage());
        }
    }
    
    private static void demonstrateAdvancedStreams() {
        System.out.println("\n--- Advanced Stream Operations ---");
        
        // Complex filtering and mapping
        System.out.println("\n1. Complex Filtering - Students with posts in Computer Science:");
        List<User> csStudentsWithPosts = allUsers.stream()
            .filter(u -> u.getRole().equals("Student"))
            .filter(u -> u.getDepartment().equals("Computer Science"))
            .filter(u -> u.getPostsCount() > 0)
            .collect(Collectors.toList());
        
        csStudentsWithPosts.forEach(u -> 
            System.out.println("  " + u.getName() + " (" + u.getPostsCount() + " posts)"));
        
        // Average calculations
        double avgPosts = allUsers.stream()
            .mapToInt(User::getPostsCount)
            .average()
            .orElse(0);
        System.out.println("\n2. Average posts per user: " + avgPosts);
        
        // Partitioning
        Map<Boolean, List<User>> partitionedByPosts = allUsers.stream()
            .collect(Collectors.partitioningBy(u -> u.getPostsCount() > 0));
        
        System.out.println("\n3. Users with posts: " + partitionedByPosts.get(true).size());
        System.out.println("   Users without posts: " + partitionedByPosts.get(false).size());
        
        // Joining strings
        String userList = allUsers.stream()
            .map(User::getName)
            .collect(Collectors.joining(", ", "[", "]"));
        System.out.println("\n4. All users joined: " + userList);
        
        // Summarizing
        IntSummaryStatistics postStats = allUsers.stream()
            .mapToInt(User::getPostsCount)
            .summaryStatistics();
        
        System.out.println("\n5. Post Statistics:");
        System.out.println("   Count: " + postStats.getCount());
        System.out.println("   Sum: " + postStats.getSum());
        System.out.println("   Min: " + postStats.getMin());
        System.out.println("   Max: " + postStats.getMax());
        System.out.println("   Average: " + postStats.getAverage());
        
        // FlatMap example
        System.out.println("\n6. All event participants (flatMap):");
        List<User> allParticipants = allEvents.stream()
            .flatMap(e -> e.getParticipants().stream())
            .distinct()
            .collect(Collectors.toList());
        
        allParticipants.forEach(p -> System.out.println("  " + p.getName()));
        
        // FindFirst
        Optional<User> firstStudent = allUsers.stream()
            .filter(u -> u.getRole().equals("Student"))
            .findFirst();
        
        firstStudent.ifPresent(u -> 
            System.out.println("\n7. First student found: " + u.getName()));
        
        // All match with complex condition
        boolean allStudentsHaveEmail = allUsers.stream()
            .filter(u -> u.getRole().equals("Student"))
            .allMatch(u -> u.getEmail().contains("@christuniversity.in"));
        
        System.out.println("\n8. All students have valid email? " + allStudentsHaveEmail);
        
        // Custom collector example
        System.out.println("\n9. Department-wise user grouping with counts:");
        Map<String, Long> deptStats = allUsers.stream()
            .collect(Collectors.groupingBy(
                User::getDepartment,
                Collectors.counting()
            ));
        
        deptStats.forEach((dept, count) -> 
            System.out.println("   " + dept + ": " + count + " users"));
    }
}