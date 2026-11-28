package cn.ronghuanet.hr.offer.service;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.hr.candidate.domain.HrCandidate;
import cn.ronghuanet.hr.candidate.mapper.HrCandidateMapper;
import cn.ronghuanet.hr.employee.domain.HrEmployee;
import cn.ronghuanet.hr.employee.service.HrEmployeeService;
import cn.ronghuanet.hr.offer.domain.HrOffer;
import cn.ronghuanet.hr.offer.mapper.HrOfferMapper;
import cn.ronghuanet.hr.offer.query.HrOfferQuery;
import cn.ronghuanet.hr.requisition.domain.HrRequisition;
import cn.ronghuanet.hr.requisition.mapper.HrRequisitionMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class HrOfferService
        extends BaseServiceImpl<HrOffer, HrOfferQuery, HrOffer, HrOfferMapper> {

    private final HrEmployeeService employeeService;
    private final HrCandidateMapper candidateMapper;
    private final HrRequisitionMapper requisitionMapper;

    public HrOfferService(HrOfferMapper mapper, SnowflakeIdGenerator idGenerator,
                          HrEmployeeService employeeService, HrCandidateMapper candidateMapper,
                          HrRequisitionMapper requisitionMapper) {
        super(mapper, idGenerator, HrOfferQuery::new);
        this.employeeService = employeeService;
        this.candidateMapper = candidateMapper;
        this.requisitionMapper = requisitionMapper;
    }

    @Override
    protected String entityName() {
        return "Offer";
    }

    @Override
    protected void beforeInsert(HrOffer offer) {
        if (!StringUtils.hasText(offer.getOfferNo())) {
            offer.setOfferNo("OFF" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                    + String.format("%04d", ThreadLocalRandom.current().nextInt(10000)));
        }
        if (!StringUtils.hasText(offer.getStatus())) {
            offer.setStatus("DRAFT");
        }
    }

    @Transactional(rollbackFor = Exception.class)
    public Long onboard(Long id) {
        HrOffer offer = mapper.selectById(id);
        if (offer == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "Offer 不存在");
        }
        HrCandidate candidate = candidateMapper.selectById(offer.getCandidateId());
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
        employee.setDeptId(offer.getDeptId());
        employee.setPositionId(offer.getPositionId());
        employee.setHireDate(offer.getEntryDate() == null ? LocalDate.now() : offer.getEntryDate());
        employee.setEmployStatus("PROBATION");
        employee.setEmployType("FULLTIME");
        employee.setBaseSalary(offer.getSalary());
        employee.setSource("offer");
        Long employeeId = employeeService.insert(employee);

        candidate.setStage("HIRED");
        candidateMapper.update(candidate);
        offer.setStatus("ONBOARDED");
        mapper.update(offer);

        if (offer.getRequisitionId() != null) {
            HrRequisition requisition = requisitionMapper.selectById(offer.getRequisitionId());
            if (requisition != null) {
                requisition.setHiredCount((requisition.getHiredCount() == null ? 0 : requisition.getHiredCount()) + 1);
                requisitionMapper.update(requisition);
            }
        }
        return employeeId;
    }
}
