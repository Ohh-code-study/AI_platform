package cn.ronghuanet.hr.candidate.service;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.hr.candidate.domain.HrCandidate;
import cn.ronghuanet.hr.candidate.mapper.HrCandidateMapper;
import cn.ronghuanet.hr.candidate.query.HrCandidateQuery;
import cn.ronghuanet.hr.employee.domain.HrEmployee;
import cn.ronghuanet.hr.employee.service.HrEmployeeService;
import cn.ronghuanet.hr.offer.domain.HrOffer;
import cn.ronghuanet.hr.offer.mapper.HrOfferMapper;
import cn.ronghuanet.hr.requisition.domain.HrRequisition;
import cn.ronghuanet.hr.requisition.mapper.HrRequisitionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
public class HrCandidateService
        extends BaseServiceImpl<HrCandidate, HrCandidateQuery, HrCandidate, HrCandidateMapper> {

    private final HrEmployeeService employeeService;
    private final HrOfferMapper offerMapper;
    private final HrRequisitionMapper requisitionMapper;

    public HrCandidateService(HrCandidateMapper mapper, SnowflakeIdGenerator idGenerator,
                              HrEmployeeService employeeService, HrOfferMapper offerMapper,
                              HrRequisitionMapper requisitionMapper) {
        super(mapper, idGenerator, HrCandidateQuery::new);
        this.employeeService = employeeService;
        this.offerMapper = offerMapper;
        this.requisitionMapper = requisitionMapper;
    }

    @Override
    protected String entityName() {
        return "候选人";
    }

    @Override
    protected void beforeInsert(HrCandidate candidate) {
        if (candidate.getStage() == null) {
            candidate.setStage("NEW");
        }
        if (candidate.getStatus() == null) {
            candidate.setStatus("ACTIVE");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Long onboard(Long id, Long deptId, Long positionId, LocalDate entryDate, BigDecimal salary) {
        HrCandidate candidate = mapper.selectById(id);
        if (candidate == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "候选人不存在");
        }
        if ("HIRED".equals(candidate.getStage())) {
            throw new BusinessException("候选人已入职");
        }
        HrEmployee employee = new HrEmployee();
        employee.setName(candidate.getName());
        employee.setGender(candidate.getGender());
        employee.setPhone(candidate.getPhone());
        employee.setEmail(candidate.getEmail());
        employee.setDeptId(deptId);
        employee.setPositionId(positionId);
        employee.setHireDate(entryDate == null ? LocalDate.now() : entryDate);
        employee.setEmployStatus("PROBATION");
        employee.setEmployType("FULLTIME");
        employee.setBaseSalary(salary != null ? salary : candidate.getExpectedSalary());
        employee.setSource("offer");
        Long employeeId = employeeService.insert(employee);

        candidate.setStage("HIRED");
        candidate.setStatus("ACTIVE");
        mapper.update(candidate);

        HrOffer offer = offerMapper.selectByCandidate(candidate.getTenantId(), candidate.getId());
        if (offer != null) {
            offer.setStatus("ONBOARDED");
            offerMapper.update(offer);
        }
        if (candidate.getRequisitionId() != null) {
            HrRequisition requisition = requisitionMapper.selectById(candidate.getRequisitionId());
            if (requisition != null) {
                requisition.setHiredCount((requisition.getHiredCount() == null ? 0 : requisition.getHiredCount()) + 1);
                requisitionMapper.update(requisition);
            }
        }
        return employeeId;
    }
}
