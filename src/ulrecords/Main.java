
package ulrecords;

import java.util.Scanner;

public class Main {

    public static void main(String[] args) {

        Scanner scanner = new Scanner(System.in);
        int choice = -1;

        System.out.println("UL Student Records System");

        while (choice != 0) {
            System.out.println("\n--- Main Menu ---");
            System.out.println("1. View students");
            System.out.println("2. Add student");
            System.out.println("3. View programmes");
            System.out.println("4. Add programme");
            System.out.println("5. View modules");
            System.out.println("6. Add modules");
            System.out.println("0. Exit");
            System.out.print("Choice: ");

            if (!scanner.hasNextInt()) {
                System.out.println("Please enter a number.");
                scanner.nextLine();
                continue;
            }

            choice = scanner.nextInt();

            switch (choice) {
                case 1:
                    System.out.println("View students selected");
                    break;

                case 2:
                    System.out.println("Add student selected");
                    break;

                case 3:
                    System.out.println("View programmes selected");
                    break;

                case 4:
                    System.out.println("Add programme");
                    break;
                
                case 5:
                    System.out.println("View modules");
                    break;
                
                case 6:
                    System.out.println("Add modules");
                    break;

                case 0:
                    System.out.println("Adios amigooooo");
                    break;

                default:
                    System.out.println("Invalid choice");
            }
        }

        scanner.close();
    }
}
