package com.oa.controller;

import com.oa.common.PageResult;
import com.oa.common.Result;
import com.oa.entity.GuideProcess;
import com.oa.entity.GuideProcessStep;
import com.oa.service.GuideProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/gov/process")
@RequiredArgsConstructor
public class GuideProcessController {

    private final GuideProcessService guideProcessService;

    @PostMapping("/start/{guideId}")
    public Result<GuideProcess> startProcess(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long guideId) {
        GuideProcess process = guideProcessService.startProcess(userId, guideId);
        return Result.success(process);
    }

    @GetMapping("/list")
    public Result<PageResult<GuideProcess>> list(
            @RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(guideProcessService.pageListByUser(userId, status, page, size));
    }

    @GetMapping("/{processId}")
    public Result<Map<String, Object>> detail(@PathVariable Long processId) {
        GuideProcess process = guideProcessService.getById(processId);
        List<GuideProcessStep> steps = guideProcessService.getSteps(processId);
        return Result.success(Map.of("process", process, "steps", steps));
    }

    @PostMapping("/step/{stepId}/toggle")
    public Result<Void> toggleStep(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long stepId) {
        guideProcessService.toggleStep(userId, stepId);
        return Result.success();
    }

    @PostMapping("/{processId}/abandon")
    public Result<Void> abandonProcess(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long processId) {
        guideProcessService.abandonProcess(userId, processId);
        return Result.success();
    }
}
