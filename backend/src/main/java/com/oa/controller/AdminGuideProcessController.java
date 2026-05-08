package com.oa.controller;

import com.oa.common.PageResult;
import com.oa.common.Result;
import com.oa.entity.GuideProcess;
import com.oa.service.GuideProcessService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/process")
@RequiredArgsConstructor
public class AdminGuideProcessController {

    private final GuideProcessService guideProcessService;

    @GetMapping("/list")
    public Result<PageResult<GuideProcess>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) Long guideId,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return Result.success(guideProcessService.pageListAll(keyword, userId, guideId, status, page, size));
    }
}
