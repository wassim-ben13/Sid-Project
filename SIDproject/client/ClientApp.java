import java.io.*;
import java.net.*;
import java.util.*;

public class ClientApp {

    public static void main(String[] args) throws Exception {

        Scanner sc = new Scanner(System.in);

        while (true) {
            System.out.print("Command: ");
            String cmd = sc.nextLine();

            Socket socket = new Socket("localhost", 5000);
            PrintWriter out = new PrintWriter(socket.getOutputStream(), true);
            BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            out.println(cmd);

            String response = in.readLine();
            System.out.println("Response: " + response);

            socket.close();

            if (cmd.equals("quit")) break;
        }
    }
}
