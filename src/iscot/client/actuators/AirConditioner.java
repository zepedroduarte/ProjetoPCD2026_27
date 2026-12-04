package iscot.client.actuators;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.UnknownHostException;
import javax.swing.*;

import iscot.client.gui.HistoryPanel;
import iscot.client.gui.ACIcon;
import iscot.enums.AirConditioningMode;
import iscot.client.ServerConnection;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.AreaTemperatureOrderEvent;
import iscot.events.order.AreaVentilationOrderEvent;

public class AirConditioner {

    /**
     *
     * @param server address and port
     * @param roomName: string
     * @throws IOException
     * @throws UnknownHostException
     * @throws NumberFormatException
     * @throws InterruptedException
     * @throws ClassNotFoundException
     */
    public static void main(String[] args) throws NumberFormatException, UnknownHostException, IOException, InterruptedException, ClassNotFoundException {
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

            int id = connection.register(area, Type.ACTUATOR);

            JFrame window = new JFrame("AC em "+area+" (#"+id+")");
            window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel panel=new JPanel();
            panel.setLayout(new BorderLayout());
            ACIcon ac = new ACIcon();
            panel.add(ac,BorderLayout.CENTER);

            HistoryPanel history = new HistoryPanel();
            panel.add(history,BorderLayout.SOUTH);

            window.setContentPane(panel);
            window.setLocation(600, 400);
            window.setMinimumSize(window.getSize());
            window.pack();
            window.setVisible(true);
            window.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    connection.close();
                }
            });

            try {
                while (true) {
                    Object obj = connection.receive();
                    System.out.println("Recebido: " + obj);
                    if (obj instanceof AreaTemperatureOrderEvent t) {
                        ac.setModo(t.getMode());
                        if (t.getMode() == AirConditioningMode.Desligado) {
                            history.log("AC desligado");
                        } else {
                            ac.setTemperatura(t.getTemperature());
                            history.log("AC em modo " + t.getMode() + " a " + t.getTemperature() + " °C");
                        }
                    } else if (obj instanceof AreaVentilationOrderEvent v) {
                        AirConditioningMode current = ac.getModo();
                        if (current == AirConditioningMode.Aquecimento || current == AirConditioningMode.Frio) {
                            history.log("Ventilação ignorada (AC em modo " + current + ")");
                        } else if (v.getState()) {
                            ac.setModo(AirConditioningMode.Ventilação);
                            history.log("AC em modo Ventilação");
                        } else {
                            ac.setModo(AirConditioningMode.Desligado);
                            history.log("AC desligado");
                        }
                    }
                }
            } catch (IOException e) {
                System.out.println("Ligação ao servidor terminada");
            }
        }
    }

}
