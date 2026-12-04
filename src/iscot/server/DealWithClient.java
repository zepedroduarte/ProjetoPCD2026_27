package iscot.server;

import java.io.EOFException;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;

import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.RegistrationEvent;

public class DealWithClient extends Thread {

	private final Socket socket;
	private final Server server;
	private ObjectInputStream in;
	private ObjectOutputStream out;

	private int deviceId = -1;
	private Areas area;
	private Type type;

	public DealWithClient(Socket socket, Server server) {
		this.socket = socket;
		this.server = server;
	}

	@Override
	public void run() {
		try {
			doConnections();
			if (registerClient()) {
				serve();
			}
		} catch (IOException | ClassNotFoundException e) {
			System.err.println("Erro com o cliente #" + deviceId + ": " + e.getMessage());
		} finally {
			if (deviceId != -1) {
				System.out.println("Cliente #" + deviceId + " (" + type + " em " + area + ") desligou-se");
				server.removeClient(this);
			}
			try {
				socket.close();
			} catch (IOException e) {
				// a fechar
			}
		}
	}

	private void doConnections() throws IOException {
		out = new ObjectOutputStream(socket.getOutputStream());
		in = new ObjectInputStream(socket.getInputStream());
	}

	private boolean registerClient() throws IOException, ClassNotFoundException {
		Object obj = in.readObject();
		if (!(obj instanceof RegistrationEvent registration) || registration.getArea() == null || registration.getType() == null) {
			System.out.println("Registo recusado: " + obj);
			send(-1);
			return false;
		}
		area = registration.getArea();
		type = registration.getType();
		deviceId = server.generateId();
		send(deviceId);
		server.addClient(this);
		System.out.println("Cliente #" + deviceId + " registado: " + type + " em " + area);
		return true;
	}

	private void serve() throws IOException, ClassNotFoundException {
		while (true) {
			Event event = (Event) in.readObject();
			System.out.println("Recebido de #" + deviceId + ": " + event);
			server.route(event, this);
		}
	}

	public synchronized void send(Object obj) throws IOException {
		out.writeObject(obj);
		out.flush();
	}

	public int getDeviceId() { return deviceId; }
	public Areas getArea() { return area; }
	public Type getType() { return type; }
}
