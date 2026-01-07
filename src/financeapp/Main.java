package financeapp;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Prijava().setVisible(true));
    }


    public static void pokreniFinansije(String tema) {
        JFrame prozor = new JFrame("Praćenje ličnih finansija");
        prozor.setContentPane(new FinanceTrackerForm().getGlavniPanel());
        prozor.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        prozor.setSize(700, 550);
        prozor.setLocationRelativeTo(null);

        Prijava.primijeniTemuNaProzor(prozor, tema);

        prozor.setVisible(true);
    }
}
