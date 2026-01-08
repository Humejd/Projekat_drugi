package financeapp;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class PanelVode {

    private JPanel glavniPanel;
    private JTextField poljeDatum;
    private JTextField poljeLitri;
    private JTable tabela;

    private final String korisnickoIme;
    private final String tema;
    private final EvidencijaVode evidencija;

    private static final int CILJ_ML = 2000;

    public PanelVode(String korisnickoIme, String tema) {
        this.korisnickoIme = korisnickoIme;
        this.tema = tema;
        this.evidencija = new EvidencijaVode();
        napraviUI();
        povezi();
        ucitaj();
        SwingUtilities.invokeLater(() -> {
            String poruka = evidencija.generisiNotifikacijuTekst(korisnickoIme);
            if (poruka != null) {
                JOptionPane.showMessageDialog(
                        glavniPanel,
                        poruka,
                        "Water Tracker",
                        JOptionPane.INFORMATION_MESSAGE
                );
            }
        });

    }

    public JPanel getGlavniPanel() {
        return glavniPanel;
    }

    private void napraviUI() {
        glavniPanel = new JPanel(new BorderLayout(12, 12));
        glavniPanel.setBorder(new EmptyBorder(14, 14, 14, 14));

        JPanel header = new JPanel(new BorderLayout());
        JLabel naslov = new JLabel("Water Tracker");
        naslov.setFont(new Font("Arial", Font.BOLD, 22));

        JLabel info = new JLabel("Korisnik: " + korisnickoIme + " | Tema: " + tema);
        info.setFont(new Font("Arial", Font.PLAIN, 13));

        header.add(naslov, BorderLayout.NORTH);
        header.add(info, BorderLayout.SOUTH);

        JPanel karticaUnos = new JPanel(new GridBagLayout());
        karticaUnos.setBorder(new CompoundBorder(
                new LineBorder(new Color(80, 80, 80), 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblDatum = new JLabel("Datum (dd.MM.yyyy)");
        lblDatum.setFont(new Font("Arial", Font.PLAIN, 13));
        poljeDatum = new JTextField();
        poljeDatum.setFont(new Font("Arial", Font.PLAIN, 13));
        poljeDatum.setPreferredSize(new Dimension(200, 30));

        JLabel lblLitri = new JLabel("Voda (L)");
        lblLitri.setFont(new Font("Arial", Font.PLAIN, 13));
        poljeLitri = new JTextField();
        poljeLitri.setFont(new Font("Arial", Font.PLAIN, 13));
        poljeLitri.setPreferredSize(new Dimension(200, 30));

        c.gridx = 0; c.gridy = 0; c.weightx = 0;
        karticaUnos.add(lblDatum, c);

        c.gridx = 1; c.gridy = 0; c.weightx = 1;
        karticaUnos.add(poljeDatum, c);

        c.gridx = 0; c.gridy = 1; c.weightx = 0;
        karticaUnos.add(lblLitri, c);

        c.gridx = 1; c.gridy = 1; c.weightx = 1;
        karticaUnos.add(poljeLitri, c);

        tabela = new JTable();
        tabela.setRowHeight(28);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setFont(new Font("Arial", Font.PLAIN, 13));
        tabela.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        tabela.setFillsViewportHeight(true);

        JScrollPane sp = new JScrollPane(tabela);
        sp.setBorder(new CompoundBorder(
                new LineBorder(new Color(80, 80, 80), 1, true),
                new EmptyBorder(6, 6, 6, 6)
        ));

        JButton dodaj = napraviDugme("Dodaj");
        JButton edit = napraviDugme("Edit");
        JButton stat = napraviDugme("Statistika");
        JButton exportPdf = napraviDugme("Export PDF");
        JButton nazad = napraviDugme("Nazad");

        JPanel lijevo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        lijevo.add(dodaj);
        lijevo.add(edit);
        lijevo.add(stat);
        lijevo.add(exportPdf);

        JPanel desno = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        desno.add(nazad);

        JPanel footer = new JPanel(new BorderLayout());
        footer.add(lijevo, BorderLayout.WEST);
        footer.add(desno, BorderLayout.EAST);

        JPanel top = new JPanel(new BorderLayout(12, 12));
        top.add(header, BorderLayout.NORTH);
        top.add(karticaUnos, BorderLayout.CENTER);

        glavniPanel.add(top, BorderLayout.NORTH);
        glavniPanel.add(sp, BorderLayout.CENTER);
        glavniPanel.add(footer, BorderLayout.SOUTH);

        dodaj.addActionListener(e -> {
            try {
                int ml = evidencija.litriUMililitre(parseLitri(poljeLitri.getText()));
                evidencija.dodajUnos(korisnickoIme, poljeDatum.getText(), ml);
                ucitaj();
                ocisti();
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

            String id = (String) tabela.getValueAt(r, 2);

            try {
                int ml = evidencija.litriUMililitre(parseLitri(poljeLitri.getText()));
                evidencija.azurirajUnos(korisnickoIme, id, poljeDatum.getText(), ml);
                ucitaj();
                ocisti();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(glavniPanel, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        stat.addActionListener(e -> {
            String tekst = evidencija.generisiStatistikuTekst(korisnickoIme);
            JTextArea area = new JTextArea(tekst, 18, 65);
            area.setEditable(false);
            area.setFont(new Font("Monospaced", Font.PLAIN, 12));
            JOptionPane.showMessageDialog(glavniPanel, new JScrollPane(area), "Statistika", JOptionPane.INFORMATION_MESSAGE);
        });

        exportPdf.addActionListener(e -> {
            try {
                String tekst = evidencija.generisiStatistikuTekst(korisnickoIme);

                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File("water_statistika.pdf"));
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

    private JButton napraviDugme(String tekst) {
        JButton b = new JButton(tekst);
        b.setFont(new Font("Arial", Font.BOLD, 13));
        b.setPreferredSize(new Dimension(125, 32));
        b.setFocusPainted(false);
        return b;
    }

    private void povezi() {
        tabela.getSelectionModel().addListSelectionListener(e -> {
            int r = tabela.getSelectedRow();
            if (r >= 0) {
                poljeDatum.setText((String) tabela.getValueAt(r, 0));
                poljeLitri.setText((String) tabela.getValueAt(r, 1));
            }
        });
    }

    private void ucitaj() {
        List<UnosVode> lista = evidencija.dohvatiSve(korisnickoIme);

        DefaultTableModel m = new DefaultTableModel(new Object[]{"Datum", "Litri", "ID"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        for (UnosVode u : lista) {
            String litri = String.format("%.2f", u.getMililitri() / 1000.0);
            m.addRow(new Object[]{u.getDatumUi(), litri, u.getId()});
        }

        tabela.setModel(m);

        tabela.getColumnModel().getColumn(0).setPreferredWidth(160);
        tabela.getColumnModel().getColumn(1).setPreferredWidth(120);

        DefaultTableCellRenderer centar = new DefaultTableCellRenderer();
        centar.setHorizontalAlignment(SwingConstants.CENTER);
        tabela.getColumnModel().getColumn(1).setCellRenderer(centar);

        tabela.getColumnModel().getColumn(2).setMinWidth(0);
        tabela.getColumnModel().getColumn(2).setMaxWidth(0);
        tabela.getColumnModel().getColumn(2).setWidth(0);

        tabela.clearSelection();
    }

    private void ocisti() {
        poljeDatum.setText("");
        poljeLitri.setText("");
        tabela.clearSelection();
    }

    private double parseLitri(String s) {
        String t = s == null ? "" : s.trim();
        if (t.isEmpty()) throw new IllegalArgumentException("Unesi litre (npr. 2 ili 2.5)");
        t = t.replace(',', '.');
        double v = Double.parseDouble(t);
        if (v <= 0) throw new IllegalArgumentException("Unesi litre veće od 0");
        return v;
    }
}
