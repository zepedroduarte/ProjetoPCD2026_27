package iscot.client.sensors;

import java.awt.BorderLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.IOException;
import javax.swing.JFrame;
import javax.swing.JPanel;

import iscot.client.gui.SensorControl;
import iscot.client.ServerConnection;
import iscot.enums.Areas;
import iscot.enums.Type;
import iscot.events.Event;
import iscot.events.sensor.GroundMoistureSensorEvent;

public class GroundMoistureSensor {

    /**
     *
     * @param server address and port
     * @param roomName: string
     * @throws IOException
     * @throws UnknownHostException
     * @throws NumberFormatException
     * @throws InterruptedException
     */
    public static void main(String[] args) throws NumberFormatException, InterruptedException, IOException, ClassNotFoundException {
        if(args.length!=3) {
            System.err.println("Invalid arguments!");
        }
        else {
            ServerConnection connection = new ServerConnection();
            connection.connectToServer(args[0], Integer.parseInt(args[1]));

            Areas area=Areas.valueOf(args[2]);

            int id = connection.register(area, Type.SENSOR);

            JFrame window = new JFrame("Humidade da Terra em "+area+" (#"+id+")");
            window.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);


            JPanel panel=new JPanel();
            panel.setLayout(new BorderLayout());
            SensorControl sensorControl= new SensorControl( "🌱", "Humidade do solo - "+area, "%",
                    0, 100, 1, 50,
                    value -> {
                        Event event = new GroundMoistureSensorEvent(area, value);
                        try {
                            connection.send(event);
                            System.out.println("Enviado: " + event);
                        } catch (IOException e) {
                            System.err.println("Erro ao enviar para o servidor: " + e.getMessage());
                        }
                    });
            panel.add(sensorControl,BorderLayout.CENTER);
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

        }
    }

}
