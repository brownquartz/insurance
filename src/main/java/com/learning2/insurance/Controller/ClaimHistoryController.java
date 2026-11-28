package com.learning2.insurance.Controller;

import org.springframework.web.bind.annotation.RestController;

import com.learning2.insurance.entity.ClaimHistory;
import com.learning2.insurance.service.ClaimHistoryService;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@RestController 
@RequestMapping ("/claimHistory")
public class ClaimHistoryController {
    private ClaimHistoryService chs;

    public ClaimHistoryController(ClaimHistoryService chs) {
        this.chs = chs;
    }

    @PostMapping
    public void addClaimHistory(@RequestBody ClaimHistory claimHistory) {
        chs.addClaimHistory(claimHistory);
    }

    @GetMapping("/{id}")
    public ClaimHistory getClaimHistoryById(@PathVariable Integer id) {
        return chs.getClaimHistoryById(id);
    }

    @GetMapping
    public List<ClaimHistory> getClaimHistories() {
        return chs.getAllClaimHistories();
    }

    @DeleteMapping("/{id}")
    public void deleteClaimHistoryById(@PathVariable Integer id) {
        chs.deleteClaimHistoryById(id);
    }



}
