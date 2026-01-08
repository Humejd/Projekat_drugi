package financeapp;

import javax.swing.*;
import java.awt.*;

public class GlavniMeni extends JFrame {

    private final String korisnickoIme;
    private final String tema;

    public GlavniMeni(String korisnickoIme, String tema) {
        this.korisnickoIme = korisnickoIme;
        this.tema = tema;

        setTitle("Glavni meni - " + korisnickoIme);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 420);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new BorderLayout(12, 12));
        root.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel header = new JPanel(new BorderLayout());
        JLabel naslov = new JLabel("Life Management System", SwingConstants.CENTER);
        naslov.setFont(new Font("Arial", Font.BOLD, 24));

        JLabel info = new JLabel("Korisnik: " + korisnickoIme + " | Tema: " + tema, SwingConstants.CENTER);
        info.setFont(new Font("Arial", Font.PLAIN, 14));

        header.add(naslov, BorderLayout.NORTH);
        header.add(info, BorderLayout.SOUTH);

        JPanel gridPanel = new JPanel(new GridLayout(2, 4, 15, 15));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnProfil = new JButton("Licni podaci");
        JButton btnFinance = new JButton("FinanceApp");
        JButton btnSleep = new JButton("Sleep Tracker");
        JButton btnMeal = new JButton("Meal Tracker");
        JButton btnWater = new JButton("Water Tracker");
        JButton btnTodo = new JButton("To-Do Tracker");
        JButton btnWorkout = new JButton("Workout Tracker");
        JButton btnOdjava = new JButton("Odjava");

        Dimension velikaDugmad = new Dimension(200, 90);
        Font fontDugmad = new Font("Arial", Font.BOLD, 15);

        JButton[] svaDugmad = {btnProfil, btnFinance, btnSleep, btnMeal, btnWater, btnTodo, btnWorkout, btnOdjava};
        for (JButton b : svaDugmad) {
            b.setPreferredSize(velikaDugmad);
            b.setFont(fontDugmad);
            b.setFocusPainted(false);
        }

        gridPanel.add(btnProfil);
        gridPanel.add(btnFinance);
        gridPanel.add(btnSleep);
        gridPanel.add(btnMeal);

        gridPanel.add(btnWater);
        gridPanel.add(btnTodo);
        gridPanel.add(btnWorkout);
        gridPanel.add(btnOdjava);

        root.add(header, BorderLayout.NORTH);
        root.add(gridPanel, BorderLayout.CENTER);

        setContentPane(root);

        Prijava.primijeniTemuNaProzor(this, tema);

        btnFinance.addActionListener(e -> {
            dispose();
            Main.pokreniFinansije(korisnickoIme, tema);
        });

        btnProfil.addActionListener(e -> new LicniPodaci(korisnickoIme, tema).setVisible(true));

        btnSleep.addActionListener(e -> {
            JFrame f = new JFrame("Sleep Tracker - " + korisnickoIme);
            PanelSpavanja panel = new PanelSpavanja(korisnickoIme, tema);

            f.setContentPane(panel.getGlavniPanel());
            f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            f.pack();
            f.setSize(900, 520);
            f.setLocationRelativeTo(null);
            Prijava.primijeniTemuNaProzor(f, tema);

            f.setVisible(true);
            dispose();
        });

        btnWater.addActionListener(e -> {
            JFrame f = new JFrame("Water Tracker - " + korisnickoIme);
            PanelVode panel = new PanelVode(korisnickoIme, tema);

            f.setContentPane(panel.getGlavniPanel());
            f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            f.pack();
            f.setSize(820, 520);
            f.setLocationRelativeTo(null);
            Prijava.primijeniTemuNaProzor(f, tema);

            f.setVisible(true);
            dispose();
        });

        btnTodo.addActionListener(e -> {
            JFrame f = new JFrame("To-Do Tracker - " + korisnickoIme);
            PanelTodo panel = new PanelTodo(korisnickoIme, tema);

            f.setContentPane(panel.getGlavniPanel());
            f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            f.pack();
            f.setSize(950, 520);
            f.setLocationRelativeTo(null);
            Prijava.primijeniTemuNaProzor(f, tema);

            f.setVisible(true);
            dispose();
        });

        btnMeal.addActionListener(e -> {
            JFrame f = new JFrame("Meal Tracker - " + korisnickoIme);
            PanelObroka panel = new PanelObroka(korisnickoIme, tema);

            f.setContentPane(panel.getGlavniPanel());
            f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
            f.pack();
            f.setSize(900, 520);
            f.setLocationRelativeTo(null);
            Prijava.primijeniTemuNaProzor(f, tema);

            f.setVisible(true);
            dispose();
        });

        btnWorkout.addActionListener(e ->
                JOptionPane.showMessageDialog(this, "Workout Tracker - Coming soon")
        );

        btnOdjava.addActionListener(e -> {
            dispose();
            new Prijava().setVisible(true);
        });
    }
}
