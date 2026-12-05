package gr.ihu.finops.ui;

import gr.ihu.finops.db.Repo;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;

class RecommendationsPanel extends JPanel implements Refreshable {
    private final JTable table = Swing.table();

    RecommendationsPanel() {
        super(new BorderLayout());
        JButton claim = new JButton("Ανάληψη");
        JButton approve = new JButton("Έγκριση");
        JButton reject = new JButton("Απόρριψη");
        JButton done = new JButton("Υλοποιήθηκε");
        JButton reopen = new JButton("Επαναφορά σε open");
        JButton add = new JButton("Νέα σύσταση");
        JButton delete = new JButton("Διαγραφή");

        claim.addActionListener(e -> claim());
        approve.addActionListener(e -> status("approved"));
        reject.addActionListener(e -> status("rejected"));
        done.addActionListener(e -> status("implemented"));
        reopen.addActionListener(e -> status("open"));
        add.addActionListener(e -> add());
        delete.addActionListener(e -> delete());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(Swing.row(claim, approve, reject, done, reopen, new JLabel("   "), add, delete), BorderLayout.SOUTH);
        refresh();
    }

    private Integer selected() {
        Integer id = Swing.selectedInt(table, 0);
        if (id == null) Swing.info(this, "Διάλεξε σύσταση.");
        return id;
    }

    private void claim() {
        Integer id = selected();
        if (id == null) return;
        try {
            boolean ok = Repo.claim(App.user(), id);
            if (!ok) Swing.info(this, "Τη σύσταση την έχει ήδη αναλάβει άλλος χρήστης.");
            refresh();
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }

    private void status(String status) {
        Integer id = selected();
        if (id == null) return;
        try {
            Repo.setStatus(App.user(), id, status);
            refresh();
        } catch (Exception ex) {
            Swing.error(this, ex);
            refresh();
        }
    }

    private void add() {
        try {
            List<Object[]> runs = Repo.runs();
            List<Object[]> accounts = Repo.subAccounts();
            JComboBox<String> run = new JComboBox<>(runs.stream().map(r -> r[0] + " - " + r[1]).toArray(String[]::new));
            JComboBox<String> account = new JComboBox<>(accounts.stream().map(a -> String.valueOf(a[1])).toArray(String[]::new));
            JComboBox<String> type = new JComboBox<>(new String[]{"rightsize", "idle", "commitment", "storage-tier", "other"});
            JTextField savings = new JTextField(10);
            JTextField description = new JTextField(30);
            JPanel form = new JPanel(new GridLayout(0, 2, 6, 6));
            form.add(new JLabel("Run")); form.add(run);
            form.add(new JLabel("Λογαριασμός")); form.add(account);
            form.add(new JLabel("Τύπος")); form.add(type);
            form.add(new JLabel("Εξοικονόμηση / μήνα (USD)")); form.add(savings);
            form.add(new JLabel("Περιγραφή")); form.add(description);
            if (JOptionPane.showConfirmDialog(this, form, "Νέα σύσταση", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
            Repo.addRecommendation(App.user(),
                    (Integer) runs.get(run.getSelectedIndex())[0],
                    (String) accounts.get(account.getSelectedIndex())[0],
                    (String) type.getSelectedItem(),
                    description.getText().trim(),
                    new BigDecimal(savings.getText().trim().replace(',', '.')));
            refresh();
        } catch (NumberFormatException ex) {
            Swing.info(this, "Η εξοικονόμηση πρέπει να είναι αριθμός.");
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }

    private void delete() {
        Integer id = selected();
        if (id == null) return;
        if (JOptionPane.showConfirmDialog(this, "Διαγραφή της σύστασης " + id + ";", "Επιβεβαίωση",
                JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try {
            Repo.deleteRecommendation(App.user(), id);
            refresh();
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }

    @Override public void refresh() {
        try {
            table.setModel(Swing.model(new String[]{"#", "Run", "Τύπος", "Λογαριασμός", "Υπηρεσία",
                    "Εξοικονόμηση", "Κατάσταση", "Ανέλαβε", "Version"}, Repo.recommendations()));
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }
}
