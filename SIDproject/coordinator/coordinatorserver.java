import java.io.*;
import java.net.*;
import java.util.*;

public class CoordinatorServer {

    static List<InetSocketAddress> libraryServers = new ArrayList<>();

    public static void main(String[] args) throws Exception {
        // Liste des serveurs de bibliothèques
        libraryServers.add(new InetSocketAddress("localhost", 6001));
        libraryServers.add(new InetSocketAddress("localhost", 6002));

        ServerSocket serverSocket = new ServerSocket(5000);
        System.out.println("Coordinator Server running on port 5000...");

        while (true) {
            Socket client = serverSocket.accept();
            new ClientHandler(client).start();
        }
    }

    static class ClientHandler extends Thread {
        Socket client;

        ClientHandler(Socket client) {
            this.client = client;
        }

        public void run() {
            try {
                BufferedReader in = new BufferedReader(new InputStreamReader(client.getInputStream()));
                PrintWriter out = new PrintWriter(client.getOutputStream(), true);

                String request = in.readLine();

                if (request.startsWith("search")) {
                    String keyword = request.split(" ")[1];
                    StringBuilder result = new StringBuilder();

                    for (InetSocketAddress addr : libraryServers) {
                        try {
                            Socket s = new Socket(addr.getHostName(), addr.getPort());
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));

                            pw.println(request);
                            result.append(br.readLine()).append("\n");
                            s.close();
                        } catch (Exception e) {
                            System.out.println("Library server offline: " + addr.getPort());
                        }
                    }
                    out.println(result.toString());
                }

                else if (request.startsWith("lease") || request.startsWith("return")) {
                    boolean done = false;
                    for (InetSocketAddress addr : libraryServers) {
                        try {
                            Socket s = new Socket(addr.getHostName(), addr.getPort());
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));

                            pw.println(request);
                            String resp = br.readLine();

                            if (!resp.equals("NOT_FOUND")) {
                                out.println(resp);
                                done = true;
                                s.close();
                                break;
                            }
                            s.close();
                        } catch (Exception ignored) {}
                    }
                    if (!done) out.println("Book not found.");
                }

                else if (request.equals("stats")) {
                    StringBuilder stats = new StringBuilder();
                    for (InetSocketAddress addr : libraryServers) {
                        try {
                            Socket s = new Socket(addr.getHostName(), addr.getPort());
                            PrintWriter pw = new PrintWriter(s.getOutputStream(), true);
                            BufferedReader br = new BufferedReader(new InputStreamReader(s.getInputStream()));

                            pw.println("stats");
                            stats.append(br.readLine()).append("\n");
                            s.close();
                        } catch (Exception ignored) {}
                    }
                    out.println(stats.toString());
                }

                client.close();

            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

