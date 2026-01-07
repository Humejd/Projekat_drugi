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
        setSize(720, 420);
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

        JPanel gridPanel = new JPanel(new GridLayout(2, 3, 15, 15));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        JButton btnFinance = new JButton("FinanceApp");
        JButton btnSleep = new JButton("Sleep Tracker");
        JButton btnMeal = new JButton("Meal Tracker");
        JButton btnWater = new JButton("Water Tracker");
        JButton btnProfil = new JButton("Licni podaci");
        JButton btnOdjava = new JButton("Odjava");

        Dimension velikaDugmad = new Dimension(200, 90);
        Font fontDugmad = new Font("Arial", Font.BOLD, 15);

        JButton[] svaDugmad = {btnFinance, btnSleep, btnMeal, btnWater, btnProfil, btnOdjava};
        for (JButton b : svaDugmad) {
            b.setPreferredSize(velikaDugmad);
            b.setFont(fontDugmad);
            b.setFocusPainted(false);
        }

        gridPanel.add(btnFinance);
        gridPanel.add(btnSleep);
        gridPanel.add(btnMeal);
        gridPanel.add(btnWater);
        gridPanel.add(btnProfil);
        gridPanel.add(btnOdjava);

        root.add(header, BorderLayout.NORTH);
        root.add(gridPanel, BorderLayout.CENTER);

        setContentPane(root);

        Prijava.primijeniTemuNaProzor(this, tema);

        btnFinance.addActionListener(e -> {
            dispose();
            Main.pokreniFinansije(tema);
        });

        btnProfil.addActionListener(e -> new LicniPodaci(korisnickoIme, tema).setVisible(true));

        btnSleep.addActionListener(e -> JOptionPane.showMessageDialog(this, "Sleep Tracker - Coming soon"));
        btnMeal.addActionListener(e -> JOptionPane.showMessageDialog(this, "Meal Tracker - Coming soon"));
        btnWater.addActionListener(e -> JOptionPane.showMessageDialog(this, "Water Tracker - Coming soon"));

        btnOdjava.addActionListener(e -> {
            dispose();
            new Prijava().setVisible(true);
        });
    }
}
