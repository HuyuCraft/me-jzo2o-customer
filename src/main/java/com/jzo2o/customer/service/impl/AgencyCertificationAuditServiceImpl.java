package com.jzo2o.customer.service.impl;

import cn.hutool.core.bean.BeanUtil;
import cn.hutool.core.util.StrUtil;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.jzo2o.common.model.PageResult;
import com.jzo2o.common.utils.UserContext;
import com.jzo2o.customer.enums.AuditStatusEnum;
import com.jzo2o.customer.mapper.AgencyCertificationAuditMapper;
import com.jzo2o.customer.model.domain.AgencyCertification;
import com.jzo2o.customer.model.domain.AgencyCertificationAudit;
import com.jzo2o.customer.model.dto.request.AgencyCertificationAuditAddReqDTO;
import com.jzo2o.customer.model.dto.request.AgencyCertificationAuditPageQueryReqDTO;
import com.jzo2o.customer.service.IAgencyCertificationAuditService;
import com.jzo2o.customer.service.IAgencyCertificationService;
import com.jzo2o.mysql.utils.PageUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.time.LocalDateTime;

/**
 * <p>
 * 机构认证信息表 服务实现类
 * </p>
 *
 * @author itcast
 * @since 2023-09-06
 */
@Service
public class AgencyCertificationAuditServiceImpl extends ServiceImpl<AgencyCertificationAuditMapper, AgencyCertificationAudit> implements IAgencyCertificationAuditService {
    @Resource
    private IAgencyCertificationService agencyCertificationService;

    @Override
    public String getRejectReason() {
        AgencyCertificationAudit agencyCertificationAudit = lambdaQuery()
                .eq(AgencyCertificationAudit::getServeProviderId, UserContext.currentUserId()).one();
        return agencyCertificationAudit.getRejectReason();
    }

    @Override
    public void add(AgencyCertificationAuditAddReqDTO agencyCertificationAuditAddReqDTO) {
        // 设置机构id
        if (agencyCertificationAuditAddReqDTO.getServeProviderId() == null){
            agencyCertificationAuditAddReqDTO.setServeProviderId(UserContext.currentUserId());
        }
        AgencyCertificationAudit agencyCertificationAudit = new AgencyCertificationAudit()
                .setServeProviderId(agencyCertificationAuditAddReqDTO.getServeProviderId())
                .setName(agencyCertificationAuditAddReqDTO.getName())
                .setIdNumber(agencyCertificationAuditAddReqDTO.getIdNumber())
                .setLegalPersonName(agencyCertificationAuditAddReqDTO.getLegalPersonName())
                .setLegalPersonIdCardNo(agencyCertificationAuditAddReqDTO.getLegalPersonIdCardNo())
                .setBusinessLicense(agencyCertificationAuditAddReqDTO.getBusinessLicense());
        save(agencyCertificationAudit);
    }

    /**
     * 分页查询
     * @param dto
     * @return
     */
    @Override
    public PageResult<AgencyCertificationAudit> page(AgencyCertificationAuditPageQueryReqDTO dto) {
        Page<AgencyCertificationAudit> page = PageUtils.parsePageQuery(dto, AgencyCertificationAudit.class);
        Page<AgencyCertificationAudit> agencyCertificationAuditPage = lambdaQuery()
                .eq(dto.getAuditStatus()!= null, AgencyCertificationAudit::getAuditStatus, dto.getAuditStatus())
                .eq(dto.getCertificationStatus()!= null, AgencyCertificationAudit::getCertificationStatus, dto.getCertificationStatus())
                .like(StrUtil.isNotBlank(dto.getName()), AgencyCertificationAudit::getName, dto.getName())
                .like(StrUtil.isNotBlank(dto.getLegalPersonName()), AgencyCertificationAudit::getLegalPersonName, dto.getLegalPersonName())
                .page( page);
        return PageUtils.toPage(agencyCertificationAuditPage, AgencyCertificationAudit.class);
    }

    /**
     * 审核
     * @param id
     * @param certificationStatus
     * @param rejectReason
     */
    @Transactional
    @Override
    public void audit(Long id, Integer certificationStatus, String rejectReason) {
        lambdaUpdate()
                .set(AgencyCertificationAudit::getAuditStatus, AuditStatusEnum.FINISH.getStatus())
                .set(AgencyCertificationAudit::getCertificationStatus, certificationStatus)
                .set(StrUtil.isNotBlank(rejectReason), AgencyCertificationAudit::getRejectReason, rejectReason)
                .set(AgencyCertificationAudit::getAuditorId, UserContext.currentUserId())
                .set(AgencyCertificationAudit::getAuditorName, UserContext.currentUser().getName())
                .set(AgencyCertificationAudit::getAuditTime, LocalDateTime.now())
                .eq(AgencyCertificationAudit::getId, id)
                .update();
        AgencyCertificationAudit agencyCertificationAudit = getById(id);
        if (agencyCertificationAudit.getCertificationStatus() == 2){
            // 认证通过
            AgencyCertification agencyCertification = BeanUtil
                    .copyProperties(agencyCertificationAudit, AgencyCertification.class);
            //补充信息
            agencyCertification.setCertificationTime(LocalDateTime.now());
            agencyCertification.setId(agencyCertificationAudit.getServeProviderId());
            // 保存机构认证信息
            agencyCertificationService.saveOrUpdate(agencyCertification);
        }
    }
}
