import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Scanner;

// Task class
class Task implements Serializable {
    private static final long serialVersionUID = 1L;
    private String title, description;
    private Date dueDate;
    private boolean isComplete;

    public Task(String title, String description, Date dueDate) {
        this.title = title;
        this.description = description;
        this.dueDate = dueDate;
        this.isComplete = false;
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Date getDueDate() { return dueDate; }
    public boolean isComplete() { return isComplete; }
    public void setComplete(boolean isComplete) { this.isComplete = isComplete; }

    @Override
    public String toString() {
        return String.format("\nTitle: %s\nDescription: %s\nDue Date: %s\nIs Complete: %s",
                title, description, new SimpleDateFormat("yyyy-MM-dd").format(dueDate),
                isComplete ? "Yes" : "No");
    }
}

        // TaskManager class
        class TaskManager {
            private List<Task> tasks = new ArrayList<>();
            public void addTask(Task task) { tasks.add(task); }
            public void removeTask(int index) { if (index >= 0 && index < tasks.size()) tasks.remove(index); }
            public List<Task> getAllTasks() { return tasks; }
        }

        // Main class
        public class ToDoListManager {
            private TaskManager taskManager = new TaskManager();
            private Scanner scanner = new Scanner(System.in);

            public static void main(String[] args) {
                new ToDoListManager().run();
            }

            public void run() {
                int choice;
                do {
                    System.out.println("\n-:To-Do List Manager:-\n1. Add a new task\n2. View all tasks\n3. Update a task\n4. Delete a task\n5. Mark a task as Complete\n6. Exit");
                    System.out.print("Choose an option: ");
                    choice = scanner.nextInt();
                    scanner.nextLine();
                    switch (choice) {
                        case 1: addTask(); break;
                        case 2: viewTasks(); break;
                        case 3: updateTask(); break;
                        case 4: deleteTask(); break;
                        case 5: markTaskAsComplete(); break;
                        case 6: System.out.println("Exiting."); break;
                        default: System.out.println("Invalid choice.");
                    }
                } while (choice != 6);
            }

            private boolean isValidDate(String dateString) {
                String[] parts = dateString.split("-");
                if (parts.length != 3) return false;

                int year, month, day;
                try {
                    year = Integer.parseInt(parts[0]);
                    month = Integer.parseInt(parts[1]);
                    day = Integer.parseInt(parts[2]);
                } catch (NumberFormatException e) {
                    return false; // Not a valid number
                }

                return month >= 1 && month <= 12 && day >= 1 && day <= 31;
            }

            private void addTask() {
                System.out.print("Enter title: ");
                String title = scanner.nextLine();
                System.out.print("Enter description: ");
                String description = scanner.nextLine();
                System.out.print("Enter due date (yyyy-MM-dd): ");
                String dateString = scanner.nextLine();

                if (!isValidDate(dateString)) {
                    System.out.println("Invalid date format.");
                    return;
                }

                try {
                    Date dueDate = new SimpleDateFormat("yyyy-MM-dd").parse(dateString);
                    taskManager.addTask(new Task(title, description, dueDate));
                    System.out.println("Task added successfully.");
                } catch (Exception e) {
                    System.out.println("Invalid date format.");
                }
            }

            private void viewTasks() {
                if (taskManager.getAllTasks().isEmpty()) {
                    System.out.println("No tasks.");
                } else {
                    for (int i = 0; i < taskManager.getAllTasks().size(); i++) {
                        System.out.println("\nTask " + (i + 1) + ":" + taskManager.getAllTasks().get(i));
                    }
                }
            }

            private void updateTask() {
                System.out.print("Enter task number to update: ");
                int index = scanner.nextInt() - 1;
                scanner.nextLine();
                if (index >= 0 && index < taskManager.getAllTasks().size()) {
                    System.out.print("Enter new title: ");
                    String title = scanner.nextLine();
                    System.out.print("Enter new description: ");
                    String description = scanner.nextLine();
                    System.out.print("Enter new due date (yyyy-MM-dd): ");
                    String dateString = scanner.nextLine();

                    if (!isValidDate(dateString)) {
                        System.out.println("Invalid date format.");
                        return;
                    }

                    try {
                        Date dueDate = new SimpleDateFormat("yyyy-MM-dd").parse(dateString);
                        Task task = taskManager.getAllTasks().get(index);
                        task.setComplete(false); // Reset completion status on update
                        System.out.println("Task updated successfully.");
                    } catch (Exception e) {
                        System.out.println("Invalid date format.");
                    }
                } else {
                    System.out.println("Invalid task number.");
                }
            }

            private void deleteTask() {
                System.out.print("Enter task number to delete: ");
                int index = scanner.nextInt() - 1;
                if (index >= 0 && index < taskManager.getAllTasks().size()) {
                    taskManager.removeTask(index);
                    System.out.println("Task deleted successfully.");
                } else {
                    System.out.println("Invalid task number.");
                }
            }

            private void markTaskAsComplete() {
                System.out.print("Enter task number to mark as complete: ");
                int index = scanner.nextInt() - 1;
                if (index >= 0 && index < taskManager.getAllTasks().size()) {
                    taskManager.getAllTasks().get(index).setComplete(true);
                    System.out.println("Task marked as complete.");
                } else {
                    System.out.println("Invalid task number.");
                }
            }
        }
