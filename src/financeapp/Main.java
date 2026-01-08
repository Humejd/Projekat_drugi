package financeapp;

import javax.swing.JFrame;
import javax.swing.SwingUtilities;

public class Main {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Prijava().setVisible(true));
    }

    public static void pokreniFinansije(String korisnickoIme, String tema) {
        JFrame prozor = new JFrame("Praćenje ličnih finansija");

        prozor.setContentPane(new FinanceTrackerForm(korisnickoIme, tema).getGlavniPanel());

        prozor.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        prozor.setSize(700, 550);
        prozor.setLocationRelativeTo(null);

        Prijava.primijeniTemuNaProzor(prozor, tema);
        prozor.setVisible(true);
    }

    public static void pokreniFinansije(String tema) {
        pokreniFinansije("", tema);
    }
}
