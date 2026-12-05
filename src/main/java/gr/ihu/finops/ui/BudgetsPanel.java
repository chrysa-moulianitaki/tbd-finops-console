package gr.ihu.finops.ui;

import gr.ihu.finops.db.Repo;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;

class BudgetsPanel extends JPanel implements Refreshable {
    private final JTable table = Swing.table();
    private final JComboBox<LocalDate> month = Swing.monthBox(Repo.months());
    private final JTextField amount = new JTextField(10);

    BudgetsPanel() {
        super(new BorderLayout());
        JButton set = new JButton("Ορισμός budget");
        JButton delete = new JButton("Διαγραφή budget");
        month.addActionListener(e -> refresh());
        set.addActionListener(e -> set());
        delete.addActionListener(e -> delete());
        table.getSelectionModel().addListSelectionListener(e -> {
            int r = table.getSelectedRow();
            if (!e.getValueIsAdjusting() && r >= 0) amount.setText(String.valueOf(table.getValueAt(r, 2)));
        });

        add(Swing.row(new JLabel("Μήνας"), month), BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(Swing.row(new JLabel("Ποσό (USD)"), amount, set, delete,
                new JLabel("Ο ορισμός γίνεται με την αποθηκευμένη διαδικασία sp_set_budget")), BorderLayout.SOUTH);
        refresh();
    }

    private LocalDate month() {
        return (LocalDate) month.getSelectedItem();
    }

    private void set() {
        Integer team = Swing.selectedInt(table, 0);
        if (team == null) { Swing.info(this, "Διάλεξε ομάδα."); return; }
        try {
            Repo.setBudget(App.user(), team, month(), new BigDecimal(amount.getText().trim().replace(',', '.')));
            refresh();
        } catch (NumberFormatException ex) {
            Swing.info(this, "Το ποσό πρέπει να είναι αριθμός.");
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }

    private void delete() {
        Integer team = Swing.selectedInt(table, 0);
        if (team == null) return;
        try {
            if (Repo.deleteBudget(App.user(), team, month()) == 0) Swing.info(this, "Η ομάδα δεν έχει budget για αυτόν τον μήνα.");
            refresh();
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }

    @Override public void refresh() {
        try {
            table.setModel(Swing.model(new String[]{"#", "Ομάδα", "Budget", "Πραγματικό κόστος", "Version"},
                    Repo.budgets(month())));
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }
}
