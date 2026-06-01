package com.sca.portrait.model.dto;

import lombok.Data;

/**
 * 分析结果数据传输对象
 */
@Data
public class AnalysisResultDTO {

    /** 关联的人物画像ID */
    private String personId;

    /** 分析备注 */
    private String remark;
}
