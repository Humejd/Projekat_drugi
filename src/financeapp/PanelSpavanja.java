package financeapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class PanelSpavanja {

    private JPanel glavniPanel;
    private JTextField poljeDatum;
    private JTextField poljeZaspao;
    private JTextField poljeUstao;
    private JTable tabela;

    private final String korisnickoIme;
    private final String tema;
    private final EvidencijaSpavanja evidencija;
    private String odabraniId;

    private boolean notifikacijaPrikazana = false;

    public PanelSpavanja(String korisnickoIme, String tema) {
        this.korisnickoIme = korisnickoIme;
        this.tema = tema;
        this.evidencija = new EvidencijaSpavanja();
        napraviUI();
        povezi();
        ucitaj();
        prikaziNotifikacijuPriUlasku();
    }

    public JPanel getGlavniPanel() {
        return glavniPanel;
    }

    private void napraviUI() {
        glavniPanel = new JPanel(new BorderLayout(10, 10));
        glavniPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JPanel forma = new JPanel(new GridLayout(3, 2, 5, 5));

        poljeDatum = new JTextField();
        poljeZaspao = new JTextField();
        poljeUstao = new JTextField();

        forma.add(new JLabel("Datum (dd.MM.yyyy)"));
        forma.add(poljeDatum);
        forma.add(new JLabel("Zaspao (HH:mm)"));
        forma.add(poljeZaspao);
        forma.add(new JLabel("Ustao (HH:mm)"));
        forma.add(poljeUstao);

        JButton dodaj = new JButton("Dodaj");
        JButton edit = new JButton("Edit");
        JButton stat = new JButton("Statistika");
        JButton exportPdf = new JButton("Export PDF");
        JButton nazad = new JButton("Nazad");

        JPanel dugmad = new JPanel();
        dugmad.add(dodaj);
        dugmad.add(edit);
        dugbadAdd(dugmad, stat, exportPdf, nazad);

        tabela = new JTable();
        JPanel formaWrapper = new JPanel(new BorderLayout());
        formaWrapper.setBorder(BorderFactory.createEmptyBorder(15, 0, 10, 0));
        formaWrapper.add(forma, BorderLayout.CENTER);

        glavniPanel.add(formaWrapper, BorderLayout.NORTH);
        glavniPanel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        glavniPanel.add(dugmad, BorderLayout.SOUTH);

        dodaj.addActionListener(e -> {
            try {
                evidencija.dodajUnos(korisnickoIme, poljeDatum.getText(), poljeZaspao.getText(), poljeUstao.getText());
                ucitaj();
                ocistiPolja();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(glavniPanel, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        edit.addActionListener(e -> {
            int r = tabela.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(glavniPanel, "Odaberi unos u tabeli.");
                return;
            }

            String id = (String) tabela.getValueAt(r, 4);

            try {
                evidencija.azurirajUnos(korisnickoIme, id, poljeDatum.getText(), poljeZaspao.getText(), poljeUstao.getText());
                ucitaj();
                ocistiPolja();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(glavniPanel, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        stat.addActionListener(e -> {
            String tekst = evidencija.generisiStatistikuTekst(korisnickoIme);
            JTextArea area = new JTextArea(tekst, 18, 60);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JOptionPane.showMessageDialog(glavniPanel, new JScrollPane(area), "Statistika", JOptionPane.INFORMATION_MESSAGE);
        });

        exportPdf.addActionListener(e -> {
            try {
                String tekst = evidencija.generisiStatistikuTekst(korisnickoIme);

                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File("sleep_statistika.pdf"));
                if (fc.showSaveDialog(glavniPanel) != JFileChooser.APPROVE_OPTION) return;

                File fajl = fc.getSelectedFile();
                if (!fajl.getName().toLowerCase().endsWith(".pdf")) {
                    fajl = new File(fajl.getParentFile(), fajl.getName() + ".pdf");
                }

                ExportPdf.snimiTekstUPdf(tekst, fajl);
                JOptionPane.showMessageDialog(glavniPanel, "Export završen");
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(glavniPanel, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        nazad.addActionListener(e -> {
            Window w = SwingUtilities.getWindowAncestor(glavniPanel);
            if (w != null) w.dispose();
            new GlavniMeni(korisnickoIme, tema).setVisible(true);
        });
    }

    private void dugbadAdd(JPanel dugmad, JButton stat, JButton exportPdf, JButton nazad) {
        dugmad.add(stat);
        dugmad.add(exportPdf);
        dugmad.add(nazad);
    }

    private void povezi() {
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int r = tabela.getSelectedRow();
            if (r >= 0) {
                odabraniId = (String) tabela.getValueAt(r, 4);
                poljeDatum.setText((String) tabela.getValueAt(r, 0));
                poljeZaspao.setText((String) tabela.getValueAt(r, 1));
                poljeUstao.setText((String) tabela.getValueAt(r, 2));
            }
        });
    }

    private void ucitaj() {
        List<UnosSpavanja> lista = evidencija.dohvatiSve(korisnickoIme);
        DefaultTableModel m = new DefaultTableModel(new Object[]{"Datum", "Zaspao", "Ustao", "Trajanje", "ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (UnosSpavanja u : lista) {
            m.addRow(new Object[]{u.getDatumUi(), u.getZaspao(), u.getUstao(), u.getTrajanjeTekst(), u.getId()});
        }

        tabela.setModel(m);
        tabela.getColumnModel().getColumn(4).setMinWidth(0);
        tabela.getColumnModel().getColumn(4).setMaxWidth(0);
        tabela.getColumnModel().getColumn(4).setWidth(0);

        odabraniId = null;
    }

    private void ocistiPolja() {
        poljeDatum.setText("");
        poljeZaspao.setText("");
        poljeUstao.setText("");
        tabela.clearSelection();
        odabraniId = null;
    }

    private void prikaziNotifikacijuPriUlasku() {
        if (notifikacijaPrikazana) return;

        String poruka = evidencija.generisiNotifikacijuTekst(korisnickoIme);
        if (poruka == null) return;

        notifikacijaPrikazana = true;

        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(glavniPanel, poruka, "Sleep Tracker", JOptionPane.INFORMATION_MESSAGE);
        });
    }
}
