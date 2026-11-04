package com.callcenter.core.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("call_scenario")
public class CallScenario {

    @TableId(type = IdType.AUTO)
    private Long id;

    private String scenarioCode;

    private String scenarioName;

    private String welcomeText;

    private Integer transferEnabled;

    private Integer enabled;

    private LocalDateTime createTime;

    private LocalDateTime updateTime;
}
