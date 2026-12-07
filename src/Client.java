import java.io.PrintWriter;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    static void main(String[] args) {
        Scanner input = new Scanner(System.in);
        try {
            Socket socket = new Socket("localhost", 5000);
            Scanner serverInput = new Scanner(socket.getInputStream());
            PrintWriter output = new PrintWriter(socket.getOutputStream(), true);
            int choice = 0;
            while (choice != 6) {
                System.out.println("====================================================================================");
                System.out.println("=======================BANK MANAGEMENT SYSTEM======================================");
                System.out.println("====================================================================================");
                System.out.println();
                System.out.println("1. Create Account");
                System.out.println("2. Deposit Money");
                System.out.println("3. Withdraw Money");
                System.out.println("4. Check Balance");
                System.out.println("5. Account Details");
                System.out.println("6. Exit");
                System.out.println("==================================================================================");
                try {
                    System.out.print("Enter the choice: ");
                    choice = input.nextInt();
                    if (choice == 1) {
                        System.out.print("Account Number: ");
                        int number = input.nextInt();
                        input.nextLine();
                        System.out.print("Account Holder Name: ");
                        String name = input.nextLine();
                        System.out.print("Create 4-digit PIN: ");
                        int pin = input.nextInt();
                        System.out.print("Initial Balance: ");
                        double balance = input.nextDouble();
                        System.out.print("Account Type: ");
                        String type = input.next();
                        output.println("CREATE," + number + "," + name + "," + pin + "," + balance + "," + type);
                    } else if (choice == 2) {
                        System.out.print("Account Number: ");
                        int number = input.nextInt();
                        System.out.print("Enter PIN: ");
                        int pin = input.nextInt();
                        System.out.print("Enter Deposit Amount: ");
                        double amount = input.nextDouble();
                        output.println("DEPOSIT," + number + "," + pin + "," + amount);
                    } else if (choice == 3) {
                        System.out.print("Account Number: ");
                        int number = input.nextInt();
                        System.out.print("Enter PIN: ");
                        int pin = input.nextInt();
                        System.out.print("Enter Withdrawal Amount: ");
                        double amount = input.nextDouble();
                        output.println("WITHDRAW," + number + "," + pin + "," + amount);
                    } else if (choice == 4) {
                        System.out.print("Account Number: ");
                        int number = input.nextInt();
                        System.out.print("Enter PIN: ");
                        int pin = input.nextInt();
                        output.println("BALANCE," + number + "," + pin);
                    } else if (choice == 5) {
                        System.out.print("Account Number: ");
                        int number = input.nextInt();
                        System.out.print("Enter PIN: ");
                        int pin = input.nextInt();
                        output.println("DETAILS," + number + "," + pin);
                    } else if (choice == 6) {
                        output.println("EXIT");
                        break;
                    } else {
                        System.out.println("Invalid choice.");
                        continue;
                    }
                    if (choice != 6) {
                        System.out.println("\nSERVER: " + serverInput.nextLine());
                    }
                } catch (Exception e) {
                    System.out.println("Invalid input! " + "Please enter correct data.");
                    input.nextLine();
                } finally {
                    System.out.println("Operation completed");
                }
            }
            socket.close();
        } catch (Exception e) {
            System.out.println("Cannot connect to server.");
        } finally {
            System.out.println("Client closed.");
        }
        input.close();
    }
}
