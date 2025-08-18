package com.jzo2o.customer.model.domain;

import io.swagger.annotations.ApiModel;
import lombok.Data;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@ApiModel("bank_account")
public class BankAccount implements Serializable {

    /**
     * 服务人员/机构id
     */
    private Long id;

    /**
     * 类型，2：服务人员，3：服务机构
     */

    private Integer type;

    /**
     * 户名
     */
    private String name;

    /**
     * 银行名称
     */
    private String bankName;

    /**
     * 省
     */

    private String province;

    /**
     * 市
     */
    private String city;

    /**
     * 区
     */
    private String district;

    /**
     * 网点
     */
    private String branch;

    /**
     * 银行账号
     */
    private String account;

    /**
     * 开户证明
     */
    private String accountCertification;
    /**
     * 创建时间
     */
    private LocalDateTime createTime;
    /**
     * 更新时间
     */
    private LocalDateTime updateTime;
}