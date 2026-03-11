
import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

public class Server {
    private static final int PORT=12345;
    private static CopyOnWriteArrayList<ClientHandler> clients=new CopyOnWriteArrayList<>();

    public static void main(String[] args) {
        try {
            ServerSocket serverSocket= new ServerSocket(PORT);
            System.out.println("Server is ruuning and waiting for connections");

            new Thread(() -> {
                Scanner sc = new Scanner(System.in);
                while(true) {
                    String serverMessage=sc.nextLine();
                    broadcast("[Server] : "+ serverMessage,null);
                }
            }).start();

            // incoming connections
            while(true) {
                Socket clientSocket=serverSocket.accept();
                System.out.println("New cilent connected: "+clientSocket);

                ClientHandler clientHandler = new ClientHandler(clientSocket);
                clients.add(clientHandler);
                new Thread(clientHandler).start();
            }
        } catch(IOException e) {
            e.printStackTrace();
        }
    }
    public static void broadcast(String message, ClientHandler sender) {
        for(ClientHandler cilent:clients) {
            if(cilent!=sender) {
                cilent.sendMessage(message);     
            }
        }
    }
    private static class ClientHandler implements Runnable {
        private Socket clientSocket;
        private PrintWriter out;
        private BufferedReader in;
        private String username;

        public ClientHandler(Socket socket) {
            this.clientSocket=socket;
            try {
                out= new PrintWriter(clientSocket.getOutputStream(),true);
                in=new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            } catch(IOException e) {
                e.printStackTrace();
            }
        }
        @Override
        public void run() {
            try {
                out.println("enter your username: ");
                username=in.readLine();
                System.out.println("User: "+username+"connected ");
                out.println("Welcome to chat,"+ username+"!");
                out.println("TYpe your Message !");

                String inputLine;
                while((inputLine=in.readLine())!=null) {
                    System.out.println("["+ username+ "]:"+inputLine);
                    broadcast("["+username+ "]:"+inputLine,this);
                }
                clients.remove(this);
                System.out.println("user: "+username+"disconnected!");
            } catch(IOException e) {
                e.printStackTrace();
            } finally {
                try {
                    in.close();
                    out.close();
                    clientSocket.close();
                } catch(IOException e) {
                    e.printStackTrace();
                }
            }
        }
        public void sendMessage(String message)  {
            out.println(message);
        }
    }
}




