package gr.ihu.finops.ui;

import gr.ihu.finops.db.HibernateUtil;

import javax.swing.*;
import java.awt.*;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

public class App {
    private static final JComboBox<String> USER = new JComboBox<>(new String[]{"Maria", "Nikos"});

    public static String user() {
        return (String) USER.getSelectedItem();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::start);
    }

    private static void start() {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) { }

        JFrame f = new JFrame("FinOps Cost Console");
        JPanel top = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        top.add(new JLabel("Χρήστης:"));
        top.add(USER);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Ομάδες", new TeamsPanel());
        tabs.addTab("Budgets", new BudgetsPanel());
        tabs.addTab("Συστάσεις", new RecommendationsPanel());
        tabs.addTab("Ερωτήματα", new QueriesPanel());
        tabs.addTab("Concurrency Lab", new LabPanel());
        tabs.addTab("Log", new LogPanel());
        tabs.addChangeListener(e -> {
            Component c = tabs.getSelectedComponent();
            if (c instanceof Refreshable r) r.refresh();
        });

        f.add(top, BorderLayout.NORTH);
        f.add(tabs, BorderLayout.CENTER);
        f.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        f.addWindowListener(new WindowAdapter() {
            @Override public void windowClosed(WindowEvent e) {
                HibernateUtil.shutdown();
                System.exit(0);
            }
        });
        f.setSize(1150, 700);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }
}
