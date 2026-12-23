package kz.freelance.ui;

import kz.freelance.app.AppContext;
import kz.freelance.model.Freelancer;
import kz.freelance.model.FreelancerProfile;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Component;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

/** Вкладка «Мой профиль» — только у фрилансера. */
public class ProfilePanel extends BasePanel {
    private final Freelancer freelancer;
    private final JTextField skillsField = new JTextField(36);
    private final JTextArea bioArea = new JTextArea(5, 36);
    private final JTextField rateField = new JTextField(12);

    public ProfilePanel(AppContext context, Freelancer freelancer) {
        super(context, freelancer);
        this.freelancer = freelancer;
        bioArea.setLineWrap(true);
        bioArea.setWrapStyleWord(true);

        JButton save = UiTheme.primaryButton("Сохранить профиль");
        save.addActionListener(e -> save());

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(8, 8, 8, 8);
        c.anchor = GridBagConstraints.WEST;
        c.fill = GridBagConstraints.HORIZONTAL;
        addRow(form, c, 0, "Навыки (через запятую)", skillsField);
        addRow(form, c, 1, "О себе", new JScrollPane(bioArea));
        addRow(form, c, 2, "Ставка в час, ₸", rateField);
        c.gridx = 1;
        c.gridy = 3;
        c.fill = GridBagConstraints.NONE;
        form.add(save, c);

        JPanel top = new JPanel(new BorderLayout());
        top.add(UiTheme.sectionTitle("Мой профиль"), BorderLayout.NORTH);
        top.add(UiTheme.hint("Заказчики видят эти данные в каталоге фрилансеров"), BorderLayout.SOUTH);

        JPanel formHolder = new JPanel(new BorderLayout());
        formHolder.add(form, BorderLayout.NORTH);

        add(top, BorderLayout.NORTH);
        add(formHolder, BorderLayout.WEST);
    }

    private void addRow(JPanel form, GridBagConstraints c, int row, String label, Component field) {
        c.gridx = 0;
        c.gridy = row;
        form.add(new JLabel(label), c);
        c.gridx = 1;
        form.add(field, c);
    }

    @Override
    public void refresh() {
        FreelancerProfile profile = freelancer.getProfile();
        skillsField.setText(profile.getSkillsText());
        bioArea.setText(profile.getBio());
        rateField.setText(String.valueOf(Math.round(profile.getHourlyRate())));
    }

    private void save() {
        String skills = skillsField.getText();
        String bio = bioArea.getText();
        String rate = rateField.getText();
        runAction(() -> context.getFreelancerService().saveProfile(freelancer, skills, bio, rate), "Профиль сохранён");
    }
}
