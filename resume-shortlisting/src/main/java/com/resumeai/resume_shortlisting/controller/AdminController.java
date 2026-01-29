package com.resumeai.resume_shortlisting.controller;

import com.resumeai.resume_shortlisting.model.CandidateScore;
import com.resumeai.resume_shortlisting.model.JobDescription;
import com.resumeai.resume_shortlisting.repository.CandidateScoreRepository;
import com.resumeai.resume_shortlisting.repository.JobDescriptionRepository;

import java.util.List;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final JobDescriptionRepository jobRepo;
    private final CandidateScoreRepository scoreRepo;

    public AdminController(JobDescriptionRepository jobRepo, CandidateScoreRepository scoreRepo) {
        System.out.println("AdminController initialized");
        this.jobRepo = jobRepo;
        this.scoreRepo = scoreRepo;
    }

    // 🟢 Admin Dashboard → Candidate Scores
    @GetMapping("/job/{jobId}/candidates")
    public String viewCandidates(
            @PathVariable Long jobId,
            @RequestParam(name = "minScore", required = false, defaultValue = "0") int minScore,
            @RequestParam(name = "sortBy", required = false, defaultValue = "score") String sortBy,
            Model model
    ) {

        // 1️⃣ Fetch original list
        List<CandidateScore> scores = scoreRepo.findByJobDescriptionIdOrderByScoreDesc(jobId);

        // 2️⃣ Apply Minimum Score Filter
        scores = scores.stream()
                .filter(s -> s.getScore() >= minScore)
                .toList();

        // 3️⃣ Apply Sorting
        if (sortBy.equals("name")) {
            scores = scores.stream()
                    .sorted((a, b) -> a.getCandidate().getName()
                            .compareToIgnoreCase(b.getCandidate().getName()))
                    .toList();
        } else { // default score sorting
            scores = scores.stream()
                    .sorted((a, b) -> b.getScore() - a.getScore())
                    .toList();
        }

        // 4️⃣ Send to HTML
        model.addAttribute("scores", scores);
        model.addAttribute("jobId", jobId);
        model.addAttribute("minScore", minScore);
        model.addAttribute("sortBy", sortBy);

        return "candidate-dashboard";
    }


    // 🟢 List all jobs
    @GetMapping("/jobs")
    public String listJobs(Model model) {
        model.addAttribute("jobs", jobRepo.findAll());
        return "jobs";
    }

    // 🟢 Show form to add new job
    @GetMapping("/jobs/new")
    public String createJobForm(Model model) {
        model.addAttribute("job", new JobDescription());
        return "job-form";
    }
    @GetMapping("/job/{jobId}/export")
    public void exportCsv(@PathVariable Long jobId, HttpServletResponse response) throws IOException {

        // CSV File Headers
        response.setContentType("text/csv");
        response.setHeader("Content-Disposition", "attachment; filename=shortlisted_candidates.csv");

        // Fetch candidates for this job
        List<CandidateScore> scores = scoreRepo.findByJobDescriptionIdOrderByScoreDesc(jobId);

        PrintWriter writer = response.getWriter();

        // CSV header row
        writer.println("Name,Email,Score,Matched Keywords");

        // Write data rows
        for (CandidateScore cs : scores) {
            writer.println(
                    cs.getCandidate().getName() + "," +
                    cs.getCandidate().getEmail() + "," +
                    cs.getScore() + "," +
                    "\"" + cs.getMatchedKeywords() + "\"" // handle commas
            );
        }

        writer.flush();
        writer.close();
    }
    @GetMapping("/job/{jobId}/analytics")
    public String scoreAnalytics(@PathVariable Long jobId, Model model) {

        List<CandidateScore> scores =
                scoreRepo.findByJobDescriptionIdOrderByScoreDesc(jobId);

        int range0_20 = 0;
        int range20_40 = 0;
        int range40_60 = 0;
        int range60_80 = 0;
        int range80_100 = 0;

        for (CandidateScore cs : scores) {
            int s = cs.getScore();

            if (s < 20) range0_20++;
            else if (s < 40) range20_40++;
            else if (s < 60) range40_60++;
            else if (s < 80) range60_80++;
            else range80_100++;
        }

        model.addAttribute("range0_20", range0_20);
        model.addAttribute("range20_40", range20_40);
        model.addAttribute("range40_60", range40_60);
        model.addAttribute("range60_80", range60_80);
        model.addAttribute("range80_100", range80_100);
        model.addAttribute("jobId", jobId);

        return "score-analytics";
    }
    @GetMapping("/dashboard")
    public String adminDashboard(Model model) {

        long totalJobs = jobRepo.count();
        long totalCandidates = scoreRepo.count(); // candidates with score
        long shortlistedAbove50 = scoreRepo.countByScoreGreaterThanEqual(50);

        double avgScore = scoreRepo.getAverageScore();
        Integer maxScore = scoreRepo.getMaxScore();

        model.addAttribute("totalJobs", totalJobs);
        model.addAttribute("totalCandidates", totalCandidates);
        model.addAttribute("shortlistedAbove50", shortlistedAbove50);
        model.addAttribute("avgScore", avgScore);
        model.addAttribute("maxScore", maxScore);

        return "admin-dashboard";
    }


    // 🟢 Save job
    @PostMapping("/jobs")
    public String saveJob(@ModelAttribute("job") JobDescription job) {
        jobRepo.save(job);
        return "redirect:/admin/jobs";
    }
}
