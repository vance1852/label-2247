package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("gov_guide_process")
public class GuideProcess {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long guideId;
    private String guideTitle;
    private String status;
    private Integer progress;
    private Integer totalSteps;
    private Integer completedSteps;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
