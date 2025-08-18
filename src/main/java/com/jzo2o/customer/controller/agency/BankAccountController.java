package com.jzo2o.customer.controller.agency;


import com.jzo2o.customer.model.domain.BankAccount;
import com.jzo2o.customer.model.dto.request.BankAccountUpsertReqDTO;
import com.jzo2o.customer.service.IBankAccountService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController("agencyBankAccountController")
@Api(tags = "机构端 - 银行账户相关接口")
@RequestMapping("/agency/bank-account")
public class BankAccountController {

    @Resource
    private IBankAccountService bankAccountService;

    @ApiOperation("新增或更新银行账号信息接口")
    @PostMapping
    public void saveOrUpdate(@RequestBody BankAccountUpsertReqDTO bankAccountUpsertReqDTO) {
        bankAccountService.saveOrUpdate(bankAccountUpsertReqDTO);
    }

    @GetMapping("/currentUserBankAccount")
    @ApiOperation("查询当前用户银行账号信息接口")
    public BankAccount queryCurrentUserBankAccount() {
        return bankAccountService.queryCurrentUserBankAccount();
    }
}
