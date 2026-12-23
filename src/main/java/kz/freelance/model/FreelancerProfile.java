package kz.freelance.model;

import java.util.Set;
import java.util.TreeSet;

/** Профиль фрилансера: навыки, описание и ставка. Создаётся только внутри Freelancer. */
public class FreelancerProfile {
    private final Set<String> skills = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
    private String bio = "";
    private double hourlyRate;

    public Set<String> getSkills() {
        return new TreeSet<>(skills);
    }

    public void setSkillsFromText(String text) {
        skills.clear();
        for (String part : text.split(",")) {
            String skill = part.trim();
            if (!skill.isEmpty()) {
                skills.add(skill);
            }
        }
    }

    public String getSkillsText() {
        return String.join(", ", skills);
    }

    public boolean hasSkill(String skill) {
        return skills.contains(skill);
    }

    public String getBio() {
        return bio;
    }

    public void setBio(String bio) {
        this.bio = bio == null ? "" : bio;
    }

    public double getHourlyRate() {
        return hourlyRate;
    }

    public void setHourlyRate(double hourlyRate) {
        this.hourlyRate = hourlyRate;
    }
}
