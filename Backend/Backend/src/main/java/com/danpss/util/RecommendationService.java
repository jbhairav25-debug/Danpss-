package com.danpss.util;

import com.danpss.dao.JobDAO;
import com.danpss.dao.InternshipDAO;
import com.danpss.model.Job;
import com.danpss.model.Internship;
import com.danpss.model.Student;

import java.time.LocalDate;
import java.util.*;
import java.util.logging.Logger;
import java.util.stream.Collectors;

/**
 * RecommendationService — rule-based matching engine (Session 6).
 *
 * Scoring rules for JOBS (max 100 pts):
 *   +40  ── skill overlap  (proportional to matched / required skills)
 *   +20  ── CGPA meets minimum threshold
 *   +20  ── graduation year in eligible range
 *   +20  ── department in eligible list
 *
 * Internships use the same rules (graduation year replaced by eligibleYears list).
 * Jobs scoring >= MIN_SCORE_THRESHOLD are included in recommendations.
 */
public class RecommendationService {

    private static final Logger LOG = Logger.getLogger(RecommendationService.class.getName());

    /** Minimum score to be surfaced as a recommendation. */
    public static final int MIN_SCORE_THRESHOLD = 30;

    private final JobDAO         jobDAO         = new JobDAO();
    private final InternshipDAO  internshipDAO  = new InternshipDAO();

    // ── PUBLIC API ────────────────────────────────────────────────────────

    /**
     * Return active jobs scored and sorted for the given student.
     * Only jobs with score >= MIN_SCORE_THRESHOLD are returned.
     */
    public List<Job> getRecommendedJobs(Student student) {
        List<Job> active = jobDAO.findAllActive();
        Set<String> studentSkills = normaliseSkills(student.getSkills());

        for (Job job : active) {
            int score = scoreJob(student, studentSkills, job);
            job.setMatchScore(score);
        }

        return active.stream()
                .filter(j -> j.getMatchScore() >= MIN_SCORE_THRESHOLD)
                .sorted(Comparator.comparingInt(Job::getMatchScore).reversed())
                .collect(Collectors.toList());
    }

    /**
     * Return active internships scored and sorted for the given student.
     */
    public List<Internship> getRecommendedInternships(Student student) {
        List<Internship> active = internshipDAO.findAllActive();
        Set<String> studentSkills = normaliseSkills(student.getSkills());

        for (Internship intern : active) {
            int score = scoreInternship(student, studentSkills, intern);
            intern.setMatchScore(score);
        }

        return active.stream()
                .filter(i -> i.getMatchScore() >= MIN_SCORE_THRESHOLD)
                .sorted(Comparator.comparingInt(Internship::getMatchScore).reversed())
                .collect(Collectors.toList());
    }

    // ── SCORING ────────────────────────────────────────────────────────────

    /**
     * Score a job against a student profile (0–100).
     */
    private int scoreJob(Student student, Set<String> studentSkills, Job job) {
        int score = 0;

        // ── 1. Skill Match (max 40 pts) ──────────────────────────────────
        String[] requiredSkills = job.getRequiredSkillsArray();
        if (requiredSkills.length > 0) {
            long matched = Arrays.stream(requiredSkills)
                    .filter(sk -> studentSkills.contains(sk))
                    .count();
            score += (int) Math.round((double) matched / requiredSkills.length * 40);
        } else {
            // No skills specified → neutral bonus
            score += 20;
        }

        // ── 2. CGPA (max 20 pts) ─────────────────────────────────────────
        if (student.getCgpa() >= job.getMinCgpa()) {
            score += 20;
        }

        // ── 3. Graduation Year (max 20 pts) ──────────────────────────────
        int gradYear = student.getGraduationYear();
        boolean yearOk =
            (job.getMinGradYear() == 0 || gradYear >= job.getMinGradYear()) &&
            (job.getMaxGradYear() == 0 || gradYear <= job.getMaxGradYear());
        if (yearOk) score += 20;

        // ── 4. Department Eligibility (max 20 pts) ───────────────────────
        String[] eligDepts = job.getEligibleDeptsArray();
        if (eligDepts.length == 0) {
            score += 20; // all departments eligible
        } else {
            String studentDept = student.getDepartment() == null ? "" : student.getDepartment().trim();
            boolean deptOk = Arrays.stream(eligDepts)
                    .anyMatch(d -> d.equalsIgnoreCase(studentDept));
            if (deptOk) score += 20;
        }

        return Math.min(score, 100);
    }

    /**
     * Score an internship against a student profile (0–100).
     */
    private int scoreInternship(Student student, Set<String> studentSkills, Internship intern) {
        int score = 0;

        // ── 1. Skill Match (max 40 pts) ──────────────────────────────────
        String[] requiredSkills = intern.getRequiredSkillsArray();
        if (requiredSkills.length > 0) {
            long matched = Arrays.stream(requiredSkills)
                    .filter(sk -> studentSkills.contains(sk))
                    .count();
            score += (int) Math.round((double) matched / requiredSkills.length * 40);
        } else {
            score += 20;
        }

        // ── 2. CGPA (max 20 pts) ─────────────────────────────────────────
        if (student.getCgpa() >= intern.getMinCgpa()) score += 20;

        // ── 3. Eligible Graduation Year (max 20 pts) ─────────────────────
        String eligYears = intern.getEligibleYears();
        if (eligYears == null || eligYears.isBlank()) {
            score += 20;
        } else {
            String studentYear = String.valueOf(student.getGraduationYear());
            boolean yearOk = Arrays.stream(eligYears.split(","))
                    .map(String::trim)
                    .anyMatch(y -> y.equals(studentYear));
            if (yearOk) score += 20;
        }

        // ── 4. Department Eligibility (max 20 pts) ───────────────────────
        String[] eligDepts = new String[0];
        if (intern.getEligibleDepts() != null && !intern.getEligibleDepts().isBlank()) {
            eligDepts = intern.getEligibleDepts().split(",");
            for (int i = 0; i < eligDepts.length; i++) eligDepts[i] = eligDepts[i].trim();
        }
        if (eligDepts.length == 0) {
            score += 20;
        } else {
            String studentDept = student.getDepartment() == null ? "" : student.getDepartment().trim();
            final String[] finalEligDepts = eligDepts;
            boolean deptOk = Arrays.stream(finalEligDepts)
                    .anyMatch(d -> d.equalsIgnoreCase(studentDept));
            if (deptOk) score += 20;
        }

        return Math.min(score, 100);
    }

    // ── HELPERS ────────────────────────────────────────────────────────────

    private Set<String> normaliseSkills(String raw) {
        if (raw == null || raw.isBlank()) return Collections.emptySet();
        Set<String> set = new HashSet<>();
        for (String s : raw.split(",")) {
            String t = s.trim().toLowerCase();
            if (!t.isEmpty()) set.add(t);
        }
        return set;
    }
}
