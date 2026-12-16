package mp9.nf2.tcp.apunts_v2;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;
import java.net.UnknownHostException;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;


public class TcpSocketClient {
    private Scanner sc = new Scanner(System.in);
    private String nom;

    public void connect(String address, int port) {
        System.out.print("Nom: ");
        nom = sc.nextLine();
        Missatge serverData;
        Missatge request;
        boolean continueConnected=true;
        Socket socket;
        ObjectInputStream in;
        ObjectOutputStream out;
        try {
            socket = new Socket(InetAddress.getByName(address), port);
            //l'output s'ha de crear (i buidar) abans que l'input per evitar bloquejos
            out = new ObjectOutputStream(socket.getOutputStream());
            out.flush();
            in = new ObjectInputStream(socket.getInputStream());
            //el client atén el port fins que decideix finalitzar
            while(continueConnected){
                serverData = (Missatge) in.readObject();
                //processament de les dades rebudes i obtenció d'una nova petició
                request = getRequest(serverData);
                //enviament de la petició
                out.writeObject(request);
                out.flush(); //assegurem que s'envia
                //comprovem si la petició és un petició de finalització i en cas
                //que ho sigui ens preparem per sortir del bucle
                System.out.println("waiting...");
                continueConnected = mustFinish(request);
            }

            close(socket);
        } catch (UnknownHostException ex) {
            System.out.printf("Error de connexió. No existeix el host, %s", ex);
        } catch (IOException ex) {
            System.out.printf("Error de connexió indefinit, %s", ex);
        } catch (ClassNotFoundException ex) {
            System.out.printf("Error: objecte rebut desconegut, %s", ex);
        }

    }

    private boolean mustFinish(Missatge request) {
        return !"bye".equals(request.getMissatge());
    }

    private Missatge getRequest(Missatge serverData) {
        System.out.println(serverData);
        System.out.print("$ ");
        return new Missatge(nom, sc.nextLine());
    }

    private void close(Socket socket){
        //si falla el tancament no podem fer gaire cosa, només enregistrar
        //el problema
        try {
            //tancament de tots els recursos
            if(socket!=null && !socket.isClosed()){
                if(!socket.isInputShutdown()){
                    socket.shutdownInput();
                }
                if(!socket.isOutputShutdown()){
                    socket.shutdownOutput();
                }
                socket.close();
            }
        } catch (IOException ex) {
            //enregistrem l'error amb un objecte Logger
            Logger.getLogger(TcpSocketClient.class.getName()).log(Level.SEVERE, null, ex);
        }
    }

    public static void main(String[] args) {
        TcpSocketClient tcpSocketClient = new TcpSocketClient();
        tcpSocketClient.connect("localhost", 9090);
    }
}
