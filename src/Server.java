import java.io.PrintWriter;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Scanner;

public class Server {
    static void main(String[] args) {
        Bank bank = new Bank();
        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("====================================================================");
            System.out.println("===================BANK SERVER STARTED===============================");
            System.out.println("====================================================================");
            System.out.println();
            System.out.println("Waiting for client");
            Socket socket = serverSocket.accept();
            System.out.println("Client connected successfully");
            Scanner input = new Scanner(socket.getInputStream());
            PrintWriter output = new PrintWriter(socket.getOutputStream(), true);
            while (true) {
                String request = input.nextLine();
                if (request.equals("EXIT")) {
                    break;
                }
                String[] data = request.split(",");
                String operation = data[0];
                String response = "";
                if (operation.equals("CREATE")) {
                    int num = Integer.parseInt(data[1]);
                    String name = data[2];
                    int pin = Integer.parseInt(data[3]);
                    double balance = Double.parseDouble(data[4]);
                    Account account;
                    if (data[5].equalsIgnoreCase("S")) {
                        account = new SavingAccount(num, name, pin, balance);
                    } else {
                        account = new CurrentAccount(num, name, pin, balance);
                    }
                    response = bank.createAccount(account);
                } else if (operation.equals("DEPOSIT")) {
                    response = bank.deposit(Integer.parseInt(data[1]), Integer.parseInt(data[2]), Double.parseDouble(data[3]));
                } else if (operation.equals("WITHDRAW")) {
                    response = bank.withdraw(Integer.parseInt(data[1]), Integer.parseInt(data[2]), Double.parseDouble(data[3]));
                } else if (operation.equals("BALANCE")) {
                    response = bank.balance(Integer.parseInt(data[1]), Integer.parseInt(data[2]));
                } else if (operation.equals("DETAILS")) {
                    response = bank.details(Integer.parseInt(data[1]), Integer.parseInt(data[2]));
                } else {
                    response = "Invalid operation";
                }
                output.println(response);
            }
            socket.close();
            serverSocket.close();
        } catch (Exception e) {
            System.out.println("Server Error: " + e.getMessage());
        } finally {
            System.out.println("Server operation completed.");
        }
    }
}
