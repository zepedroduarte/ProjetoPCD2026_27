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
            ServerConnection ligacao = new ServerConnection();
            ligacao.connectToServer(args[0], Integer.parseInt(args[1]));

            Areas area;

            try {
                area = Areas.valueOf(args[2]);
            } catch (IllegalArgumentException e) {
                return;
            }

            int id = ligacao.register(area, Type.ACTUATOR);

            JFrame janela = new JFrame("Rega em "+area+" (#"+id+")");
            janela.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

            JPanel painel=new JPanel();
            painel.setLayout(new BorderLayout());
            IrrigationIcon irrigation = new IrrigationIcon();
            painel.add(irrigation,BorderLayout.CENTER);

            HistoryPanel historico = new HistoryPanel();
            painel.add(historico,BorderLayout.SOUTH);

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

            try {
                while (true) {
                    Object obj = ligacao.receive();
                    System.out.println("Recebido: " + obj);
                    if (obj instanceof AreaIrrigationOrderEvent ordem) {
                        irrigation.setAtiva(ordem.getState());
                        historico.registar(ordem.getState() ? "Rega ligada" : "Rega desligada");
                    }
                }
            } catch (IOException e) {
                System.out.println("Ligação ao servidor terminada");
            }
        }
    }

}
