package gr.ihu.finops.ui;

import gr.ihu.finops.db.ConcurrencyLab;
import gr.ihu.finops.db.Repo;

import javax.swing.*;
import java.awt.*;
import java.util.List;

class LabPanel extends JPanel implements Refreshable {
    private final JComboBox<Integer> rec = new JComboBox<>();
    private final JComboBox<ConcurrencyLab.Mode> mode = new JComboBox<>(ConcurrencyLab.Mode.values());
    private final JSpinner think = new JSpinner(new SpinnerNumberModel(3000, 0, 20000, 500));
    private final JTextArea maria = area();
    private final JTextArea nikos = area();
    private final JLabel result = new JLabel(" ");
    private final JButton run = new JButton("Εκτέλεση");

    LabPanel() {
        super(new BorderLayout());
        JButton reset = new JButton("Επαναφορά σύστασης σε open");
        run.addActionListener(e -> run());
        reset.addActionListener(e -> {
            try {
                Swing.info(this, ConcurrencyLab.reset((Integer) rec.getSelectedItem()));
            } catch (Exception ex) {
                Swing.error(this, ex);
            }
        });

        JPanel north = new JPanel(new GridLayout(0, 1));
        north.add(Swing.row(new JLabel("Σύσταση #"), rec, new JLabel("Τρόπος"), mode,
                new JLabel("Χρόνος σκέψης (ms)"), think, run, reset));
        north.add(Swing.row(new JLabel("Η Maria ξεκινά στο 0 s και ο Nikos στο 0,5 s. Και οι δύο διαβάζουν τη σύσταση, "
                + "«σκέφτονται» και προσπαθούν να την αναλάβουν.")));

        JPanel center = new JPanel(new GridLayout(1, 2, 8, 8));
        center.add(titled("Maria", maria));
        center.add(titled("Nikos", nikos));

        result.setFont(result.getFont().deriveFont(Font.BOLD, 14f));
        add(north, BorderLayout.NORTH);
        add(center, BorderLayout.CENTER);
        add(Swing.row(result), BorderLayout.SOUTH);
        refresh();
    }

    private static JTextArea area() {
        JTextArea a = new JTextArea();
        a.setEditable(false);
        a.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 13));
        return a;
    }

    private static JComponent titled(String title, JTextArea a) {
        JScrollPane p = new JScrollPane(a);
        p.setBorder(BorderFactory.createTitledBorder(title));
        return p;
    }

    private void run() {
        Integer id = (Integer) rec.getSelectedItem();
        if (id == null) return;
        ConcurrencyLab.Mode m = (ConcurrencyLab.Mode) mode.getSelectedItem();
        long ms = ((Integer) think.getValue()).longValue();
        maria.setText("");
        nikos.setText("");
        result.setText("Τρέχει...");
        run.setEnabled(false);
        new SwingWorker<String, Void>() {
            @Override protected String doInBackground() throws Exception {
                return ConcurrencyLab.run(id, m, ms, (user, msg) -> SwingUtilities.invokeLater(() ->
                        ("Maria".equals(user) ? maria : nikos).append(msg + "\n")));
            }
            @Override protected void done() {
                run.setEnabled(true);
                try {
                    result.setText(get());
                } catch (Exception ex) {
                    result.setText(" ");
                    Swing.error(LabPanel.this, ex);
                }
            }
        }.execute();
    }

    @Override public void refresh() {
        try {
            Object current = rec.getSelectedItem();
            List<Object[]> rows = Repo.recommendations();
            DefaultComboBoxModel<Integer> m = new DefaultComboBoxModel<>();
            for (Object[] r : rows) m.addElement((Integer) r[0]);
            rec.setModel(m);
            if (current != null) rec.setSelectedItem(current);
        } catch (Exception ex) {
            Swing.error(this, ex);
        }
    }
}
