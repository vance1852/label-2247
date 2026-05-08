package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("gov_guide_process_step")
public class GuideProcessStep {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long processId;
    private Integer stepNumber;
    private String stepContent;
    private Integer isCompleted;
    private LocalDateTime completedTime;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
