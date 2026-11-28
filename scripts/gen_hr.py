# -*- coding: utf-8 -*-
"""Generate HR module boilerplate under the platform project."""
import os, re

BASE = r"D:\ai_project\AI_platform\ronghua_enterprise_platform"
JAVA = os.path.join(BASE, "src", "main", "java", "cn", "ronghuanet", "hr")
RES = os.path.join(BASE, "src", "main", "resources", "cn", "ronghuanet", "hr")

TYPE_IMPORTS = {
    "BigDecimal": "java.math.BigDecimal",
    "LocalDate": "java.time.LocalDate",
    "LocalDateTime": "java.time.LocalDateTime",
}

MODULES = [
    dict(key="department", entity="Department", table="hr_department", cn="部门", path="department",
         perm="hr:department", keyword=["dept_name", "dept_code"],
         filters=[("status", "Integer")],
         fields=[("parentId", "Long"), ("ancestors", "String"), ("deptName", "String"), ("deptCode", "String"),
                 ("leaderId", "Long"), ("sort", "Integer"), ("status", "Integer")],
         order="`sort` ASC, `id` ASC", delete=True),
    dict(key="position", entity="Position", table="hr_position", cn="岗位", path="position",
         perm="hr:position", keyword=["position_name", "position_code"],
         filters=[("deptId", "Long"), ("status", "Integer")],
         fields=[("deptId", "Long"), ("positionName", "String"), ("positionCode", "String"),
                 ("positionLevel", "String"), ("jobFamily", "String"), ("headcount", "Integer"),
                 ("status", "Integer"), ("description", "String")],
         order="`id` DESC", delete=True),
    dict(key="employee", entity="Employee", table="hr_employee", cn="员工", path="employee",
         perm="hr:employee", keyword=["emp_no", "name", "phone", "email"],
         filters=[("deptId", "Long"), ("status", "String")],
         fields=[("empNo", "String"), ("name", "String"), ("gender", "String"), ("phone", "String"),
                 ("email", "String"), ("idCard", "String"), ("birthday", "LocalDate"), ("deptId", "Long"),
                 ("positionId", "Long"), ("jobLevel", "String"), ("leaderId", "Long"), ("hireDate", "LocalDate"),
                 ("leaveDate", "LocalDate"), ("employStatus", "String"), ("employType", "String"),
                 ("education", "String"), ("school", "String"), ("major", "String"),
                 ("emergencyContact", "String"), ("emergencyPhone", "String"),
                 ("baseSalary", "BigDecimal"), ("source", "String")],
         order="`id` DESC", delete=True),
    dict(key="contract", entity="Contract", table="hr_contract", cn="合同", path="contract",
         perm="hr:contract", keyword=["contract_no"],
         filters=[("employeeId", "Long"), ("status", "String")],
         fields=[("employeeId", "Long"), ("contractNo", "String"), ("contractType", "String"),
                 ("startDate", "LocalDate"), ("endDate", "LocalDate"), ("signDate", "LocalDate"),
                 ("status", "String"), ("remark", "String")],
         order="`id` DESC", delete=True),
    dict(key="attendance", entity="Attendance", table="hr_attendance", cn="考勤", path="attendance",
         perm="hr:attendance", keyword=["remark"],
         filters=[("employeeId", "Long"), ("status", "String")],
         fields=[("employeeId", "Long"), ("attendanceDate", "LocalDate"), ("checkInTime", "LocalDateTime"),
                 ("checkOutTime", "LocalDateTime"), ("workHours", "BigDecimal"), ("status", "String"),
                 ("remark", "String")],
         order="`attendance_date` DESC, `id` DESC", delete=False),
    dict(key="leave", entity="Leave", table="hr_leave", cn="请假", path="leave",
         perm="hr:leave", keyword=["reason"],
         filters=[("employeeId", "Long"), ("status", "String")],
         fields=[("employeeId", "Long"), ("leaveType", "String"), ("startTime", "LocalDateTime"),
                 ("endTime", "LocalDateTime"), ("duration", "BigDecimal"), ("reason", "String"),
                 ("status", "String"), ("approverId", "Long"), ("approveTime", "LocalDateTime"),
                 ("approveRemark", "String")],
         order="`id` DESC", delete=True),
    dict(key="leavebalance", entity="LeaveBalance", table="hr_leave_balance", cn="假期余额", path="leave/balance",
         perm="hr:leave", keyword=[],
         filters=[("employeeId", "Long"), ("leaveType", "String"), ("year", "Integer")],
         fields=[("employeeId", "Long"), ("leaveType", "String"), ("year", "Integer"),
                 ("totalDays", "BigDecimal"), ("usedDays", "BigDecimal"), ("remainingDays", "BigDecimal")],
         order="`year` DESC, `employee_id` ASC", delete=False),
    dict(key="salary", entity="Salary", table="hr_salary", cn="工资单", path="salary",
         perm="hr:salary", keyword=["salary_month"],
         filters=[("employeeId", "Long"), ("status", "String")],
         fields=[("employeeId", "Long"), ("batchId", "Long"), ("salaryMonth", "String"),
                 ("baseSalary", "BigDecimal"), ("performanceSalary", "BigDecimal"), ("allowance", "BigDecimal"),
                 ("overtimePay", "BigDecimal"), ("deduction", "BigDecimal"), ("socialInsurance", "BigDecimal"),
                 ("housingFund", "BigDecimal"), ("tax", "BigDecimal"), ("netSalary", "BigDecimal"),
                 ("status", "String"), ("remark", "String")],
         order="`salary_month` DESC, `id` DESC", delete=False),
    dict(key="payroll", entity="PayrollBatch", table="hr_payroll_batch", cn="薪酬批次", path="payroll",
         perm="hr:payroll", keyword=["batch_no", "salary_month"],
         filters=[("status", "String")],
         fields=[("batchNo", "String"), ("salaryMonth", "String"), ("status", "String"),
                 ("totalAmount", "BigDecimal"), ("employeeCount", "Integer"),
                 ("confirmTime", "LocalDateTime"), ("payTime", "LocalDateTime")],
         order="`id` DESC", delete=False),
    dict(key="transfer", entity="Transfer", table="hr_transfer", cn="异动", path="transfer",
         perm="hr:transfer", keyword=["reason"],
         filters=[("employeeId", "Long"), ("status", "String")],
         fields=[("employeeId", "Long"), ("transferType", "String"), ("fromDeptId", "Long"), ("toDeptId", "Long"),
                 ("fromPositionId", "Long"), ("toPositionId", "Long"), ("fromJobLevel", "String"),
                 ("toJobLevel", "String"), ("effectiveDate", "LocalDate"), ("reason", "String"),
                 ("status", "String"), ("approverId", "Long"), ("approveTime", "LocalDateTime"),
                 ("approveRemark", "String")],
         order="`id` DESC", delete=True),
    dict(key="resign", entity="Resign", table="hr_resign", cn="离职", path="resign",
         perm="hr:resign", keyword=["reason"],
         filters=[("employeeId", "Long"), ("status", "String")],
         fields=[("employeeId", "Long"), ("resignType", "String"), ("applyDate", "LocalDate"),
                 ("lastWorkDate", "LocalDate"), ("reason", "String"), ("handoverId", "Long"),
                 ("status", "String"), ("approverId", "Long"), ("approveTime", "LocalDateTime"),
                 ("approveRemark", "String")],
         order="`id` DESC", delete=True),
    dict(key="requisition", entity="Requisition", table="hr_job_requisition", cn="招聘需求", path="recruitment/demand",
         perm="hr:recruitment", keyword=["req_no", "job_title"],
         filters=[("status", "String"), ("deptId", "Long")],
         fields=[("reqNo", "String"), ("jobTitle", "String"), ("deptId", "Long"), ("positionId", "Long"),
                 ("headcount", "Integer"), ("hiredCount", "Integer"), ("jobLevel", "String"),
                 ("salaryMin", "BigDecimal"), ("salaryMax", "BigDecimal"), ("workCity", "String"),
                 ("workAddress", "String"), ("jobType", "String"), ("educationReq", "String"),
                 ("experienceReq", "String"), ("jobDesc", "String"), ("requirement", "String"),
                 ("urgency", "String"), ("channelId", "Long"), ("publishDate", "LocalDate"),
                 ("deadline", "LocalDate"), ("status", "String"), ("ownerId", "Long")],
         order="`id` DESC", delete=True),
    dict(key="candidate", entity="Candidate", table="hr_candidate", cn="候选人", path="recruitment/candidate",
         perm="hr:candidate", keyword=["name", "phone", "email"],
         filters=[("requisitionId", "Long"), ("stage", "String"), ("status", "String")],
         fields=[("requisitionId", "Long"), ("name", "String"), ("gender", "String"), ("phone", "String"),
                 ("email", "String"), ("birthday", "LocalDate"), ("education", "String"), ("school", "String"),
                 ("major", "String"), ("workYears", "Integer"), ("currentCompany", "String"),
                 ("currentPosition", "String"), ("expectedSalary", "BigDecimal"), ("resumeUrl", "String"),
                 ("source", "String"), ("channelId", "Long"), ("stage", "String"), ("status", "String"),
                 ("remark", "String")],
         order="`id` DESC", delete=True),
    dict(key="interview", entity="Interview", table="hr_interview", cn="面试", path="recruitment/interview",
         perm="hr:interview", keyword=["interviewer_name", "location"],
         filters=[("candidateId", "Long"), ("status", "String"), ("result", "String")],
         fields=[("candidateId", "Long"), ("requisitionId", "Long"), ("round", "Integer"),
                 ("interviewType", "String"), ("interviewTime", "LocalDateTime"), ("duration", "Integer"),
                 ("interviewerId", "Long"), ("interviewerName", "String"), ("location", "String"),
                 ("result", "String"), ("score", "Integer"), ("feedback", "String"), ("status", "String")],
         order="`interview_time` DESC, `id` DESC", delete=True),
    dict(key="offer", entity="Offer", table="hr_offer", cn="Offer", path="recruitment/offer",
         perm="hr:offer", keyword=["offer_no"],
         filters=[("candidateId", "Long"), ("status", "String")],
         fields=[("candidateId", "Long"), ("requisitionId", "Long"), ("offerNo", "String"),
                 ("positionId", "Long"), ("deptId", "Long"), ("salary", "BigDecimal"),
                 ("probationSalary", "BigDecimal"), ("probationMonths", "Integer"), ("entryDate", "LocalDate"),
                 ("validDate", "LocalDate"), ("status", "String"), ("remark", "String")],
         order="`id` DESC", delete=False),
    dict(key="sync", entity="SyncLog", table="hr_sync_log", cn="同步日志", path="sync",
         perm="hr:sync", keyword=["message"],
         filters=[("status", "String"), ("syncType", "String")],
         fields=[("syncType", "String"), ("bizType", "String"), ("bizId", "Long"), ("status", "String"),
                 ("message", "String"), ("retryCount", "Integer"), ("syncTime", "LocalDateTime")],
         order="`sync_time` DESC", delete=False),
]

def snake(name):
    return re.sub(r"(?<!^)(?=[A-Z])", "_", name).lower()

def java_imports(fields, extra=()):
    imps = set(extra)
    for _, t in fields:
        if t in TYPE_IMPORTS:
            imps.add(TYPE_IMPORTS[t])
    return "".join(f"import {i};\n" for i in sorted(imps))

def gen():
    for m in MODULES:
        key, entity, table, cn, path, perm = m["key"], m["entity"], m["table"], m["cn"], m["path"], m["perm"]
        fields = m["fields"]
        pkg = f"cn.ronghuanet.hr.{key}"
        jdir = os.path.join(JAVA, key)
        mdir = os.path.join(jdir, "domain")
        qdir = os.path.join(jdir, "query")
        mpdir = os.path.join(jdir, "mapper")
        sdir = os.path.join(jdir, "service")
        cdir = os.path.join(jdir, "controller")
        for d in (mdir, qdir, mpdir, sdir, cdir):
            os.makedirs(d, exist_ok=True)

        # domain
        import_lines = java_imports(fields, ["cn.ronghuanet.basic.base.TenantEntity", "lombok.Data"])
        body = "".join(f"    private {t} {n};\n" for n, t in fields)
        domain = f"""package {pkg}.domain;

{import_lines}
@Data
public class Hr{entity} implements TenantEntity {{

    private Long id;
    private Long tenantId;
{body}}}
"""
        open(os.path.join(mdir, f"Hr{entity}.java"), "w", encoding="utf-8").write(domain)

        # query
        filters = m["filters"]
        fbody = "    private Long tenantId;\n" + ("    private String keyword;\n" if m["keyword"] else "")
        for n, t in filters:
            fbody += f"    private {t} {n};\n"
        qimports = set(["cn.ronghuanet.basic.PageQuery", "cn.ronghuanet.basic.base.TenantScopedQuery", "lombok.Data", "lombok.EqualsAndHashCode"])
        for _, t in filters:
            if t in TYPE_IMPORTS:
                qimports.add(TYPE_IMPORTS[t])
        qimp = "".join(f"import {i};\n" for i in sorted(qimports))
        query = f"""package {pkg}.query;

{qimp}
@Data
@EqualsAndHashCode(callSuper = true)
public class Hr{entity}Query extends PageQuery implements TenantScopedQuery {{

{fbody}}}
"""
        open(os.path.join(qdir, f"Hr{entity}Query.java"), "w", encoding="utf-8").write(query)

        # mapper
        mapper = f"""package {pkg}.mapper;

import {pkg}.domain.Hr{entity};
import {pkg}.query.Hr{entity}Query;
import cn.ronghuanet.basic.base.BaseMapper;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface Hr{entity}Mapper extends BaseMapper<Hr{entity}, Hr{entity}Query, Hr{entity}> {{
}}
"""
        open(os.path.join(mpdir, f"Hr{entity}Mapper.java"), "w", encoding="utf-8").write(mapper)

        # XML
        cols = ["id", "tenant_id"] + [snake(n) for n, _ in fields] + ["deleted", "create_time", "update_time"]
        col_list = ", ".join(f"`{c}`" for c in cols)
        vals = ["#{id}", "#{tenantId}"] + [f"#{{{n}}}" for n, _ in fields] + ["0", "NOW()", "NOW()"]
        set_parts = "".join(f'            <if test="{n} != null">`{snake(n)}` = #{{{n}}},</if>\n' for n, _ in fields)
        where_filters = ""
        if m["keyword"]:
            like = " OR ".join([f"`{c}` LIKE CONCAT('%', #{{keyword}}, '%')" for c in m["keyword"]])
            where_filters += f"""        <if test="keyword != null and keyword != ''">
            AND ({like})
        </if>
"""
        for n, t in filters:
            if n == "status":
                where_filters += f"""        <if test="status != null and status != ''">
            AND `status` = #{{status}}
        </if>
"""
            elif n == "employeeId":
                where_filters += f"""        <if test="employeeId != null">
            AND `employee_id` = #{{employeeId}}
        </if>
"""
            elif n == "deptId":
                where_filters += f"""        <if test="deptId != null">
            AND `dept_id` = #{{deptId}}
        </if>
"""
            elif n == "year":
                where_filters += f"""        <if test="year != null">
            AND `year` = #{{year}}
        </if>
"""
            elif n == "syncType":
                where_filters += f"""        <if test="syncType != null and syncType != ''">
            AND `sync_type` = #{{syncType}}
        </if>
"""
            elif n == "leaveType":
                where_filters += f"""        <if test="leaveType != null and leaveType != ''">
            AND `leave_type` = #{{leaveType}}
        </if>
"""
            elif n == "result":
                where_filters += f"""        <if test="result != null and result != ''">
            AND `result` = #{{result}}
        </if>
"""
            elif n == "stage":
                where_filters += f"""        <if test="stage != null and stage != ''">
            AND `stage` = #{{stage}}
        </if>
"""
            elif n == "requisitionId":
                where_filters += f"""        <if test="requisitionId != null">
            AND `requisition_id` = #{{requisitionId}}
        </if>
"""
            elif n == "candidateId":
                where_filters += f"""        <if test="candidateId != null">
            AND `candidate_id` = #{{candidateId}}
        </if>
"""
        xml = f"""<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE mapper PUBLIC "-//mybatis.org//DTD Mapper 3.0//EN"
        "http://mybatis.org/dtd/mybatis-3-mapper.dtd">
<mapper namespace="{pkg}.mapper.Hr{entity}Mapper">

    <sql id="Where">
        AND `tenant_id` = #{{tenantId}} AND `deleted` = 0
{where_filters}    </sql>

    <select id="selectPage" resultType="{pkg}.domain.Hr{entity}">
        SELECT * FROM `{table}`
        <where><include refid="Where"/></where>
        ORDER BY {m["order"]}
        LIMIT #{{offset}}, #{{pageSize}}
    </select>

    <select id="count" resultType="long">
        SELECT COUNT(*) FROM `{table}`
        <where><include refid="Where"/></where>
    </select>

    <select id="selectById" resultType="{pkg}.domain.Hr{entity}">
        SELECT * FROM `{table}` WHERE `id` = #{{id}} AND `deleted` = 0
    </select>

    <insert id="insert">
        INSERT INTO `{table}` ({col_list})
        VALUES ({", ".join(vals)})
    </insert>

    <update id="update">
        UPDATE `{table}`
        <set>
{set_parts}            `update_time` = NOW()
        </set>
        WHERE `id` = #{{id}} AND `tenant_id` = #{{tenantId}} AND `deleted` = 0
    </update>

    <update id="deleteById">
        UPDATE `{table}` SET `deleted` = 1, `update_time` = NOW()
        WHERE `id` = #{{id}} AND `deleted` = 0
    </update>

    <insert id="insertBatch">
        INSERT INTO `{table}` ({col_list}) VALUES
        <foreach collection="list" item="e" separator=",">
            (#{{e.id}}, #{{e.tenantId}}, {", ".join(["#{{e." + n + "}}" for n, _ in fields])}, 0, NOW(), NOW())
        </foreach>
    </insert>

    <update id="deleteBatch">
        UPDATE `{table}` SET `deleted` = 1, `update_time` = NOW()
        WHERE `id` IN
        <foreach collection="ids" item="id" open="(" separator="," close=")">#{{id}}</foreach>
    </update>
</mapper>
"""
        xdir = os.path.join(RES, key, "mapper")
        os.makedirs(xdir, exist_ok=True)
        open(os.path.join(xdir, f"Hr{entity}Mapper.xml"), "w", encoding="utf-8").write(xml)

        # service
        service = f"""package {pkg}.service;

import {pkg}.domain.Hr{entity};
import {pkg}.mapper.Hr{entity}Mapper;
import {pkg}.query.Hr{entity}Query;
import cn.ronghuanet.basic.base.BaseServiceImpl;
import cn.ronghuanet.basic.util.SnowflakeIdGenerator;
import org.springframework.stereotype.Service;

@Service
public class Hr{entity}Service
        extends BaseServiceImpl<Hr{entity}, Hr{entity}Query, Hr{entity}, Hr{entity}Mapper> {{

    public Hr{entity}Service(Hr{entity}Mapper mapper, SnowflakeIdGenerator idGenerator) {{
        super(mapper, idGenerator, Hr{entity}Query::new);
    }}

    @Override
    protected String entityName() {{
        return "{cn}";
    }}
}}
"""
        open(os.path.join(sdir, f"Hr{entity}Service.java"), "w", encoding="utf-8").write(service)

        # controller
        ctrl = f"""package {pkg}.controller;

import {pkg}.domain.Hr{entity};
import {pkg}.query.Hr{entity}Query;
import {pkg}.service.Hr{entity}Service;
import cn.ronghuanet.auth.security.annotation.RequiresPermission;
import cn.ronghuanet.basic.PageResult;
import cn.ronghuanet.basic.R;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@Tag(name = "HR-{cn}")
@RestController
@RequestMapping("/hr/api/{path}")
@RequiredArgsConstructor
public class Hr{entity}Controller {{

    private final Hr{entity}Service service;

    @Operation(summary = "{cn}分页")
    @RequiresPermission("{perm}:list")
    @GetMapping("/page")
    public R<PageResult<Hr{entity}>> page(Hr{entity}Query query) {{
        return R.ok(service.page(query));
    }}

    @Operation(summary = "{cn}详情")
    @RequiresPermission("{perm}:list")
    @GetMapping("/{{id}}")
    public R<Hr{entity}> get(@PathVariable Long id) {{
        return R.ok(service.getById(id));
    }}

    @Operation(summary = "新增{cn}")
    @RequiresPermission("{perm}:create")
    @PostMapping
    public R<Long> create(@RequestBody Hr{entity} entity) {{
        return R.ok(service.insert(entity));
    }}

    @Operation(summary = "修改{cn}")
    @RequiresPermission("{perm}:update")
    @PutMapping("/{{id}}")
    public R<Void> update(@PathVariable Long id, @RequestBody Hr{entity} entity) {{
        entity.setId(id);
        service.update(entity);
        return R.ok();
    }}
"""
        if m["delete"]:
            ctrl += f"""
    @Operation(summary = "删除{cn}")
    @RequiresPermission("{perm}:delete")
    @DeleteMapping("/{{id}}")
    public R<Void> delete(@PathVariable Long id) {{
        service.deleteById(id);
        return R.ok();
    }}
"""
        ctrl += "}\n"
        open(os.path.join(cdir, f"Hr{entity}Controller.java"), "w", encoding="utf-8").write(ctrl)
        print("generated", entity)

if __name__ == "__main__":
    gen()
