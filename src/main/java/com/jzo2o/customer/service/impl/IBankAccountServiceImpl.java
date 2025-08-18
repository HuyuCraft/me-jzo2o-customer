package com.jzo2o.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jzo2o.common.expcetions.ForbiddenOperationException;
import com.jzo2o.common.utils.UserContext;
import com.jzo2o.customer.mapper.BankAccountMapper;
import com.jzo2o.customer.model.domain.BankAccount;
import com.jzo2o.customer.model.dto.request.BankAccountUpsertReqDTO;
import com.jzo2o.customer.service.IBankAccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * 客户中心登录业务
 */
@Service
public  class IBankAccountServiceImpl extends ServiceImpl<BankAccountMapper, BankAccount> implements IBankAccountService {

    /**
     * 新增或更新银行账号信息
     * @param bankAccountUpsertReqDTO
     */
    @Transactional
    @Override
    public void saveOrUpdate(BankAccountUpsertReqDTO bankAccountUpsertReqDTO) {
        BankAccount bankAccount = BeanUtil.copyProperties(bankAccountUpsertReqDTO, BankAccount.class);
        if (bankAccount.getId() == null){
            bankAccount.setId(UserContext.currentUserId());
        }
        saveOrUpdate(bankAccount);
    }

    /**
     * 查询当前用户银行账号信息
     * @return
     */
    @Override
    public BankAccount queryCurrentUserBankAccount() {
        Long id = UserContext.currentUserId();
        BankAccount bankAccount = lambdaQuery().eq(BankAccount::getId, id).one();
        if (bankAccount == null){
            throw new ForbiddenOperationException("当前用户未绑定银行账户");
        }
        return bankAccount;
    }
}
