package com.oa.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.oa.common.PageResult;
import com.oa.entity.GuideProcessInstance;
import com.oa.entity.ServiceGuide;
import com.oa.mapper.GuideProcessInstanceMapper;
import com.oa.mapper.ServiceGuideMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class GuideProcessInstanceService {

    private final GuideProcessInstanceMapper instanceMapper;
    private final ServiceGuideMapper guideMapper;
    private final ObjectMapper objectMapper;

    private static final Pattern STEP_PATTERN = Pattern.compile(
            "^\\s*\\(?\\s*(\\d+)\\s*[.、）)\\]]\\s*(.+)$"
    );

    public GuideProcessInstance startProcess(Long userId, Long guideId) {
        ServiceGuide guide = guideMapper.selectById(guideId);
        if (guide == null) {
            throw new RuntimeException("办事指南不存在");
        }

        List<String> steps = parseSteps(guide.getProcess());
        if (steps.isEmpty()) {
            throw new RuntimeException("该办事指南没有可识别的办理步骤");
        }

        try {
            String stepsJson = objectMapper.writeValueAsString(steps);
            GuideProcessInstance instance = new GuideProcessInstance();
            instance.setUserId(userId);
            instance.setGuideId(guideId);
            instance.setGuideTitle(guide.getTitle());
            instance.setSteps(stepsJson);
            instance.setCheckedSteps("");
            instance.setStatus("processing");
            instanceMapper.insert(instance);

            log.info("用户{}发起办理: guideId={}, instanceId={}", userId, guideId, instance.getId());
            return instance;
        } catch (Exception e) {
            throw new RuntimeException("创建办理实例失败", e);
        }
    }

    public GuideProcessInstance checkStep(Long userId, Long instanceId, Integer stepIndex) {
        GuideProcessInstance instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            throw new RuntimeException("办理实例不存在");
        }
        if (!instance.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此办理实例");
        }
        if (!"processing".equals(instance.getStatus())) {
            throw new RuntimeException("该办理实例已结束");
        }

        try {
            List<String> steps = objectMapper.readValue(instance.getSteps(), new TypeReference<>() {});
            if (stepIndex < 0 || stepIndex >= steps.size()) {
                throw new RuntimeException("步骤索引无效");
            }

            Set<Integer> checked = parseCheckedSteps(instance.getCheckedSteps());
            checked.add(stepIndex);
            instance.setCheckedSteps(checked.stream().sorted().map(String::valueOf).collect(Collectors.joining(",")));

            if (checked.size() == steps.size()) {
                instance.setStatus("completed");
            }

            instanceMapper.updateById(instance);
            return instance;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("操作失败", e);
        }
    }

    public GuideProcessInstance uncheckStep(Long userId, Long instanceId, Integer stepIndex) {
        GuideProcessInstance instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            throw new RuntimeException("办理实例不存在");
        }
        if (!instance.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此办理实例");
        }
        if (!"processing".equals(instance.getStatus())) {
            throw new RuntimeException("该办理实例已结束");
        }

        try {
            Set<Integer> checked = parseCheckedSteps(instance.getCheckedSteps());
            checked.remove(stepIndex);
            instance.setCheckedSteps(checked.stream().sorted().map(String::valueOf).collect(Collectors.joining(",")));
            instanceMapper.updateById(instance);
            return instance;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("操作失败", e);
        }
    }

    public void abandonProcess(Long userId, Long instanceId) {
        GuideProcessInstance instance = instanceMapper.selectById(instanceId);
        if (instance == null) {
            throw new RuntimeException("办理实例不存在");
        }
        if (!instance.getUserId().equals(userId)) {
            throw new RuntimeException("无权操作此办理实例");
        }
        if (!"processing".equals(instance.getStatus())) {
            throw new RuntimeException("只能放弃进行中的办理");
        }
        instance.setStatus("abandoned");
        instanceMapper.updateById(instance);
        log.info("用户{}放弃办理: instanceId={}", userId, instanceId);
    }

    public GuideProcessInstance getById(Long id) {
        return instanceMapper.selectById(id);
    }

    public PageResult<GuideProcessInstance> myInstances(Long userId, String status, int page, int size) {
        LambdaQueryWrapper<GuideProcessInstance> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(GuideProcessInstance::getUserId, userId);
        if (StringUtils.hasText(status)) {
            wrapper.eq(GuideProcessInstance::getStatus, status);
        }
        wrapper.orderByDesc(GuideProcessInstance::getCreateTime);
        Page<GuideProcessInstance> pageResult = instanceMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, size);
    }

    public PageResult<GuideProcessInstance> allInstances(String keyword, Long guideId, String status, int page, int size) {
        LambdaQueryWrapper<GuideProcessInstance> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.like(GuideProcessInstance::getGuideTitle, keyword);
        }
        if (guideId != null) {
            wrapper.eq(GuideProcessInstance::getGuideId, guideId);
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(GuideProcessInstance::getStatus, status);
        }
        wrapper.orderByDesc(GuideProcessInstance::getCreateTime);
        Page<GuideProcessInstance> pageResult = instanceMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), page, size);
    }

    public List<String> parseSteps(String process) {
        if (!StringUtils.hasText(process)) {
            return Collections.emptyList();
        }

        List<String> spaceParsed = new ArrayList<>();
        for (String part : process.split("\\s+")) {
            String t = part.trim();
            if (t.isEmpty()) continue;
            Matcher m = STEP_PATTERN.matcher(t);
            if (m.matches()) {
                spaceParsed.add(m.group(2).trim());
            } else {
                spaceParsed.add(t);
            }
        }

        List<String> lineParsed = new ArrayList<>();
        for (String line : process.split("\\r?\\n")) {
            String trimmed = line.trim();
            if (trimmed.isEmpty()) continue;
            Matcher matcher = STEP_PATTERN.matcher(trimmed);
            if (matcher.matches()) {
                lineParsed.add(matcher.group(2).trim());
            } else {
                lineParsed.add(trimmed);
            }
        }

        if (spaceParsed.size() > lineParsed.size()) {
            return spaceParsed;
        }
        return lineParsed;
    }

    private Set<Integer> parseCheckedSteps(String checkedSteps) {
        if (!StringUtils.hasText(checkedSteps)) {
            return new LinkedHashSet<>();
        }
        return Arrays.stream(checkedSteps.split(","))
                .filter(StringUtils::hasText)
                .map(Integer::parseInt)
                .collect(Collectors.toCollection(LinkedHashSet::new));
    }
}
