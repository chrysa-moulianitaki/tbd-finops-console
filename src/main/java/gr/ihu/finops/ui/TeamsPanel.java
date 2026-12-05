package gr.ihu.finops.ui;

import gr.ihu.finops.db.Repo;

import javax.swing.*;
import java.awt.*;

class TeamsPanel extends JPanel implements Refreshable {
    private final JTable table = Swing.table();
    private final JTextField name = new JTextField(16);
    private final JTextField costCenter = new JTextField(8);
    private final JTextField email = new JTextField(20);
    private Integer selectedId;

    TeamsPanel() {
        super(new BorderLayout());
        JButton nw = new JButton("Νέα");
        JButton save = new JButton("Αποθήκευση");
        JButton delete = new JButton("Διαγραφή");

        nw.addActionListener(e -> clear());
        save.addActionListener(e -> save());
        delete.addActionListener(e -> delete());
        table.getSelectionModel().addListSelectionListener(e -> {
            if (e.getValueIsAdjusting() || table.getSelectedRow() < 0) return;
            int r = table.getSelectedRow();
            selectedId = Swing.selectedInt(table, 0);
            name.setText(String.valueOf(table.getValueAt(r, 1)));
            costCenter.setText(String.valueOf(table.getValueAt(r, 2)));
            email.setText(String.valueOf(table.getValueAt(r, 3)));
        });

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(Swing.row(new JLabel("Όνομα"), name, new JLabel("Cost center"), costCenter,
                new JLabel("Email"), email, nw, save, delete), BorderLayout.SOUTH);
        refresh();
    }

    private void clear() {
        selectedId = null;
        table.clearSelection();
        name.setText("");
        costCenter.setText("");
        email.setText("");
    }

    private void save() {
        try {
            Repo.saveTeam(App.user(), selectedId, name.getText().trim(), costCenter.getText().trim(), email.getText().trim());
            refresh();
            clear();
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }

    private void delete() {
        if (selectedId == null) return;
        if (JOptionPane.showConfirmDialog(this, "Διαγραφή της ομάδας " + name.getText() + ";",
                "Επιβεβαίωση", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            Repo.deleteTeam(App.user(), selectedId);
            refresh();
            clear();
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }

    @Override public void refresh() {
        try {
            table.setModel(Swing.model(new String[]{"#", "Ομάδα", "Cost center", "Email", "Λογαριασμοί"}, Repo.teams()));
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }
}
