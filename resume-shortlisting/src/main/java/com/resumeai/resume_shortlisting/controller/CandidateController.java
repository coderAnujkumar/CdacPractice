package com.resumeai.resume_shortlisting.controller;

import com.resumeai.resume_shortlisting.util.ResumeParserUtil;
import com.resumeai.resume_shortlisting.model.Candidate;
import com.resumeai.resume_shortlisting.model.CandidateScore;
import com.resumeai.resume_shortlisting.model.JobDescription;
import com.resumeai.resume_shortlisting.repository.CandidateRepository;
import com.resumeai.resume_shortlisting.repository.JobDescriptionRepository;
import com.resumeai.resume_shortlisting.repository.CandidateScoreRepository;
import com.resumeai.resume_shortlisting.service.ScoringService;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

@Controller
public class CandidateController {

    private final JobDescriptionRepository jobRepo;
    private final CandidateRepository candidateRepo;
    private final CandidateScoreRepository scoreRepo;
    private final ScoringService scoringService;

    public CandidateController(JobDescriptionRepository jobRepo,
                               CandidateRepository candidateRepo,
                               CandidateScoreRepository scoreRepo,
                               ScoringService scoringService) {

        this.jobRepo = jobRepo;
        this.candidateRepo = candidateRepo;
        this.scoreRepo = scoreRepo;
        this.scoringService = scoringService;
    }

    // Show form
    @GetMapping("/apply/{id}")
    public String showApplyForm(@PathVariable Long id, Model model) {

        JobDescription job = jobRepo.findById(id).orElse(null);

        model.addAttribute("job", job);
        model.addAttribute("candidate", new Candidate());

        return "apply-form";
    }

    // Handle resume upload + scoring
    @PostMapping("/apply/{id}")
    public String handleApplication(
            @PathVariable Long id,
            @RequestParam("name") String name,
            @RequestParam("email") String email,
            @RequestParam("resume") MultipartFile file
    ) throws IOException {

        System.out.println("Uploading resume...");

        // 1️⃣ Create upload directory
        String uploadDir = System.getProperty("user.home") + "/resume_uploads/";
        File dir = new File(uploadDir);
        if (!dir.exists()) dir.mkdirs();

        // 2️⃣ Save file
        String filePath = uploadDir + file.getOriginalFilename();
        File dest = new File(filePath);

        try (InputStream is = file.getInputStream()) {
            Files.copy(is, dest.toPath(), StandardCopyOption.REPLACE_EXISTING);
        }

        // 3️⃣ Parse resume text
        ResumeParserUtil parser = new ResumeParserUtil();
        String resumeText = parser.extractText(dest);

        System.out.println("===== Extracted Resume Text =====");
        System.out.println(resumeText);

        // Save candidate
        Candidate candidate = new Candidate();
        candidate.setName(name);
        candidate.setEmail(email);
        candidate.setResumePath(filePath);
        candidate.setJobId(id);

        candidateRepo.save(candidate);


        // ⭐ 4️⃣ Fetch Job Description
        JobDescription job = jobRepo.findById(id).orElse(null);

        // ⭐ 5️⃣ Clean resume text
        String cleanedResume = scoringService.cleanText(resumeText);

        // ⭐ 6️⃣ Extract keywords
        var keywords = scoringService.extractKeywords(job.getKeywords());

        // ⭐ 7️⃣ Calculate score
        int score = scoringService.calculateScore(cleanedResume, keywords);

        System.out.println("Candidate Score = " + score);

        // ⭐ 8️⃣ Save score to CandidateScore table
        CandidateScore sc = new CandidateScore();
        sc.setCandidate(candidate);
        sc.setJobDescription(job);
        sc.setScore(score);
        sc.setMatchedKeywords(String.join(", ", keywords));

        scoreRepo.save(sc);

        return "redirect:/success";
    }
    @GetMapping("/resume/view/{id}")
    public ResponseEntity<byte[]> viewResume(@PathVariable Long id) throws IOException {
        Candidate c = candidateRepo.findById(id).orElse(null);

        if (c == null) return ResponseEntity.notFound().build();

        File file = new File(c.getResumePath());
        byte[] bytes = Files.readAllBytes(file.toPath());

        HttpHeaders headers = new HttpHeaders();
        headers.add("Content-Disposition", "inline; filename=" + file.getName());

        return ResponseEntity.ok().headers(headers).body(bytes);
    }


    @GetMapping("/success")
    public String success() {
        return "success";
    }
}
