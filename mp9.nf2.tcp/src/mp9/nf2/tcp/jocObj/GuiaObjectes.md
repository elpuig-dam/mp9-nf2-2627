# Enviament d'objectes per sockets (TCP i UDP)

## 1. Requisit comú: classe `Serializable`

```java
public class Tauler implements Serializable {
    private static final long serialVersionUID = 1L;
    // atributs: tipus primitius, String, arrays, o altres Serializable
}
```

- Tots els atributs han de ser serialitzables; els que no, es marquen `transient` (no s'envien).
- Client i servidor han de tenir **la mateixa classe** (mateix package i nom).
- L'objecte es **copia**: si el modifiques després d'enviar-lo, el receptor no ho veu.

## 2. TCP

Es fan servir els streams del socket embolcallats amb `ObjectOutputStream` / `ObjectInputStream`.

**Emissor**
```java
ObjectOutputStream oos = new ObjectOutputStream(socket.getOutputStream());
oos.writeObject(jugada);
oos.flush();
```

**Receptor**
```java
ObjectInputStream ois = new ObjectInputStream(socket.getInputStream());
Jugada j = (Jugada) ois.readObject();   // ClassNotFoundException
```

Punts clau:
- Es pot enviar més d'un objecte pel mateix stream: un `writeObject` per cada `readObject`, en el mateix ordre.
- **Evita deadlocks**: el constructor de `ObjectInputStream` es bloqueja fins rebre la capçalera de l'altre costat. Si els dos costats creen primer l'`ObjectInputStream`, es queden penjats. Crea primer l'`ObjectOutputStream` (+ `flush()`) o assegura't que un costat escriu primer.
- Si reutilitzes el mateix `ObjectOutputStream` i envies **el mateix objecte modificat**, per defecte s'envia una referència a l'anterior. Usa `oos.reset()` o `writeUnshared()` abans de reenviar-lo.
- Si crees un `ObjectOutputStream` nou per cada enviament, també has de crear un `ObjectInputStream` nou per cada recepció (com fan `ClientTcpAdivina_Obj` i `ThreadSevidorAdivina_Obj`). No barregis els dos mètodes sobre un mateix socket.
- Tancar el stream tanca el socket.

## 3. UDP

UDP envia `byte[]` dins d'un `DatagramPacket`, per tant cal convertir l'objecte a bytes (serialitzar) i viceversa, amb `ByteArrayOutputStream` / `ByteArrayInputStream`.

**Emissor**
```java
ByteArrayOutputStream bos = new ByteArrayOutputStream();
ObjectOutputStream oos = new ObjectOutputStream(bos);
oos.writeObject(tauler);
oos.flush();
byte[] dades = bos.toByteArray();

DatagramPacket paquet = new DatagramPacket(dades, dades.length, adreca, port);
socket.send(paquet);          // DatagramSocket (o MulticastSocket)
```

**Receptor**
```java
byte[] buffer = new byte[4096];                 // prou gran per a l'objecte
DatagramPacket paquet = new DatagramPacket(buffer, buffer.length);
socket.receive(paquet);

ByteArrayInputStream bis = new ByteArrayInputStream(paquet.getData(), 0, paquet.getLength());
ObjectInputStream ois = new ObjectInputStream(bis);
Tauler t = (Tauler) ois.readObject();
```