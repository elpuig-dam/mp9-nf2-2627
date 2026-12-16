package mp9.nf2.tcp.apunts_v2;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class TcpThreadServer extends Thread {
    private static final String NOM = "server";
    private Socket clientSocket;
    private Scanner sc = new Scanner(System.in);

    public TcpThreadServer(Socket clientSocket) {
        this.clientSocket = clientSocket;
    }

    public void run() {
        boolean farewellMessage=false;
        Missatge clientMessage=new Missatge("client", "client connectat...");
        ObjectInputStream in=null;
        ObjectOutputStream out=null;
        try {
            //l'output s'ha de crear (i buidar) abans que l'input per evitar bloquejos
            out = new ObjectOutputStream(clientSocket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(clientSocket.getInputStream());
            System.out.println("Canals d'e/s establerts...");
            do{
                //processem el missatge del client i generem la resposta
                Missatge dataToSend = processData(clientMessage);
                out.writeObject(dataToSend);
                out.flush();
                System.out.println("waiting...");
                clientMessage=(Missatge) in.readObject();
                farewellMessage = isFarewellMessage(clientMessage);
            }while((clientMessage) != null && !farewellMessage);
        } catch (IOException | ClassNotFoundException ex) {
            Logger.getLogger(TcpSocketServer.class.getName()).log(Level.SEVERE, null, ex);
        }
        closeClient(clientSocket);

    }

    private Missatge processData(Missatge data) {
        System.out.println(data.getNom() + "$: " + data.getMissatge());
        System.out.print("$ ");
        return new Missatge(NOM, sc.nextLine());
    }

    private boolean isFarewellMessage(Missatge msg) {
        return msg != null && "bye".equals(msg.getMissatge());
    }

    private void closeClient(Socket clientSocket){
        //si falla el tancament no podem fer gaire cosa, només enregistrar
        //el problema
        try {
            //tancament de tots els recursos
            if(clientSocket!=null && !clientSocket.isClosed()){
                if(!clientSocket.isInputShutdown()){
                    clientSocket.shutdownInput();
                }
                if(!clientSocket.isOutputShutdown()){
                    clientSocket.shutdownOutput();
                }
                clientSocket.close();
            }
        } catch (IOException ex) {
            //enregistrem l'error amb un objecte Logger
            Logger.getLogger(TcpSocketServer.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

}
