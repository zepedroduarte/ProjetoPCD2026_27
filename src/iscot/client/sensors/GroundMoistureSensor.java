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
            ServerConnection ligacao = new ServerConnection();
            ligacao.connectToServer(args[0], Integer.parseInt(args[1]));

            Areas area=Areas.valueOf(args[2]);

            int id = ligacao.register(area, Type.SENSOR);

            JFrame janela = new JFrame("Humidade da Terra em "+area+" (#"+id+")");
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);


            JPanel painel=new JPanel();
            painel.setLayout(new BorderLayout());
            SensorControl sensorControl= new SensorControl( "🌱", "Humidade do solo - "+area, "%",
                    0, 100, 1, 50,
                    valor -> {
                        Event evento = new GroundMoistureSensorEvent(area, valor);
                        try {
                            ligacao.send(evento);
                            System.out.println("Enviado: " + evento);
                        } catch (IOException e) {
                            System.err.println("Erro ao enviar para o servidor: " + e.getMessage());
                        }
                    });
            painel.add(sensorControl,BorderLayout.CENTER);
            janela.setContentPane(painel);
            janela.setLocation(600, 400);
            janela.setMinimumSize(janela.getSize());
            janela.pack();
            janela.setVisible(true);
            janela.addWindowListener(new WindowAdapter() {
                @Override
                public void windowClosed(WindowEvent e) {
                    ligacao.close();
                }
            });

        }
    }

}
