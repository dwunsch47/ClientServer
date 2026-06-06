import java.util.Scanner;

public class Main {
    static void main() {
        System.out.print("Type your user name: ");
        Scanner scanner = new Scanner(System.in);
        String userName = scanner.nextLine();
        Client client = new Client(userName);
        client.connect();
    }
}
