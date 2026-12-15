package com.dashboard.controller.web;

import com.dashboard.dto.ApplicationHealthDTO;
import com.dashboard.dto.HealthCheckResultDTO;
import com.dashboard.model.Application;
import com.dashboard.service.ApplicationHealthService;
import com.dashboard.service.ApplicationService;
import com.dashboard.service.ExecutionResultService;
import com.dashboard.service.ManualMonitoringService;

import lombok.RequiredArgsConstructor;
import jakarta.validation.Valid;
import org.springframework.validation.BindingResult;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/applications")
@RequiredArgsConstructor
public class ApplicationController {

    private final ApplicationService service;

    private final ExecutionResultService executionResultService;

    private final ApplicationHealthService applicationHealthService;

    private final ManualMonitoringService manualMonitoringService;

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(required = false) Boolean activo,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Pageable pageable
                = PageRequest.of(page, size);

        Page<Application> applications
                = service.findFiltered(
                        search,
                        activo,
                        pageable);

        model.addAttribute(
                "applications",
                applications.getContent());

        model.addAttribute(
                "currentPage",
                page);

        model.addAttribute(
                "totalPages",
                applications.getTotalPages());

        model.addAttribute(
                "pageSize",
                size);

        model.addAttribute(
                "search",
                search);

        model.addAttribute(
                "activo",
                activo);

        return "applications/list";
    }

    @GetMapping("/new")
    public String create(Model model) {

        model.addAttribute(
                "monitoredApplication",
                new Application());

        return "applications/form";
    }

    @GetMapping("/edit/{id}")
    public String edit(
            @PathVariable Long id,
            Model model) {

        model.addAttribute(
                "monitoredApplication",
                service.findById(id));

        return "applications/form";
    }

    @GetMapping("/{id}")
    public String detail(
            @PathVariable Long id,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String lastStatus,
            @RequestParam(required = false) Integer lastHttpStatus,
            @RequestParam(required = false) Integer lastResponseTime,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            Model model) {

        Application application
                = service.findById(id);

        ApplicationHealthDTO health
                = applicationHealthService
                        .buildHealth(id);

        Pageable pageable
                = PageRequest.of(page, size);

        Page<?> executionResults
                = executionResultService
                        .findByApplicationId(
                                application.getId(),
                                status,
                                pageable);

        model.addAttribute(
                "monitoredApplication",
                application);

        model.addAttribute(
                "applicationHealth",
                health);

        model.addAttribute(
                "executionResults",
                executionResults);

        model.addAttribute(
                "currentPage",
                page);

        model.addAttribute(
                "totalPages",
                executionResults.getTotalPages());

        model.addAttribute(
                "pageSize",
                size);

        model.addAttribute(
                "status",
                status);

        model.addAttribute(
                "lastStatus",
                lastStatus);

        model.addAttribute(
                "lastHttpStatus",
                lastHttpStatus);

        model.addAttribute(
                "lastResponseTime",
                lastResponseTime);

        return "applications/detail";
    }

    @PostMapping("/{id}/monitor")
    public String monitor(
            @PathVariable Long id,
            Model model) {

        HealthCheckResultDTO result
                = manualMonitoringService.execute(id);

        model.addAttribute(
                "monitoringResult",
                result);

        return "redirect:/applications/" + id
                + "?lastStatus=" + result.getStatus()
                + "&lastHttpStatus=" + result.getHttpStatus()
                + "&lastResponseTime=" + result.getResponseTimeMs();
    }

    @PostMapping("/deactivate/{id}")
    public String deactivate(
            @PathVariable Long id) {

        service.deactivate(id);

        return "redirect:/applications";
    }

    @PostMapping("/save")
    public String save(
            @Valid
            @ModelAttribute("monitoredApplication") Application application,
            BindingResult result) {

        if (result.hasErrors()) {
            return "applications/form";
        }

        service.save(application);

        return "redirect:/applications";
    }
}
