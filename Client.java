
import java.io.*;
import java.net.*;
import java.util.*; //Scanner

public class Client {
    private static final String SERVER_ADDRESS ="localhost";
    private static final int SERVER_PORT=12345;
    public static void main(String[] args) {
        try {
            Socket st= new Socket(SERVER_ADDRESS,SERVER_PORT);
            System.out.println("connected to chat server");

            PrintWriter out= new PrintWriter(st.getOutputStream(),true);
            BufferedReader in= new BufferedReader(new InputStreamReader(st.getInputStream()));

            new Thread(() -> {
                try {
                    String serverResponse;
                    while((serverResponse=in.readLine())!=null) {
                        System.out.println(serverResponse);
                    }
                }catch(IOException e) {
                    e.printStackTrace();
                }
            }).start();

            Scanner sc = new Scanner(System.in);
            String userInput;
            while(true) {
                userInput=sc.nextLine();
                out.println(userInput);

            }

        } catch(IOException e) {
            e.printStackTrace();
        }
    }
}