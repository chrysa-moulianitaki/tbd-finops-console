package gr.ihu.finops.ui;

import gr.ihu.finops.db.Queries;
import gr.ihu.finops.db.Repo;

import javax.swing.*;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

class QueriesPanel extends JPanel {
    private final JTable table = Swing.table();
    private final JLabel status = new JLabel(" ");
    private final CardLayout cards = new CardLayout();
    private final JPanel params = new JPanel(cards);
    private final List<Supplier<Queries.Result>> runners = new ArrayList<>();
    private final JComboBox<String> chooser = new JComboBox<>();

    QueriesPanel() {
        super(new BorderLayout());
        List<LocalDate> months = Repo.months();

        JComboBox<LocalDate> m1 = Swing.monthBox(months);
        JSpinner n1 = new JSpinner(new SpinnerNumberModel(10, 1, 100, 1));
        addQuery("1. Οι N ακριβότερες υπηρεσίες του μήνα",
                Swing.row(new JLabel("Μήνας"), m1, new JLabel("N"), n1),
                () -> Queries.topServices((LocalDate) m1.getSelectedItem(), (Integer) n1.getValue()));

        JComboBox<LocalDate> m2 = Swing.monthBox(months);
        addQuery("2. Budget έναντι πραγματικού κόστους ανά ομάδα",
                Swing.row(new JLabel("Μήνας"), m2),
                () -> Queries.budgetVsActual((LocalDate) m2.getSelectedItem()));

        JComboBox<LocalDate> m3 = Swing.monthBox(months);
        JTextField min3 = new JTextField("1", 6);
        List<String> regions = new ArrayList<>();
        regions.add("(όλα)");
        regions.addAll(Queries.regions());
        JComboBox<String> region3 = new JComboBox<>(regions.toArray(new String[0]));
        addQuery("3. Πόροι με κόστος πάνω από όριο",
                Swing.row(new JLabel("Μήνας"), m3, new JLabel("Ελάχιστο κόστος (USD)"), min3, new JLabel("Region"), region3),
                () -> Queries.expensiveResources((LocalDate) m3.getSelectedItem(), number(min3),
                        region3.getSelectedIndex() == 0 ? null : (String) region3.getSelectedItem()));

        JComboBox<LocalDate> m4 = Swing.monthBox(months);
        JComboBox<String> provider4 = new JComboBox<>(Queries.providers().toArray(new String[0]));
        addQuery("4. Κόστος ανά ημέρα για έναν πάροχο",
                Swing.row(new JLabel("Μήνας"), m4, new JLabel("Πάροχος"), provider4),
                () -> Queries.dailyCostByProvider((LocalDate) m4.getSelectedItem(), (String) provider4.getSelectedItem()));

        String[] all = {"open", "claimed", "approved", "rejected", "implemented"};
        List<JCheckBox> boxes = new ArrayList<>();
        JPanel p5 = Swing.row(new JLabel("Κατάσταση"));
        for (String s : all) {
            JCheckBox b = new JCheckBox(s, s.equals("open") || s.equals("claimed"));
            boxes.add(b);
            p5.add(b);
        }
        JTextField min5 = new JTextField("0", 6);
        p5.add(new JLabel("Ελάχιστη εξοικονόμηση (USD)"));
        p5.add(min5);
        addQuery("5. Συστάσεις ανά κατάσταση και εξοικονόμηση", p5, () -> {
            List<String> st = new ArrayList<>();
            for (JCheckBox b : boxes) if (b.isSelected()) st.add(b.getText());
            if (st.isEmpty()) throw new IllegalArgumentException("Διάλεξε τουλάχιστον μία κατάσταση.");
            return Queries.recommendationsBy(st, number(min5));
        });

        JComboBox<String> key6 = new JComboBox<>(new String[]{"business_unit", "environment", "application"});
        key6.setEditable(true);
        JComboBox<LocalDate> m6 = Swing.monthBox(months);
        addQuery("6. Κόστος ανά τιμή tag (συνάρτηση fn_cost_by_tag)",
                Swing.row(new JLabel("Tag"), key6, new JLabel("Μήνας"), m6),
                () -> Queries.costByTag(String.valueOf(key6.getSelectedItem()).trim(), (LocalDate) m6.getSelectedItem()));

        JButton run = new JButton("Εκτέλεση");
        run.addActionListener(e -> run());
        chooser.addActionListener(e -> cards.show(params, String.valueOf(chooser.getSelectedIndex())));

        JPanel north = new JPanel(new BorderLayout());
        north.add(Swing.row(new JLabel("Ερώτημα"), chooser, run), BorderLayout.NORTH);
        north.add(params, BorderLayout.CENTER);
        add(north, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(status, BorderLayout.SOUTH);
    }

    private void addQuery(String title, JPanel panel, Supplier<Queries.Result> runner) {
        params.add(panel, String.valueOf(runners.size()));
        runners.add(runner);
        chooser.addItem(title);
    }

    private static BigDecimal number(JTextField f) {
        try {
            return new BigDecimal(f.getText().trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Το πεδίο πρέπει να είναι αριθμός.");
        }
    }

    private void run() {
        long t0 = System.currentTimeMillis();
        try {
            Queries.Result r = runners.get(chooser.getSelectedIndex()).get();
            table.setModel(Swing.model(r.columns(), r.rows()));
            status.setText(r.rows().size() + " γραμμές, " + (System.currentTimeMillis() - t0) + " ms");
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }
}
