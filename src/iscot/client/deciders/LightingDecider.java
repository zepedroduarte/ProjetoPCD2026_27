package iscot.client.deciders;

import java.io.IOException;
import java.net.UnknownHostException;

import iscot.client.ServerConnection;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.AreaLightingOrderEvent;
import iscot.events.sensor.LightSensorEvent;

public class LightingDecider {

	/**
	 *
	 * @param server address and port
	 * @param roomName: string
	 * @throws IOException
	 * @throws UnknownHostException
	 * @throws NumberFormatException
	 * @throws ClassNotFoundException
	 */
	public static void main(String[] args) throws NumberFormatException, UnknownHostException, IOException, ClassNotFoundException {
		if(args.length!=3) {
			System.err.println("Invalid arguments!");
		}
		else {
			ServerConnection connection = new ServerConnection();
			connection.connectToServer(args[0], Integer.parseInt(args[1]));

			Areas area;

			try {
				area = Areas.valueOf(args[2]);
			} catch (IllegalArgumentException e) {
				return;
			}

			int id = connection.register(area, Type.DECIDER);
			System.out.println("Decisor de iluminação em " + area + " (#" + id + ")");

			Boolean lastDecision = null;
			try {
				while (true) {
					Object obj = connection.receive();
					if (obj instanceof LightSensorEvent reading) {
						boolean turnOn = reading.getLight() < 500;
						System.out.println("Recebido: " + reading + " -> luzes " + (turnOn ? "acesas" : "apagadas"));

						if (lastDecision == null || lastDecision != turnOn) {
							AreaLightingOrderEvent order = new AreaLightingOrderEvent(area, turnOn);
							connection.send(order);
							System.out.println("Enviado: " + order);
							lastDecision = turnOn;
						}
					}
				}
			} catch (IOException e) {
				System.out.println("Ligação ao servidor terminada");
			}
		}
	}
}
