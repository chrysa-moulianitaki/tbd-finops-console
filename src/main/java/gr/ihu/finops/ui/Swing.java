package gr.ihu.finops.ui;

import gr.ihu.finops.db.Ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

final class Swing {
    private Swing() { }

    static DefaultTableModel model(String[] columns, List<Object[]> rows) {
        DefaultTableModel m = new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        for (Object[] row : rows) {
            Object[] out = new Object[row.length];
            for (int i = 0; i < row.length; i++) out[i] = format(row[i]);
            m.addRow(out);
        }
        return m;
    }

    static Object format(Object v) {
        if (v == null) return "";
        if (v instanceof BigDecimal b) return b.setScale(2, RoundingMode.HALF_UP).toPlainString();
        if (v instanceof Double d) return BigDecimal.valueOf(d).setScale(2, RoundingMode.HALF_UP).toPlainString();
        if (v instanceof OffsetDateTime t) return t.format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss"));
        if (v instanceof LocalDate d) return d.format(DateTimeFormatter.ofPattern("MM/yyyy"));
        return v;
    }

    static JTable table() {
        JTable t = new JTable();
        t.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        t.setAutoCreateRowSorter(true);
        t.setFillsViewportHeight(true);
        return t;
    }

    static Integer selectedInt(JTable t, int column) {
        int row = t.getSelectedRow();
        if (row < 0) return null;
        return Integer.valueOf(String.valueOf(t.getValueAt(row, column)));
    }

    static void error(Component parent, Exception e) {
        JOptionPane.showMessageDialog(parent, Ui.rootMessage(e), "Σφάλμα", JOptionPane.ERROR_MESSAGE);
    }

    static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message);
    }

    static JPanel row(Component... cs) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (Component c : cs) p.add(c);
        return p;
    }

    static JComboBox<LocalDate> monthBox(List<LocalDate> months) {
        JComboBox<LocalDate> box = new JComboBox<>(months.toArray(new LocalDate[0]));
        box.setRenderer(new DefaultListCellRenderer() {
            @Override public Component getListCellRendererComponent(JList<?> l, Object v, int i, boolean s, boolean f) {
                return super.getListCellRendererComponent(l, format(v), i, s, f);
            }
        });
        LocalDate sept = LocalDate.of(2024, 9, 1);
        if (months.contains(sept)) box.setSelectedItem(sept);
        return box;
    }
}
