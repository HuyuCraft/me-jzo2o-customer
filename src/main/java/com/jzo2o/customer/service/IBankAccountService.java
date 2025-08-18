package com.jzo2o.customer.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.jzo2o.customer.model.domain.BankAccount;
import com.jzo2o.customer.model.dto.request.BankAccountUpsertReqDTO;

/**
 * 客户中心登录业务
 */
public interface IBankAccountService extends IService<BankAccount> {
    /**
     *  新增或更新银行账号信息接口
     * @param bankAccountUpsertReqDTO
     */
    void saveOrUpdate(BankAccountUpsertReqDTO bankAccountUpsertReqDTO);

    /**
     * 查询当前用户银行账号信息接口
     * @return
     */
    BankAccount queryCurrentUserBankAccount();
}
