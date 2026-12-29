package com.exam.question.config;

import com.exam.question.model.Question;
import com.exam.question.repository.QuestionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

// Automatically seeds 60 sample MCQs on first startup if table is empty
@Component
public class QuestionDataSeeder implements CommandLineRunner {

    private final QuestionRepository repo;

    public QuestionDataSeeder(QuestionRepository repo) {
        this.repo = repo;
    }

    @Override
    public void run(String... args) {
        if (repo.count() > 0) {
            return;
        }
        List<Question> mcqs = List.of(
            mcq("Which keyword is used to inherit a class in Java?", "Java", "implements", "extends", "inherits", "super", "B"),
            mcq("What is the default value of an int variable in Java?", "Java", "0", "1", "null", "-1", "A"),
            mcq("Which collection does not allow duplicate elements?", "Java", "List", "ArrayList", "Set", "Vector", "C"),
            mcq("Which method is the entry point of a Java program?", "Java", "start()", "run()", "main()", "init()", "C"),
            mcq("Which OOP concept hides internal details and shows only functionality?", "Java", "Polymorphism", "Abstraction", "Inheritance", "Overloading", "B"),
            mcq("Which keyword prevents a class from being inherited in Java?", "Java", "static", "private", "final", "const", "C"),
            mcq("What is the size of a boolean in Java?", "Java", "1 bit (JVM dependent)", "2 bytes", "4 bytes", "8 bytes", "A"),
            mcq("Which exception is thrown when dividing an integer by zero?", "Java", "NullPointerException", "IOException", "ArithmeticException", "IndexOutOfBoundsException", "C"),
            mcq("Which loop checks the condition after executing the loop body?", "Java", "for", "while", "do-while", "for-each", "C"),
            mcq("Which interface represents key-value pairs in Java?", "Java", "Collection", "Set", "List", "Map", "D"),
            mcq("What does JVM stand for?", "Java", "Java Variable Machine", "Java Virtual Machine", "Java Visual Model", "Java Verified Memory", "B"),
            mcq("Which keyword is used to create an object in Java?", "Java", "class", "create", "new", "object", "C"),
            mcq("Which package is automatically imported in every Java file?", "Java", "java.util", "java.io", "java.lang", "java.sql", "C"),
            mcq("Which String class is mutable and not synchronized?", "Java", "String", "StringBuilder", "StringBuffer", "CharArray", "B"),
            mcq("What is method overloading?", "Java", "Same method name with different parameters", "Same method in child class", "Hiding a static method", "Calling main recursively", "A"),
            mcq("What does SQL stand for?", "DBMS", "Structured Query Language", "Simple Query Logic", "System Question Language", "Sequential Query List", "A"),
            mcq("Which SQL command removes all rows without deleting table structure?", "DBMS", "DROP", "REMOVE", "TRUNCATE", "ALTER", "C"),
            mcq("Which constraint uniquely identifies each row in a table?", "DBMS", "FOREIGN KEY", "PRIMARY KEY", "CHECK", "DEFAULT", "B"),
            mcq("Which SQL clause is used to filter grouped records?", "DBMS", "WHERE", "ORDER BY", "HAVING", "GROUP BY", "C"),
            mcq("Which JOIN returns all rows from the left table and matching rows from the right?", "DBMS", "INNER JOIN", "RIGHT JOIN", "LEFT JOIN", "CROSS JOIN", "C"),
            mcq("Which normal form removes transitive dependency?", "DBMS", "1NF", "2NF", "3NF", "BCNF", "C"),
            mcq("Which keyword removes duplicate rows from a SELECT result?", "DBMS", "UNIQUE", "DISTINCT", "DIFFERENT", "ONLY", "B"),
            mcq("Which SQL command modifies existing data in a table?", "DBMS", "ALTER", "MODIFY", "UPDATE", "CHANGE", "C"),
            mcq("What does ACID stand for in databases?", "DBMS", "Atomicity, Consistency, Isolation, Durability", "Accuracy, Control, Index, Data", "Access, Commit, Insert, Delete", "Atomicity, Cache, Integrity, Disk", "A"),
            mcq("Which index is created automatically on a PRIMARY KEY column?", "DBMS", "Full-text index", "Unique index", "Hash-only index", "Bitmap index", "B"),
            mcq("Which data structure uses LIFO (Last In, First Out)?", "DSA", "Queue", "Stack", "Array", "Tree", "B"),
            mcq("Which data structure uses FIFO (First In, First Out)?", "DSA", "Stack", "Queue", "Graph", "Heap", "B"),
            mcq("What is the time complexity of binary search on a sorted array?", "DSA", "O(1)", "O(n)", "O(log n)", "O(n^2)", "C"),
            mcq("Which sorting algorithm repeatedly swaps adjacent out-of-order elements?", "DSA", "Merge Sort", "Quick Sort", "Bubble Sort", "Heap Sort", "C"),
            mcq("Which traversal visits root, left, then right in a binary tree?", "DSA", "Inorder", "Preorder", "Postorder", "Level order", "B"),
            mcq("What is the average lookup time in a hash table?", "DSA", "O(1)", "O(log n)", "O(n)", "O(n log n)", "A"),
            mcq("Which data structure is used to implement BFS (Breadth-First Search)?", "DSA", "Stack", "Queue", "Priority Stack", "Linked Map", "B"),
            mcq("Which linked list allows traversal in both directions?", "DSA", "Singly linked list", "Doubly linked list", "Static list", "Hash list", "B"),
            mcq("What is the worst-case time complexity of Quick Sort?", "DSA", "O(n)", "O(log n)", "O(n log n)", "O(n^2)", "D"),
            mcq("In a max-heap, where is the largest element stored?", "DSA", "At the root", "At the last leaf", "At the middle node", "Randomly", "A"),
            mcq("Which HTTP method is used to retrieve data from a REST API?", "Web", "POST", "GET", "DELETE", "PUT", "B"),
            mcq("Which HTTP status code means Created?", "Web", "200", "201", "400", "404", "B"),
            mcq("Which HTTP status code means Unauthorized?", "Web", "200", "401", "404", "500", "B"),
            mcq("Which React hook is used to store component state?", "Web", "useEffect", "useState", "useRef", "useMemo", "B"),
            mcq("Which React hook is used for side effects like API calls?", "Web", "useState", "useContext", "useEffect", "useId", "C"),
            mcq("What does JSON stand for?", "Web", "JavaScript Object Notation", "Java Source Object Network", "Joint System Open Name", "JavaScript Order Node", "A"),
            mcq("Which HTML tag is used to create a hyperlink?", "Web", "<link>", "<a>", "<href>", "<url>", "B"),
            mcq("Which CSS framework uses classes like btn, container, and row?", "Web", "Bootstrap", "Django", "Flask", "Maven", "A"),
            mcq("What does CORS stand for?", "Web", "Cross-Origin Resource Sharing", "Central Object Routing System", "Client Output Request Service", "Common Origin Rest Security", "A"),
            mcq("Which tool is used to build React apps quickly with ES modules?", "Web", "Gradle", "Vite", "Tomcat", "Jenkins", "B"),
            mcq("Which Spring Boot annotation marks the main application class?", "Spring Boot", "@RestController", "@SpringBootApplication", "@Service", "@Entity", "B"),
            mcq("Which annotation creates a REST controller in Spring?", "Spring Boot", "@Repository", "@Entity", "@RestController", "@ComponentScan", "C"),
            mcq("Which annotation maps a JPA class to a database table?", "Spring Boot", "@Table", "@PathVariable", "@Bean", "@RequestBody", "A"),
            mcq("Which dependency handles automatic service discovery in Spring Cloud?", "Spring Boot", "Eureka", "Swagger", "Lombok", "Mockito", "A"),
            mcq("What does JWT stand for?", "Spring Boot", "Java Web Tool", "JSON Web Token", "JavaScript Window Type", "Java Wire Transfer", "B"),
            mcq("Which port does Eureka Server use by default?", "Spring Boot", "8080", "3306", "8761", "9092", "C"),
            mcq("What is Apache Kafka primarily used for?", "Spring Boot", "Styling web pages", "Event streaming / messaging", "Compiling Java code", "Managing Git branches", "B"),
            mcq("Which annotation is used for dependency injection in Spring?", "Spring Boot", "@Autowired", "@Id", "@GetMapping", "@Override", "A"),
            mcq("Which tool automatically generates API documentation UI in Spring Boot?", "Spring Boot", "JUnit", "Swagger / OpenAPI", "Docker", "Vite", "B"),
            mcq("Which library is commonly used for mocking dependencies in Java unit tests?", "Spring Boot", "Mockito", "Bootstrap", "MySQL", "Kafka", "A"),
            mcq("Which OSI layer handles routing of packets across networks?", "Networks", "Physical", "Data Link", "Network", "Application", "C"),
            mcq("Which protocol is used for secure web browsing?", "Networks", "HTTP", "FTP", "HTTPS", "Telnet", "C"),
            mcq("Which command checks network connectivity to a host?", "Networks", "ls", "ping", "cd", "mkdir", "B"),
            mcq("What is the default port for MySQL?", "Networks", "1433", "5432", "3306", "27017", "C"),
            mcq("What is the default port for Apache Kafka?", "Networks", "8080", "9092", "6379", "8761", "B")
        );
        repo.saveAll(mcqs);
    }

    private Question mcq(String text, String subject, String a, String b, String c, String d, String correct) {
        return new Question(text, subject, "MCQ", a, b, c, d, correct, 1, "faculty@exam.com");
    }
}
