package kz.freelance.ui;

import kz.freelance.app.AppContext;
import kz.freelance.model.Account;
import kz.freelance.model.Freelancer;
import kz.freelance.thread.StatusMonitor;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

/** Главное окно: шапка, вкладки и строка состояния, которую обновляет фоновый поток. */
public class MainFrame extends JFrame {
    private final AppContext context;
    private final Account user;
    private final JTabbedPane tabs = new JTabbedPane();
    private final JLabel statusLabel = new JLabel("Загрузка показателей…");
    private StatusMonitor monitor;
    private Thread monitorThread;

    public MainFrame(AppContext context, Account user) {
        super("Freelance Platform — " + user.getFullName());
        this.context = context;
        this.user = user;

        tabs.addTab("Заказы", new OrdersPanel(context, user));
        tabs.addTab("Отклики", new ApplicationsPanel(context, user));
        tabs.addTab("Фрилансеры", new FreelancersPanel(context, user));
        if (user instanceof Freelancer) {
            tabs.addTab("Мой профиль", new ProfilePanel(context, (Freelancer) user));
        }
        tabs.setFont(UiTheme.TEXT_FONT.deriveFont(14f));
        tabs.addChangeListener(e -> refreshSelectedTab());

        statusLabel.setBorder(BorderFactory.createEmptyBorder(6, 14, 6, 14));
        statusLabel.setForeground(UiTheme.MUTED);

        add(createHeader(), BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                stopMonitor();
            }
        });
        setSize(1100, 660);
        setMinimumSize(new Dimension(900, 560));
        setLocationRelativeTo(null);

        refreshSelectedTab();
        startMonitor();
    }

    private JPanel createHeader() {
        JLabel brand = new JLabel("FREELANCE PLATFORM");
        brand.setFont(UiTheme.TITLE_FONT);
        brand.setForeground(Color.WHITE);

        JLabel who = new JLabel(user.getFullName() + "  •  " + user.getRole().getTitle());
        who.setForeground(UiTheme.PRIMARY_LIGHT);
        JButton logout = UiTheme.secondaryButton("Выйти");
        logout.addActionListener(e -> logout());

        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        right.setOpaque(false);
        right.add(who);
        right.add(logout);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        header.add(brand, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);
        return header;
    }

    private void refreshSelectedTab() {
        Refreshable tab = (Refreshable) tabs.getSelectedComponent();
        tab.refresh();
    }

    private void startMonitor() {
        monitor = new StatusMonitor(context.getOrderService(), context.getApplicationService(),
                user, statusLabel::setText);
        monitorThread = new Thread(monitor, "status-monitor");
        monitorThread.setDaemon(true);
        monitorThread.start();
    }

    private void stopMonitor() {
        monitor.stop();
        monitorThread.interrupt();
    }

    private void logout() {
        stopMonitor();
        dispose();
        new LoginFrame(context).setVisible(true);
    }
}
