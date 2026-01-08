package financeapp;

import javax.swing.*;
import javax.swing.event.TableModelEvent;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.util.List;

public class PanelTodo {

    private JPanel glavniPanel;
    private JTextField poljeRokDatum;
    private JTextField poljeRokVrijeme;
    private JTextField poljeZadatak;
    private JTable tabela;

    private final String korisnickoIme;
    private final String tema;
    private final EvidencijaTodo evidencija;

    public PanelTodo(String korisnickoIme, String tema) {
        this.korisnickoIme = korisnickoIme;
        this.tema = tema;
        this.evidencija = new EvidencijaTodo();

        napraviUI();
        ucitaj();

        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(
                    glavniPanel,
                    "Motivacija dolazi i prolazi.\nDisciplina je ono što završava zadatke.",
                    "Motivacija",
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

        JPanel forma = new JPanel(new GridLayout(3, 2, 6, 6));
        poljeRokDatum = new JTextField();
        poljeRokVrijeme = new JTextField();
        poljeZadatak = new JTextField();

        forma.add(new JLabel("Rok datum (dd.MM.yyyy)"));
        forma.add(poljeRokDatum);

        forma.add(new JLabel("Rok vrijeme (HH:mm)"));
        forma.add(poljeRokVrijeme);

        forma.add(new JLabel("Zadatak"));
        forma.add(poljeZadatak);

        JButton dodaj = new JButton("Dodaj");
        JButton edit = new JButton("Edit");
        JButton stat = new JButton("Statistika");
        JButton exportPdf = new JButton("Export PDF");
        JButton nazad = new JButton("Nazad");

        JPanel dugmad = new JPanel();
        dugmad.add(dodaj);
        dugmad.add(edit);
        dugmad.add(stat);
        dugmad.add(exportPdf);
        dugmad.add(nazad);

        tabela = new JTable();
        tabela.setRowHeight(26);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.setShowHorizontalLines(false);
        tabela.setShowVerticalLines(false);
        tabela.setFillsViewportHeight(true);

        Color bojaDatum = Color.WHITE;
        Color bojaZapis = new Color(235, 235, 235);

        tabela.setDefaultRenderer(Object.class, (table, value, isSelected, hasFocus, row, column) -> {
            DefaultTableModel m = (DefaultTableModel) table.getModel();
            String tip = (String) m.getValueAt(row, 5);

            JLabel l = new JLabel();
            l.setOpaque(true);

            if ("DATE".equals(tip)) {
                if (column == 0) {
                    l.setText(value == null ? "" : value.toString());
                    l.setFont(l.getFont().deriveFont(Font.BOLD, 14f));
                    l.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
                } else {
                    l.setText("");
                }
                l.setBackground(isSelected ? table.getSelectionBackground() : bojaDatum);
            } else {
                l.setText(value == null ? "" : value.toString());
                l.setBorder(BorderFactory.createEmptyBorder(0, 6, 0, 6));
                l.setBackground(isSelected ? table.getSelectionBackground() : bojaZapis);
            }

            return l;
        });

        JPanel formaWrapper = new JPanel(new BorderLayout());
        formaWrapper.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));
        formaWrapper.add(forma, BorderLayout.CENTER);

        glavniPanel.add(formaWrapper, BorderLayout.NORTH);
        glavniPanel.add(new JScrollPane(tabela), BorderLayout.CENTER);
        glavniPanel.add(dugmad, BorderLayout.SOUTH);

        dodaj.addActionListener(e -> {
            try {
                evidencija.dodajUnos(korisnickoIme, poljeRokDatum.getText(), poljeRokVrijeme.getText(), poljeZadatak.getText());
                ucitaj();
                ocisti();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(glavniPanel, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        edit.addActionListener(e -> {
            int r = tabela.getSelectedRow();
            if (r < 0) {
                JOptionPane.showMessageDialog(glavniPanel, "Odaberi zadatak u tabeli.");
                return;
            }

            DefaultTableModel m = (DefaultTableModel) tabela.getModel();
            String tip = (String) m.getValueAt(r, 5);
            if (!"TASK".equals(tip)) {
                JOptionPane.showMessageDialog(glavniPanel, "Odaberi konkretan zadatak (ne separator).");
                return;
            }

            String id = (String) tabela.getValueAt(r, 4);

            try {
                evidencija.azurirajUnos(korisnickoIme, id, poljeRokDatum.getText(), poljeRokVrijeme.getText(), poljeZadatak.getText(), false);
                ucitaj();
                ocisti();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(glavniPanel, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
            }
        });

        stat.addActionListener(e -> {
            String tekst = evidencija.generisiStatistikuTekst(korisnickoIme);
            JTextArea area = new JTextArea(tekst, 18, 60);
            area.setEditable(false);
            JOptionPane.showMessageDialog(glavniPanel, new JScrollPane(area), "Statistika", JOptionPane.INFORMATION_MESSAGE);
        });

        exportPdf.addActionListener(e -> {
            try {
                String tekst = evidencija.generisiStatistikuTekst(korisnickoIme);

                JFileChooser fc = new JFileChooser();
                fc.setSelectedFile(new File("todo_statistika.pdf"));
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
            if (r < 0) return;

            DefaultTableModel m = (DefaultTableModel) tabela.getModel();
            String tip = (String) m.getValueAt(r, 5);
            if (!"TASK".equals(tip)) return;

            poljeRokDatum.setText((String) tabela.getValueAt(r, 0));
            poljeRokVrijeme.setText((String) tabela.getValueAt(r, 1));
            poljeZadatak.setText((String) tabela.getValueAt(r, 2));
        });
    }

    private void ucitaj() {
        List<UnosTodo> lista = evidencija.dohvatiSveNezavrseneSortirano(korisnickoIme);

        DefaultTableModel m = new DefaultTableModel(new Object[]{"Rok datum", "Rok vrijeme", "Zadatak", "Završeno", "ID", "TIP"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                String tip = (String) getValueAt(row, 5);
                if (!"TASK".equals(tip)) return false;
                return column == 3;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 3) return Boolean.class;
                return String.class;
            }
        };

        String zadnjiDatum = null;

        for (UnosTodo u : lista) {
            String datum = u.getRokDatumUi();

            if (zadnjiDatum == null || !zadnjiDatum.equals(datum)) {
                m.addRow(new Object[]{datum, "", "", null, "", "DATE"});
                zadnjiDatum = datum;
            }

            m.addRow(new Object[]{"", u.getRokVrijemeUi(), u.getZadatak(), false, u.getId(), "TASK"});
        }

        tabela.setModel(m);

        tabela.getColumnModel().getColumn(4).setMinWidth(0);
        tabela.getColumnModel().getColumn(4).setMaxWidth(0);
        tabela.getColumnModel().getColumn(4).setWidth(0);

        tabela.getColumnModel().getColumn(5).setMinWidth(0);
        tabela.getColumnModel().getColumn(5).setMaxWidth(0);
        tabela.getColumnModel().getColumn(5).setWidth(0);

        Color bojaDatum = Color.WHITE;
        Color bojaZapis = new Color(235, 235, 235);

        tabela.getColumnModel().getColumn(3).setCellRenderer((table, value, isSelected, hasFocus, row, column) -> {
            DefaultTableModel model = (DefaultTableModel) table.getModel();
            String tip = (String) model.getValueAt(row, 5);

            if ("DATE".equals(tip)) {
                JLabel l = new JLabel("");
                l.setOpaque(true);
                l.setBackground(isSelected ? table.getSelectionBackground() : bojaDatum);
                return l;
            }

            JCheckBox cb = new JCheckBox();
            cb.setSelected(Boolean.TRUE.equals(value));
            cb.setHorizontalAlignment(SwingConstants.CENTER);
            cb.setOpaque(true);
            cb.setBackground(isSelected ? table.getSelectionBackground() : bojaZapis);
            return cb;
        });

        m.addTableModelListener(ev -> {
            if (ev.getType() != TableModelEvent.UPDATE) return;
            int row = ev.getFirstRow();
            int col = ev.getColumn();
            if (col != 3) return;

            DefaultTableModel model = (DefaultTableModel) tabela.getModel();
            String tip = (String) model.getValueAt(row, 5);
            if (!"TASK".equals(tip)) return;

            String id = (String) model.getValueAt(row, 4);
            Boolean zavrseno = (Boolean) model.getValueAt(row, 3);
            if (id == null || id.isBlank()) return;
            if (zavrseno == null) return;

            try {
                evidencija.promijeniStatus(korisnickoIme, id, zavrseno);
                ucitaj();
                ocisti();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(glavniPanel, ex.getMessage(), "Greška", JOptionPane.ERROR_MESSAGE);
                ucitaj();
                ocisti();
            }
        });

        for (int i = 0; i < tabela.getRowCount(); i++) {
            String tip = (String) tabela.getModel().getValueAt(i, 5);
            if ("DATE".equals(tip)) {
                tabela.setRowHeight(i, 32);
            } else {
                tabela.setRowHeight(i, 26);
            }
        }

        tabela.clearSelection();
    }

    private void ocisti() {
        poljeRokDatum.setText("");
        poljeRokVrijeme.setText("");
        poljeZadatak.setText("");
        tabela.clearSelection();
    }
}
