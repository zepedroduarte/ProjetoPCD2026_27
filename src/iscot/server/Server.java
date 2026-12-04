package iscot.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;
import java.util.List;

import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.order.HighLevelOrderEvent;
import iscot.events.sensor.SensorEvent;

public class Server {

	public static final int PORT = 8080;

	private final int port;
	private final List<DealWithClient> clients = new ArrayList<>();
	private int nextId = 1;

	public Server(int port) {
		this.port = port;
	}

	public static void main(String[] args) {
		int port = PORT;
		if (args.length == 1) {
			port = Integer.parseInt(args[0]);
		}
		try {
			new Server(port).startServing();
		} catch (IOException e) {
			System.err.println("Erro no servidor: " + e.getMessage());
		}
	}

	public void startServing() throws IOException {
		ServerSocket ss = new ServerSocket(port);
		System.out.println("Servidor IscoT à escuta no porto " + port);
		try {
			while (true) {
				Socket socket = ss.accept();
				new DealWithClient(socket, this).start();
			}
		} finally {
			ss.close();
		}
	}

	public synchronized int generateId() {
		return nextId++;
	}

	public synchronized void addClient(DealWithClient client) {
		clients.add(client);
		System.out.println("Clientes ligados: " + clients.size());
	}

	public synchronized void removeClient(DealWithClient client) {
		clients.remove(client);
		System.out.println("Clientes ligados: " + clients.size());
	}

	public void route(Event event, DealWithClient source) {
		Type target;
		if (event instanceof SensorEvent) {
			target = Type.DECIDER;
		} else if (event instanceof HighLevelOrderEvent) {
			target = Type.ACTUATOR;
		} else {
			return;
		}

		List<DealWithClient> recipients = new ArrayList<>();
		synchronized (this) {
			for (DealWithClient c : clients) {
				if (c != source && c.getType() == target && c.getArea() == event.getArea()) {
					recipients.add(c);
				}
			}
		}

		for (DealWithClient c : recipients) {
			try {
				c.send(event);
			} catch (IOException e) {
				System.err.println("Não foi possível enviar para #" + c.getDeviceId() + ": " + e.getMessage());
			}
		}
		System.out.println("  -> encaminhado para " + recipients.size() + " " + target + "(s) em " + event.getArea());
	}
}
