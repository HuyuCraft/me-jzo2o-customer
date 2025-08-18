package com.jzo2o.customer.enums;


import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AuditStatusEnum {
    INIT(0, "未审核"),
    FINISH(1, "已审核");
    /**
     * 状态值
     */
    private final int status;

    /**
     * 描述
     */
    private final String description;
}
