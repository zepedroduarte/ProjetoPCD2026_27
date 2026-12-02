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

	public static final int PORTO = 8080;

	private final int porto;
	private final List<DealWithClient> clientes = new ArrayList<>();
	private int proximoId = 1;

	public Server(int porto) {
		this.porto = porto;
	}

	public static void main(String[] args) {
		int porto = PORTO;
		if (args.length == 1) {
			porto = Integer.parseInt(args[0]);
		}
		try {
			new Server(porto).startServing();
		} catch (IOException e) {
			System.err.println("Erro no servidor: " + e.getMessage());
		}
	}

	public void startServing() throws IOException {
		ServerSocket ss = new ServerSocket(porto);
		System.out.println("Servidor IscoT à escuta no porto " + porto);
		try {
			while (true) {
				Socket socket = ss.accept();
				new DealWithClient(socket, this).start();
			}
		} finally {
			ss.close();
		}
	}

	public synchronized int gerarId() {
		return proximoId++;
	}

	public synchronized void adicionarCliente(DealWithClient cliente) {
		clientes.add(cliente);
		System.out.println("Clientes ligados: " + clientes.size());
	}

	public synchronized void removerCliente(DealWithClient cliente) {
		clientes.remove(cliente);
		System.out.println("Clientes ligados: " + clientes.size());
	}

	public void encaminhar(Event evento, DealWithClient origem) {
		Type destino;
		if (evento instanceof SensorEvent) {
			destino = Type.DECIDER;
		} else if (evento instanceof HighLevelOrderEvent) {
			destino = Type.ACTUATOR;
		} else {
			return;
		}

		List<DealWithClient> destinatarios = new ArrayList<>();
		synchronized (this) {
			for (DealWithClient c : clientes) {
				if (c != origem && c.getType() == destino && c.getArea() == evento.getArea()) {
					destinatarios.add(c);
				}
			}
		}

		for (DealWithClient c : destinatarios) {
			try {
				c.enviar(evento);
			} catch (IOException e) {
				System.err.println("Não foi possível enviar para #" + c.getDeviceId() + ": " + e.getMessage());
			}
		}
		System.out.println("  -> encaminhado para " + destinatarios.size() + " " + destino + "(s) em " + evento.getArea());
	}
}
