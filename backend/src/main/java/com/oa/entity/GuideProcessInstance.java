package com.oa.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("gov_guide_process_instance")
public class GuideProcessInstance {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long guideId;
    private String guideTitle;
    private String steps;
    private String checkedSteps;
    private String status;
    @TableLogic
    private Integer deleted;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
