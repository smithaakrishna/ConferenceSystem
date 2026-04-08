package com.conference.controller;

import com.conference.entity.Submission;
import com.conference.entity.User;
import com.conference.entity.Conference;
import com.conference.service.SubmissionService;
import com.conference.service.UserService;
import com.conference.service.ConferenceService;
import com.conference.service.FileUploadService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@Controller
@RequestMapping("/submissions")
public class SubmissionController {
    
    @Autowired
    private SubmissionService submissionService;
    
    @Autowired
    private UserService userService;
    
    @Autowired
    private ConferenceService conferenceService;
    
    @Autowired
    private FileUploadService fileUploadService;
    
    @GetMapping
    public String listSubmissions(@RequestParam(defaultValue = "0") int page,
                                 HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return "redirect:/auth/login";
        }
        
        User user = userService.getUserById(userId);
        Page<Submission> submissions = submissionService.getSubmissionsByAuthor(user, PageRequest.of(page, 10));
        
        model.addAttribute("submissions", submissions);
        return "submission/list";
    }
    
    @GetMapping("/create")
    public String createSubmissionPage(Model model) {
        model.addAttribute("conferences", conferenceService.getActiveConferences());
        return "submission/create";
    }
    
    @PostMapping("/create")
    public String createSubmission(@RequestParam String title,
                                  @RequestParam String abstract_,
                                  @RequestParam String keywords,
                                  @RequestParam Long conferenceId,
                                  @RequestParam MultipartFile file,
                                  HttpSession session, Model model) {
        Long userId = (Long) session.getAttribute("userId");
        
        if (userId == null) {
            return "redirect:/auth/login";
        }
        
        try {
            User author = userService.getUserById(userId);
            Conference conference = conferenceService.getConferenceById(conferenceId);
            
            String filename = fileUploadService.uploadFile(file);
            
            Submission submission = new Submission();
            submission.setTitle(title);
            submission.setAbstract_(abstract_);
            submission.setKeywords(keywords);
            submission.setFilePath(filename);
            submission.setFileType(fileUploadService.getFileExtension(filename));
            submission.setAuthor(author);
            submission.setConference(conference);
            submission.setStatus(Submission.SubmissionStatus.PENDING);
            
            submissionService.submitPaper(submission);
            
            model.addAttribute("message", "Submission successful!");
            return "redirect:/submissions";
        } catch (IOException e) {
            model.addAttribute("error", "File upload failed: " + e.getMessage());
            return "submission/create";
        }
    }
    
    @GetMapping("/{id}")
    public String viewSubmission(@PathVariable Long id, Model model) {
        Submission submission = submissionService.getSubmissionById(id);
        model.addAttribute("submission", submission);
        return "submission/detail";
    }
    
    @GetMapping("/{id}/edit")
    public String editSubmissionPage(@PathVariable Long id, Model model) {
        Submission submission = submissionService.getSubmissionById(id);
        model.addAttribute("submission", submission);
        return "submission/edit";
    }
    
    @PostMapping("/{id}/edit")
    public String updateSubmission(@PathVariable Long id,
                                  @RequestParam String title,
                                  @RequestParam String abstract_,
                                  @RequestParam String keywords,
                                  Model model) {
        try {
            Submission submission = submissionService.getSubmissionById(id);
            submission.setTitle(title);
            submission.setAbstract_(abstract_);
            submission.setKeywords(keywords);
            
            submissionService.updateSubmission(id, submission);
            
            return "redirect:/submissions/" + id;
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "submission/edit";
        }
    }
    
    @PostMapping("/{id}/withdraw")
    public String withdrawSubmission(@PathVariable Long id, Model model) {
        try {
            submissionService.withdrawSubmission(id);
            model.addAttribute("message", "Submission withdrawn successfully");
            return "redirect:/submissions";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "submission/detail";
        }
    }
}
