package com.jzo2o.customer.controller.operation;


import com.jzo2o.common.model.PageResult;
import com.jzo2o.customer.model.domain.WorkerCertificationAudit;
import com.jzo2o.customer.model.dto.request.WorkerCertificationAuditPageQueryReqDTO;
import com.jzo2o.customer.service.IWorkerCertificationAuditService;
import io.swagger.annotations.*;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;

@RestController("operationWorkerCertificationAuditController")
@Api(tags = "运营端 - 服务人员认证审核相关接口")
@RequestMapping("/operation/worker-certification-audit")
public class WorkerCertificationAuditController {

    @Resource
    private IWorkerCertificationAuditService workerCertificationAuditService;

    @GetMapping("/page")
    @ApiOperation("审核认证服务人员分页查询")
    public PageResult<WorkerCertificationAudit> page(WorkerCertificationAuditPageQueryReqDTO dto) {
        PageResult<WorkerCertificationAudit> page = workerCertificationAuditService.page(dto);
        return page;
    }

    @PutMapping("/audit/{id}")
    @ApiOperation("审核服务人员认证")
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
        workerCertificationAuditService.audit(id,certificationStatus,rejectReason);
    }


}
