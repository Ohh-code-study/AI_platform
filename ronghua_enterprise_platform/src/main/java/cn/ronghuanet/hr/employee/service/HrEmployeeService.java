package cn.ronghuanet.hr.employee.service;

import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.hr.employee.domain.HrEmployee;
import cn.ronghuanet.hr.employee.mapper.HrEmployeeMapper;
import cn.ronghuanet.hr.employee.query.HrEmployeeQuery;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

@Service
public class HrEmployeeService
        extends BaseServiceImpl<HrEmployee, HrEmployeeQuery, HrEmployee, HrEmployeeMapper> {

    public HrEmployeeService(HrEmployeeMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, HrEmployeeQuery::new);
    }

    @Override
    protected String entityName() {
        return "员工";
    }

    @Override
    protected void beforeInsert(HrEmployee employee) {
        if (!StringUtils.hasText(employee.getEmpNo())) {
            employee.setEmpNo("HRE" + LocalDate.now().format(DateTimeFormatter.BASIC_ISO_DATE)
                    + String.format("%04d", ThreadLocalRandom.current().nextInt(10000)));
        }
        if (!StringUtils.hasText(employee.getEmployStatus())) {
            employee.setEmployStatus("ACTIVE");
        }
        if (employee.getHireDate() == null) {
            employee.setHireDate(LocalDate.now());
        }
        if (!StringUtils.hasText(employee.getSource())) {
            employee.setSource("local");
        }
    }

    @Override
    protected void afterPage(List<HrEmployee> list) {
        list.forEach(this::mask);
    }

    @Override
    protected void afterGet(HrEmployee employee) {
        mask(employee);
    }

    private void mask(HrEmployee employee) {
        String phone = employee.getPhone();
        if (phone != null && phone.length() >= 7) {
            employee.setPhone(phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4));
        }
        String idCard = employee.getIdCard();
        if (idCard != null && idCard.length() >= 10) {
            employee.setIdCard(idCard.substring(0, 6) + "********" + idCard.substring(idCard.length() - 4));
        }
    }
}
