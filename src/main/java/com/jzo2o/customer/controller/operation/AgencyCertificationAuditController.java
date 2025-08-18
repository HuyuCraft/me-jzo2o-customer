package com.jzo2o.customer.controller.operation;


import com.jzo2o.common.model.PageResult;
import com.jzo2o.customer.model.domain.AgencyCertificationAudit;
import com.jzo2o.customer.model.dto.request.AgencyCertificationAuditPageQueryReqDTO;
import com.jzo2o.customer.service.IAgencyCertificationAuditService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiImplicitParam;
import io.swagger.annotations.ApiImplicitParams;
import io.swagger.annotations.ApiOperation;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController("operationAgencyCertificationAuditController")
@Api(tags = "运营端 - 机构认证审核相关接口")
@RequestMapping("/operation/agency-certification-audit")
public class AgencyCertificationAuditController {

    @Resource
    private IAgencyCertificationAuditService agencyCertificationAuditService;

    @GetMapping("/page")
    @ApiOperation("机构审核分页查询")
    public PageResult<AgencyCertificationAudit> page(AgencyCertificationAuditPageQueryReqDTO dto) {
        PageResult<AgencyCertificationAudit> page = agencyCertificationAuditService.page(dto);
        return page;
    }

    @PutMapping("/audit/{id}")
    @ApiOperation("审核机构认证")
    @ApiImplicitParams({
            @ApiImplicitParam(value = "服务人员认证id", required = true, dataTypeClass = Long.class),
            @ApiImplicitParam(value = "认证状态，2：认证通过，3：认证失败", required = true, dataTypeClass = Integer.class),
            @ApiImplicitParam(value = "认证被拒绝的原因", required = false, dataTypeClass = String.class)
    })
    public void audit(
            @PathVariable("id") Long id,
            @RequestParam("certificationStatus") Integer certificationStatus,
            @RequestParam("rejectReason") String rejectReason
    ) {
        agencyCertificationAuditService.audit(id,certificationStatus,rejectReason);
    }


}
