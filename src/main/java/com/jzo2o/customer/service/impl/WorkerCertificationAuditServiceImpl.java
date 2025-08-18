package com.jzo2o.customer.service.impl;


import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jzo2o.common.model.PageResult;
import com.jzo2o.common.utils.UserContext;
import com.jzo2o.customer.enums.AuditStatusEnum;
import com.jzo2o.customer.mapper.WorkerCertificationAuditMapper;
import com.jzo2o.customer.model.domain.WorkerCertification;
import com.jzo2o.customer.model.domain.WorkerCertificationAudit;
import com.jzo2o.customer.model.dto.request.WorkerCertificationAuditAddReqDTO;
import com.jzo2o.customer.model.dto.request.WorkerCertificationAuditPageQueryReqDTO;
import com.jzo2o.customer.service.IWorkerCertificationAuditService;
import com.jzo2o.customer.service.IWorkerCertificationService;
import com.jzo2o.mysql.utils.PageUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * <p>
 * 服务人员认证信息表 服务实现类
 * </p>
 *
 * @author itcast
 * @since 2023-09-06
 */
@Service
public class WorkerCertificationAuditServiceImpl extends ServiceImpl<WorkerCertificationAuditMapper, WorkerCertificationAudit> implements IWorkerCertificationAuditService {

    @Resource
    private IWorkerCertificationService workerCertificationService;

    /**
     * 服务端提交认证申请
     * @param workerCertificationAuditAddReqDTO
     */
    @Override
    public void add(WorkerCertificationAuditAddReqDTO workerCertificationAuditAddReqDTO) {
        // 设置服务id
        if (workerCertificationAuditAddReqDTO.getServeProviderId() == null){
            workerCertificationAuditAddReqDTO.setServeProviderId(UserContext.currentUserId());
        }
        WorkerCertificationAudit workerCertificationAudit = new WorkerCertificationAudit()
                .setServeProviderId(workerCertificationAuditAddReqDTO.getServeProviderId())
                .setName(workerCertificationAuditAddReqDTO.getName())
                .setIdCardNo(workerCertificationAuditAddReqDTO.getIdCardNo())
                .setFrontImg(workerCertificationAuditAddReqDTO.getFrontImg())
                .setBackImg(workerCertificationAuditAddReqDTO.getBackImg())
                .setCertificationMaterial(workerCertificationAuditAddReqDTO.getCertificationMaterial());
        save(workerCertificationAudit);
    }

    /**
     * 获取拒绝原因
     * @return
     */
    @Override
    public String getRejectReason() {
        WorkerCertificationAudit workerCertificationAudit = lambdaQuery()
                .eq(WorkerCertificationAudit::getServeProviderId, UserContext.currentUserId()).one();
        return workerCertificationAudit.getRejectReason();
    }

    /**
     * 分页查询
     * @param dto
     * @return
     */
    @Override
    public PageResult<WorkerCertificationAudit> page(WorkerCertificationAuditPageQueryReqDTO dto) {
        Page<WorkerCertificationAudit> page = PageUtils.parsePageQuery(dto, WorkerCertificationAudit.class);
        Page<WorkerCertificationAudit> workerCertificationAuditPage = lambdaQuery()
                .eq(dto.getAuditStatus()!= null, WorkerCertificationAudit::getAuditStatus, dto.getAuditStatus())
                .eq(dto.getCertificationStatus()!= null, WorkerCertificationAudit::getCertificationStatus, dto.getCertificationStatus())
                .like(StrUtil.isNotBlank(dto.getName()), WorkerCertificationAudit::getName, dto.getName())
                .like(StrUtil.isNotBlank(dto.getIdCardNo()), WorkerCertificationAudit::getIdCardNo, dto.getIdCardNo())
                .page( page);
        return PageUtils.toPage(workerCertificationAuditPage, WorkerCertificationAudit.class);
    }

    /**
     * 审核
     * @param id
     * @param certificationStatus
     * @param rejectReason
     */
    @Override
    public void audit(Long id, Integer certificationStatus, String rejectReason) {
        lambdaUpdate()
                .set(WorkerCertificationAudit::getAuditStatus, AuditStatusEnum.FINISH.getStatus())
                .set(WorkerCertificationAudit::getCertificationStatus, certificationStatus)
                .set(StrUtil.isNotBlank(rejectReason), WorkerCertificationAudit::getRejectReason, rejectReason)
                .set(WorkerCertificationAudit::getAuditorId, UserContext.currentUserId())
                .set(WorkerCertificationAudit::getAuditorName, UserContext.currentUser().getName())
                .set(WorkerCertificationAudit::getAuditTime, LocalDateTime.now())
                .eq(WorkerCertificationAudit::getId, id)
                .update();
        // 服务人员认证
        WorkerCertificationAudit workerCertificationAudit = getById(id);
        if (workerCertificationAudit.getCertificationStatus() == 2){
            // 认证通过
            WorkerCertification workerCertification = BeanUtil
                    .copyProperties(workerCertificationAudit, WorkerCertification.class);
            //补充信息
            workerCertification.setCertificationTime(LocalDateTime.now());
            workerCertification.setId(workerCertificationAudit.getServeProviderId());
            // 保存机构认证信息
            workerCertificationService.saveOrUpdate(workerCertification);
        }
    }
}
