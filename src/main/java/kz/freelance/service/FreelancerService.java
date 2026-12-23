package kz.freelance.service;

import kz.freelance.exception.PlatformException;
import kz.freelance.exception.ValidationException;
import kz.freelance.model.Freelancer;
import kz.freelance.repository.AccountRepository;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;

/** Каталог фрилансеров и редактирование профиля. */
public class FreelancerService {
    private final AccountRepository accountRepository;

    public FreelancerService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public List<Freelancer> findFreelancers(String skill) throws PlatformException {
        List<Freelancer> all = accountRepository.findAllFreelancers();
        if (skill == null || skill.isBlank()) {
            return all;
        }
        List<Freelancer> result = new ArrayList<>();
        for (Freelancer freelancer : all) {
            if (freelancer.getProfile().hasSkill(skill)) {
                result.add(freelancer);
            }
        }
        return result;
    }

    public Set<String> collectSkills() throws PlatformException {
        Set<String> skills = new TreeSet<>(String.CASE_INSENSITIVE_ORDER);
        for (Freelancer freelancer : accountRepository.findAllFreelancers()) {
            skills.addAll(freelancer.getProfile().getSkills());
        }
        return skills;
    }

    public void saveProfile(Freelancer freelancer, String skillsText, String bio, String rateText)
            throws PlatformException {
        double rate;
        try {
            rate = Double.parseDouble(rateText.trim().replace(" ", "").replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ValidationException("Ставка должна быть числом, например 5000");
        }
        if (rate < 0) {
            throw new ValidationException("Ставка не может быть отрицательной");
        }
        if (skillsText.isBlank()) {
            throw new ValidationException("Укажите хотя бы один навык");
        }
        freelancer.getProfile().setSkillsFromText(skillsText);
        freelancer.getProfile().setBio(bio.trim());
        freelancer.getProfile().setHourlyRate(rate);
        accountRepository.saveProfile(freelancer);
    }
}
