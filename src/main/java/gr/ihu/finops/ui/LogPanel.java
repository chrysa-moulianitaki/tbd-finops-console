package gr.ihu.finops.ui;

import gr.ihu.finops.db.Repo;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

class LogPanel extends JPanel implements Refreshable {
    private final JTable table = Swing.table();
    private final JComboBox<String> tableFilter = new JComboBox<>(new String[]{
            "(όλοι)", "team", "budget", "sub_account", "analysis_run", "recommendation"});
    private final JComboBox<String> userFilter = new JComboBox<>(new String[]{"(όλοι)"});
    private final JTextArea detail = new JTextArea(6, 80);
    private List<Object[]> rows = new ArrayList<>();

    LogPanel() {
        super(new BorderLayout());
        JButton refresh = new JButton("Ανανέωση");
        refresh.addActionListener(e -> refresh());
        tableFilter.addActionListener(e -> load());
        userFilter.addActionListener(e -> load());
        detail.setEditable(false);
        detail.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (e.getValueIsAdjusting() || r < 0) return;
            Object[] row = rows.get(table.convertRowIndexToModel(r));
            detail.setText("Πριν:  " + (row[6] == null ? "-" : row[6]) + "\nΜετά:  " + (row[7] == null ? "-" : row[7]));
            detail.setCaretPosition(0);
        });

        add(Swing.row(new JLabel("Πίνακας"), tableFilter, new JLabel("Χρήστης"), userFilter, refresh), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(new JScrollPane(detail), BorderLayout.SOUTH);
        refresh();
    }

    private static String filter(JComboBox<String> box) {
        Object v = box.getSelectedItem();
        return v == null || "(όλοι)".equals(v) ? null : v.toString();
    }

    private void load() {
        try {
            rows = Repo.log(filter(tableFilter), filter(userFilter));
            List<Object[]> shown = new ArrayList<>();
            for (Object[] r : rows) shown.add(new Object[]{r[0], r[1], r[2], r[3], r[4], r[5]});
            table.setModel(Swing.model(new String[]{"#", "Ώρα", "Χρήστης", "Πίνακας", "Πράξη", "Κλειδί"}, shown));
            detail.setText("");
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }

    @Override public void refresh() {
        try {
            Object current = userFilter.getSelectedItem();
            DefaultComboBoxModel<String> m = new DefaultComboBoxModel<>();
            m.addElement("(όλοι)");
            for (String u : Repo.logUsers()) m.addElement(u);
            userFilter.setModel(m);
            if (current != null) userFilter.setSelectedItem(current);
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
        load();
    }
}
