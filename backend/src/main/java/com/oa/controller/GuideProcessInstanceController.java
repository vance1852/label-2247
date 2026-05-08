package com.oa.controller;

import com.oa.common.PageResult;
import com.oa.common.Result;
import com.oa.entity.GuideProcessInstance;
import com.oa.service.GuideProcessInstanceService;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/gov/process-instance")
@RequiredArgsConstructor
public class GuideProcessInstanceController {

    private final GuideProcessInstanceService instanceService;

    @PostMapping("/start")
    public Result<GuideProcessInstance> startProcess(
            @RequestAttribute("userId") Long userId,
            @RequestBody StartRequest request) {
        GuideProcessInstance instance = instanceService.startProcess(userId, request.getGuideId());
        return Result.success(instance);
    }

    @PostMapping("/{id}/check")
    public Result<GuideProcessInstance> checkStep(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @RequestBody StepRequest request) {
        GuideProcessInstance instance = instanceService.checkStep(userId, id, request.getStepIndex());
        return Result.success(instance);
    }

    @PostMapping("/{id}/uncheck")
    public Result<GuideProcessInstance> uncheckStep(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @RequestBody StepRequest request) {
        GuideProcessInstance instance = instanceService.uncheckStep(userId, id, request.getStepIndex());
        return Result.success(instance);
    }

    @PostMapping("/{id}/abandon")
    public Result<Void> abandonProcess(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        instanceService.abandonProcess(userId, id);
        return Result.success();
    }

    @GetMapping("/{id}")
    public Result<GuideProcessInstance> detail(@PathVariable Long id) {
        return Result.success(instanceService.getById(id));
    }

    @GetMapping("/my")
    public Result<PageResult<GuideProcessInstance>> myInstances(
            @RequestAttribute("userId") Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(instanceService.myInstances(userId, status, page, size));
    }

    @GetMapping("/all")
    public Result<PageResult<GuideProcessInstance>> allInstances(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long guideId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(instanceService.allInstances(keyword, guideId, status, page, size));
    }

    @Data
    public static class StartRequest {
        private Long guideId;
    }

    @Data
    public static class StepRequest {
        private Integer stepIndex;
    }
}
