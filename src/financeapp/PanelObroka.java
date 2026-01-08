package financeapp;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class PanelObroka {

    private JPanel glavniPanel;
    private JComboBox<String> cmbDan;
    private JTextField poljeJelo;
    private JTable tabela;

    private final String korisnickoIme;
    private final String tema;
    private final EvidencijaObroka evidencija;

    public PanelObroka(String korisnickoIme, String tema) {
        this.korisnickoIme = korisnickoIme;
        this.tema = tema;
        this.evidencija = new EvidencijaObroka();
        napraviUI();
        ucitaj();
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(
                    glavniPanel,
                    "Kada znaš šta jedeš,\nlakše je ostati dosljedan.",
                    "Meal Tracker",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });

    }

    public JPanel getGlavniPanel() {
        return glavniPanel;
    }

    private void napraviUI() {
        glavniPanel = new JPanel(new BorderLayout(10, 10));
        glavniPanel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        JPanel forma = new JPanel(new GridLayout(2, 2, 6, 6));

        cmbDan = new JComboBox<>(new String[]{
                "Ponedjeljak", "Utorak", "Srijeda", "Četvrtak", "Petak", "Subota", "Nedjelja"
        });
        poljeJelo = new JTextField();

        forma.add(new JLabel("Dan"));
        forma.add(cmbDan);

        forma.add(new JLabel("Jelo"));
        forma.add(poljeJelo);

        JButton dodaj = new JButton("Dodaj");
        JButton edit = new JButton("Edit");
        JButton brisanje = new JButton("Brisanje");
        JButton stat = new JButton("Statistika");
        JButton exportPdf = new JButton("Export PDF");
        JButton nazad = new JButton("Nazad");

        JPanel dugmad = new JPanel();
        dugmad.add(dodaj);
        dugmad.add(edit);
        dugmad.add(brisanje);
        dugmad.add(stat);
        dugmad.add(exportPdf);
        dugmad.add(nazad);

        tabela = new JTable();
        tabela.setRowHeight(26);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel formaWrapper = new JPanel(new BorderLayout());
        formaWrapper.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        formaWrapper.add(forma, BorderLayout.CENTER);

        glavniPanel.add(formaWrapper, BorderLayout.NORTH);
        glavniPanel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        glavniPanel.add(dugmad, BorderLayout.SOUTH);

        dodaj.addActionListener(e -> {
            try {
                evidencija.dodajUnos(korisnickoIme, (String) cmbDan.getSelectedItem(), poljeJelo.getText());
                ucitaj();
                ocisti();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(glavniPanel, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        edit.addActionListener(e -> {
            int r = tabela.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(glavniPanel, "Odaberi zapis u tabeli.");
                return;
            }

            String id = (String) tabela.getValueAt(r, 2);

            try {
                evidencija.azurirajUnos(korisnickoIme, id, (String) cmbDan.getSelectedItem(), poljeJelo.getText());
                ucitaj();
                ocisti();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(glavniPanel, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });
        brisanje.addActionListener(e -> {
            int r = tabela.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(glavniPanel, "Odaberi zapis u tabeli.");
                return;
            }

            String id = (String) tabela.getValueAt(r, 2);

            Object[] opcije = {"Da", "Ne"};
            int odgovor = JOptionPane.showOptionDialog(
                    glavniPanel,
                    "Jeste li sigurni da želite izbrisati ovaj unos?",
                    "Potvrda brisanja",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE,
                    null,
                    opcije,
                    opcije[0]
            );

            if (odgovor == 0) {
                try {
                    evidencija.obrisiUnos(korisnickoIme, id);
                    ucitaj();
                    ocisti();
                    JOptionPane.showMessageDialog(glavniPanel, "Obrisano!");
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(glavniPanel, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                }
            }
        });

        stat.addActionListener(e -> {
            String tekst = evidencija.generisiStatistikuTekst(korisnickoIme);
            JTextArea area = new JTextArea(tekst, 16, 55);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JOptionPane.showMessageDialog(glavniPanel, new JScrollPane(area), "Statistika", JOptionPane.INFORMATION_MESSAGE);
        });

        exportPdf.addActionListener(e -> {
            try {
                String tekst = evidencija.generisiStatistikuTekst(korisnickoIme);

                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File("obroci_statistika.pdf"));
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

        tabela.getSelectionModel().addListSelectionListener(e -> {
            int r = tabela.getSelectedRow();
            if (r >= 0) {
                String dan = (String) tabela.getValueAt(r, 0);
                String jelo = (String) tabela.getValueAt(r, 1);

                cmbDan.setSelectedItem(dan);
                poljeJelo.setText(jelo);
            }
        });
    }

    private void ucitaj() {
        List<UnosObroka> lista = evidencija.dohvatiSve(korisnickoIme);

        DefaultTableModel m = new DefaultTableModel(new Object[]{"Dan", "Jelo", "ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (UnosObroka u : lista) {
            m.addRow(new Object[]{u.getDan(), u.getJelo(), u.getId()});
        }

        tabela.setModel(m);

        tabela.getColumnModel().getColumn(2).setMinWidth(0);
        tabela.getColumnModel().getColumn(2).setMaxWidth(0);
        tabela.getColumnModel().getColumn(2).setWidth(0);

        tabela.clearSelection();
    }

    private void ocisti() {
        poljeJelo.setText("");
        tabela.clearSelection();
    }
}
