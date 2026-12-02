package iscot.client;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.InetAddress;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.RegistrationEvent;


public class ServerConnection {

	private Socket socket;
	private ObjectInputStream in;
	private ObjectOutputStream out;
	private int deviceId = -1;

	public void connectToServer(String host, int porto) throws IOException {
		InetAddress endereco = InetAddress.getByName(host);
		socket = new Socket(endereco, porto);
		in = new ObjectInputStream(socket.getInputStream());
		out = new ObjectOutputStream(socket.getOutputStream());
	}

	public int register(Areas area, Type type) throws IOException, ClassNotFoundException {
		send(new RegistrationEvent(area, type));
		int id = (Integer) in.readObject();
		if (id < 0) {
			close();
			throw new IOException("Registo recusado pelo servidor");
		}
		deviceId = id;
		return id;
	}

	public synchronized void send(Event evento) throws IOException {
		out.writeObject(evento);
		out.flush();
	}

	public Object receive() throws IOException, ClassNotFoundException {
		return in.readObject();
	}

	public int getDeviceId() {
		return deviceId;
	}

	public void close() {
		try {
			socket.close();
		} catch (IOException e) {
		}
	}
}
