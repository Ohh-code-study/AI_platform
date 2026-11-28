package cn.ronghuanet.hr.salary.service;

import cn.ronghuanet.basic.BusinessException;
import cn.ronghuanet.basic.R;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import cn.ronghuanet.hr.salary.domain.HrSalary;
import cn.ronghuanet.hr.salary.mapper.HrSalaryMapper;
import cn.ronghuanet.hr.salary.query.HrSalaryQuery;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class HrSalaryService
        extends BaseServiceImpl<HrSalary, HrSalaryQuery, HrSalary, HrSalaryMapper> {

    public HrSalaryService(HrSalaryMapper mapper, SnowflakeIdGenerator idGenerator) {
        super(mapper, idGenerator, HrSalaryQuery::new);
    }

    @Override
    protected String entityName() {
        return "工资单";
    }

    @Transactional(rollbackFor = Exception.class)
    public void pay(Long id) {
        HrSalary salary = mapper.selectById(id);
        if (salary == null) {
            throw new BusinessException(R.NOT_FOUND_CODE, "工资单不存在");
        }
        salary.setStatus("PAID");
        mapper.update(salary);
    }
}
