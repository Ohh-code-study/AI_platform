package cn.ronghuanet.hr.payroll.service;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.hr.payroll.domain.HrPayrollBatch;
import cn.ronghuanet.hr.payroll.mapper.HrPayrollBatchMapper;
import cn.ronghuanet.hr.payroll.query.HrPayrollBatchQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class HrPayrollBatchService
        extends BaseServiceImpl<HrPayrollBatch, HrPayrollBatchQuery, HrPayrollBatch, HrPayrollBatchMapper> {

    public HrPayrollBatchService(HrPayrollBatchMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, HrPayrollBatchQuery::new);
    }

    @Override
    protected String entityName() {
        return "薪酬批次";
    }

    @Transactional(rollbackFor = Exception.class)
    public void confirm(Long id) {
        HrPayrollBatch batch = mapper.selectById(id);
        if (batch == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "薪酬批次不存在");
        }
        batch.setStatus("CONFIRMED");
        batch.setConfirmTime(LocalDateTime.now());
        mapper.update(batch);
    }

    @Transactional(rollbackFor = Exception.class)
    public void pay(Long id) {
        HrPayrollBatch batch = mapper.selectById(id);
        if (batch == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "薪酬批次不存在");
        }
        if (!"CONFIRMED".equals(batch.getStatus())) {
            throw new BusinessException("请先确认批次再发放");
        }
        batch.setStatus("PAID");
        batch.setPayTime(LocalDateTime.now());
        mapper.update(batch);
    }
}
