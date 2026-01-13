import java.io.*;
import java.util.*;


class DuplicateEmployeeException extends Exception {
    public DuplicateEmployeeException(String msg) {
        super(msg);
    }
}

class InvalidSalaryException extends Exception {
    public InvalidSalaryException(String msg) {
        super(msg);
    }
}

class EmployeeNotFoundException extends Exception {
    public EmployeeNotFoundException(String msg) {
        super(msg);
    }
}


class Employee implements Serializable {
    private int id;
    private String name;
    private String department;
    private double salary;

    public Employee(int id, String name, String dept, double salary) {
        this.id = id;
        this.name = name;
        this.department = dept;
        this.salary = salary;
    }

    public int getId() { return id; }
    public String getDepartment() { return department; }
    public void setSalary(double salary) { this.salary = salary; }

    @Override
    public String toString() {
        return String.format("ID:%d | Name:%s | Dept:%s | Salary:₹%.2f",
                id, name, department, salary);
    }

    public String toFileString() {
        return id + "," + name + "," + department + "," + salary;
    }

    public static Employee fromFileString(String line) {
        String[] p = line.split(",");
        return new Employee(
                Integer.parseInt(p[0]),
                p[1],
                p[2],
                Double.parseDouble(p[3])
        );
    }
}


public class EmployeeManagementSystem {

    private static final String FILE_NAME = "employees.txt";
    private static Map<Integer, Employee> employeeMap = new HashMap<>();
    private static Scanner sc = new Scanner(System.in);


    public static void main(String[] args) {

        loadFromFile();

        if (!login()) {
            System.out.println("✗ Authentication Failed!");
            return;
        }

        while (true) {
            showMenu();
            try {
                int choice = Integer.parseInt(sc.nextLine());
                switch (choice) {
                    case 1 -> addEmployee();
                    case 2 -> displayEmployees();
                    case 3 -> searchEmployee();
                    case 4 -> updateSalary();
                    case 5 -> deleteEmployee();
                    case 6 -> displaySortedEmployees();
                    case 7 -> displayDepartments();
                    case 8 -> {
                        System.out.println("✓ Exiting System...");
                        System.exit(0);
                    }
                    default -> System.out.println("✗ Invalid choice!");
                }
            } catch (Exception e) {
                System.out.println("ERROR: " + e.getMessage());
            }
        }
    }


    private static boolean login() {
        System.out.println("\n╔══════════════════════════════════════╗");
        System.out.println("║         EMPLOYEE LOGIN               ║");
        System.out.println("╚══════════════════════════════════════╝");

        System.out.print("Username: ");
        String user = sc.nextLine();
        System.out.print("Password: ");
        String pass = sc.nextLine();

        return user.equals("admin") && pass.equals("admin123");
    }


    private static void showMenu() {
        System.out.println("\n╔══════════════════════════════════════════════╗");
        System.out.println("║        EMPLOYEE MANAGEMENT SYSTEM            ║");
        System.out.println("╠══════════════════════════════════════════════╣");
        System.out.println("║ 1. Add Employee                              ║");
        System.out.println("║ 2. Display All Employees                    ║");
        System.out.println("║ 3. Search Employee by ID                    ║");
        System.out.println("║ 4. Update Employee Salary                   ║");
        System.out.println("║ 5. Delete Employee                          ║");
        System.out.println("║ 6. Display Sorted Employees                 ║");
        System.out.println("║ 7. Display Departments                      ║");
        System.out.println("║ 8. Exit                                     ║");
        System.out.println("╚══════════════════════════════════════════════╝");
        System.out.print("Enter choice: ");
    }


    private static void addEmployee() throws Exception {
        System.out.print("ID: ");
        int id = Integer.parseInt(sc.nextLine());

        if (employeeMap.containsKey(id))
            throw new DuplicateEmployeeException("Employee ID already exists!");

        System.out.print("Name: ");
        String name = sc.nextLine();

        System.out.print("Department: ");
        String dept = sc.nextLine();
        if (dept.isEmpty())
            throw new IllegalArgumentException("Department cannot be empty!");

        System.out.print("Salary: ");
        double sal = Double.parseDouble(sc.nextLine());
        if (sal <= 0)
            throw new InvalidSalaryException("Salary must be positive!");

        employeeMap.put(id, new Employee(id, name, dept, sal));
        saveToFile();
        System.out.println("✓ Employee added successfully");
    }


    private static void displayEmployees() {
        if (employeeMap.isEmpty()) {
            System.out.println("No employees found");
            return;
        }
        employeeMap.values().forEach(System.out::println);
    }


    private static void searchEmployee() throws Exception {
        System.out.print("Enter Employee ID: ");
        int id = Integer.parseInt(sc.nextLine());

        Employee e = employeeMap.get(id);
        if (e == null)
            throw new EmployeeNotFoundException("Employee not found!");

        System.out.println(e);
    }

    private static void updateSalary() throws Exception {
        System.out.print("Employee ID: ");
        int id = Integer.parseInt(sc.nextLine());

        Employee e = employeeMap.get(id);
        if (e == null)
            throw new EmployeeNotFoundException("Employee not found!");

        System.out.print("New Salary: ");
        double sal = Double.parseDouble(sc.nextLine());
        if (sal <= 0)
            throw new InvalidSalaryException("Salary must be positive!");

        e.setSalary(sal);
        saveToFile();
        System.out.println("✓ Salary updated");
    }


    private static void deleteEmployee() throws Exception {
        System.out.print("Employee ID: ");
        int id = Integer.parseInt(sc.nextLine());

        if (employeeMap.remove(id) == null)
            throw new EmployeeNotFoundException("Employee not found!");

        saveToFile();
        System.out.println("✓ Employee deleted");
    }


    private static void displaySortedEmployees() {
        TreeMap<Integer, Employee> sorted = new TreeMap<>(employeeMap);
        sorted.values().forEach(System.out::println);
    }


    private static void displayDepartments() {
        Set<String> depts = new HashSet<>();
        for (Employee e : employeeMap.values())
            depts.add(e.getDepartment());

        System.out.println("Departments:");
        depts.forEach(System.out::println);
    }


    private static void saveToFile() {
        try (PrintWriter pw = new PrintWriter(new FileWriter(FILE_NAME))) {
            for (Employee e : employeeMap.values()) {
                pw.println(e.toFileString());
            }
        } catch (IOException e) {
            System.out.println("File write error");
        }
    }

    private static void loadFromFile() {
        File file = new File(FILE_NAME);
        if (!file.exists()) return;

        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            while ((line = br.readLine()) != null) {
                Employee e = Employee.fromFileString(line);
                employeeMap.put(e.getId(), e);
            }
        } catch (IOException e) {
            System.out.println("File read error");
        }
    }
}
