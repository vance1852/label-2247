package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.PageResult;
import com.oa.entity.GuideProcess;
import com.oa.entity.GuideProcessStep;
import com.oa.entity.ServiceGuide;
import com.oa.mapper.GuideProcessMapper;
import com.oa.mapper.GuideProcessStepMapper;
import com.oa.mapper.ServiceGuideMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class GuideProcessService {

    private final GuideProcessMapper guideProcessMapper;
    private final GuideProcessStepMapper guideProcessStepMapper;
    private final ServiceGuideMapper serviceGuideMapper;

    private static final Pattern STEP_PATTERN = Pattern.compile(
            "^\\s*(?:\\d+[.、)）]|\\(\\d+\\)|（\\d+）)\\s*"
    );

    @Transactional
    public GuideProcess startProcess(Long userId, Long guideId) {
        ServiceGuide guide = serviceGuideMapper.selectById(guideId);
        if (guide == null) {
            throw new RuntimeException("办事指南不存在");
        }

        List<String> steps = parseSteps(guide.getProcess());
        if (steps.isEmpty()) {
            throw new RuntimeException("该指南没有可解析的办理步骤");
        }

        GuideProcess process = new GuideProcess();
        process.setUserId(userId);
        process.setGuideId(guideId);
        process.setGuideTitle(guide.getTitle());
        process.setStatus("processing");
        process.setProgress(0);
        process.setTotalSteps(steps.size());
        process.setCompletedSteps(0);
        guideProcessMapper.insert(process);

        for (int i = 0; i < steps.size(); i++) {
            GuideProcessStep step = new GuideProcessStep();
            step.setProcessId(process.getId());
            step.setStepNumber(i + 1);
            step.setStepContent(steps.get(i));
            step.setIsCompleted(0);
            guideProcessStepMapper.insert(step);
        }

        log.info("用户 {} 发起办理: {}", userId, guide.getTitle());
        return process;
    }

    private List<String> parseSteps(String processText) {
        List<String> steps = new ArrayList<>();
        if (!StringUtils.hasText(processText)) {
            return steps;
        }

        String[] lines = processText.split("\\s+");
        
        for (String line : lines) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            
            Matcher matcher = STEP_PATTERN.matcher(trimmed);
            if (matcher.find()) {
                String content = trimmed.substring(matcher.end()).trim();
                if (!content.isEmpty()) {
                    steps.add(content);
                }
            }
        }

        return steps;
    }

    @Transactional
    public void toggleStep(Long userId, Long stepId) {
        GuideProcessStep step = guideProcessStepMapper.selectById(stepId);
        if (step == null) {
            throw new RuntimeException("步骤不存在");
        }

        GuideProcess process = guideProcessMapper.selectById(step.getProcessId());
        if (process == null || !process.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作");
        }

        if (!"processing".equals(process.getStatus())) {
            throw new RuntimeException("该办理已结束");
        }

        boolean wasCompleted = step.getIsCompleted() == 1;
        step.setIsCompleted(wasCompleted ? 0 : 1);
        step.setCompletedTime(wasCompleted ? null : LocalDateTime.now());
        guideProcessStepMapper.updateById(step);

        updateProcessProgress(process);
    }

    private void updateProcessProgress(GuideProcess process) {
        Long completedCount = guideProcessStepMapper.selectCount(
                new LambdaQueryWrapper<GuideProcessStep>()
                        .eq(GuideProcessStep::getProcessId, process.getId())
                        .eq(GuideProcessStep::getIsCompleted, 1)
        );

        int total = process.getTotalSteps();
        int completed = completedCount.intValue();
        int progress = total > 0 ? (completed * 100) / total : 0;

        process.setCompletedSteps(completed);
        process.setProgress(progress);

        if (completed == total && total > 0) {
            process.setStatus("completed");
        }

        guideProcessMapper.updateById(process);
    }

    public void abandonProcess(Long userId, Long processId) {
        GuideProcess process = guideProcessMapper.selectById(processId);
        if (process == null || !process.getUserId().equals(userId)) {
            throw new RuntimeException("无权限操作");
        }

        if (!"processing".equals(process.getStatus())) {
            throw new RuntimeException("该办理已结束");
        }

        process.setStatus("abandoned");
        guideProcessMapper.updateById(process);
        log.info("用户 {} 放弃办理: {}", userId, process.getGuideTitle());
    }

    public PageResult<GuideProcess> pageListByUser(Long userId, String status, int page, int size) {
        Page<GuideProcess> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<GuideProcess> wrapper = new LambdaQueryWrapper<GuideProcess>()
                .eq(GuideProcess::getUserId, userId)
                .eq(StringUtils.hasText(status), GuideProcess::getStatus, status)
                .orderByDesc(GuideProcess::getCreateTime);
        Page<GuideProcess> result = guideProcessMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public PageResult<GuideProcess> pageListAll(String keyword, Long userId, Long guideId, String status, int page, int size) {
        Page<GuideProcess> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<GuideProcess> wrapper = new LambdaQueryWrapper<GuideProcess>()
                .like(StringUtils.hasText(keyword), GuideProcess::getGuideTitle, keyword)
                .eq(userId != null, GuideProcess::getUserId, userId)
                .eq(guideId != null, GuideProcess::getGuideId, guideId)
                .eq(StringUtils.hasText(status), GuideProcess::getStatus, status)
                .orderByDesc(GuideProcess::getCreateTime);
        Page<GuideProcess> result = guideProcessMapper.selectPage(pageParam, wrapper);
        return PageResult.of(result.getRecords(), result.getTotal(), result.getCurrent(), result.getSize());
    }

    public List<GuideProcessStep> getSteps(Long processId) {
        return guideProcessStepMapper.selectList(
                new LambdaQueryWrapper<GuideProcessStep>()
                        .eq(GuideProcessStep::getProcessId, processId)
                        .orderByAsc(GuideProcessStep::getStepNumber)
        );
    }

    public GuideProcess getById(Long processId) {
        return guideProcessMapper.selectById(processId);
    }
}
