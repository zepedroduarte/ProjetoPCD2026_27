package iscot.client.actuators;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import java.net.UnknownHostException;
import javax.swing.*;

import iscot.client.gui.HistoryPanel;
import iscot.client.gui.IrrigationIcon;
import iscot.client.ServerConnection;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.order.AreaIrrigationOrderEvent;

public class Irrigation {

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

            JFrame window = new JFrame("Rega em "+area+" (#"+id+")");
            window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel panel=new JPanel();
            panel.setLayout(new BorderLayout());
            IrrigationIcon irrigation = new IrrigationIcon();
            panel.add(irrigation,BorderLayout.CENTER);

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
                    if (obj instanceof AreaIrrigationOrderEvent order) {
                        irrigation.setAtiva(order.getState());
                        history.log(order.getState() ? "Rega ligada" : "Rega desligada");
                    }
                }
            } catch (IOException e) {
                System.out.println("Ligação ao servidor terminada");
            }
        }
    }

}
