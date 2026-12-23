package kz.freelance.ui;

import kz.freelance.app.AppContext;
import kz.freelance.model.Account;
import kz.freelance.model.Freelancer;
import kz.freelance.service.FreelancerService;

import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.util.List;
import java.util.Set;

/** Вкладка «Фрилансеры»: каталог исполнителей с фильтром по навыку. */
public class FreelancersPanel extends BasePanel {
    private static final String ALL_SKILLS = "Все навыки";

    private final FreelancerService freelancerService;
    private final DefaultTableModel model =
            UiTheme.tableModel("№", "Имя", "Email", "Навыки", "Ставка в час", "О себе");
    private final JTable table = UiTheme.table(model);
    private final JComboBox<String> skillBox = new JComboBox<>();
    private boolean updatingSkills;

    /** Результат фоновой загрузки: список и набор навыков. */
    private static class Catalog {
        private final List<Freelancer> freelancers;
        private final Set<String> skills;

        Catalog(List<Freelancer> freelancers, Set<String> skills) {
            this.freelancers = freelancers;
            this.skills = skills;
        }
    }

    public FreelancersPanel(AppContext context, Account user) {
        super(context, user);
        this.freelancerService = context.getFreelancerService();

        table.getColumnModel().getColumn(0).setMaxWidth(50);
        table.getColumnModel().getColumn(4).setCellRenderer(TableRenderers.money());
        skillBox.setPrototypeDisplayValue(ALL_SKILLS + "        ");
        skillBox.addItem(ALL_SKILLS);
        skillBox.addActionListener(e -> {
            if (!updatingSkills) {
                refresh();
            }
        });

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.add(UiTheme.sectionTitle("Каталог фрилансеров"));
        top.add(new JLabel("   Навык:"));
        top.add(skillBox);

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
    }

    @Override
    public void refresh() {
        Object selected = skillBox.getSelectedItem();
        String skill = ALL_SKILLS.equals(selected) ? null : (String) selected;
        runInBackground(() -> new Catalog(freelancerService.findFreelancers(skill),
                freelancerService.collectSkills()), this::showCatalog);
    }

    private void showCatalog(Catalog catalog) {
        updatingSkills = true;
        Object selected = skillBox.getSelectedItem();
        skillBox.removeAllItems();
        skillBox.addItem(ALL_SKILLS);
        for (String skill : catalog.skills) {
            skillBox.addItem(skill);
        }
        skillBox.setSelectedItem(selected);
        updatingSkills = false;

        model.setRowCount(0);
        for (Freelancer freelancer : catalog.freelancers) {
            model.addRow(new Object[]{freelancer.getId(), freelancer.getFullName(), freelancer.getEmail(),
                    freelancer.getProfile().getSkillsText(), freelancer.getProfile().getHourlyRate(),
                    freelancer.getProfile().getBio()});
        }
    }
}
