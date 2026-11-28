# -*- coding: utf-8 -*-
"""Patch generated HR code with custom business logic."""
import io, os

BASE = r"D:\ai_project\AI_platform\ronghua_enterprise_platform"
J = os.path.join(BASE, "src", "main", "java", "cn", "ronghuanet", "hr")
R = os.path.join(BASE, "src", "main", "resources", "cn", "ronghuanet", "hr")

def read(p):
    return io.open(p, encoding="utf-8").read()

def write(p, s):
    io.open(p, "w", encoding="utf-8").write(s)

# 1. Employee query: status -> employStatus
p = os.path.join(J, "employee", "query", "HrEmployeeQuery.java")
s = read(p).replace("private String status;", "private String employStatus;")
write(p, s)
p = os.path.join(R, "employee", "mapper", "HrEmployeeMapper.xml")
s = read(p).replace('''        <if test="status != null and status != ''">
            AND `status` = #{status}
        </if>''', '''        <if test="employStatus != null and employStatus != ''">
            AND `employ_status` = #{employStatus}
        </if>''')
write(p, s)

# 2. department/position Integer status condition
for mod, ent in (("department", "Department"), ("position", "Position")):
    p = os.path.join(R, mod, "mapper", f"Hr{ent}Mapper.xml")
    s = read(p).replace('''<if test="status != null and status != ''">''', '''<if test="status != null">''')
    write(p, s)

# 3. department domain children
p = os.path.join(J, "department", "domain", "HrDepartment.java")
s = read(p)
s = s.replace("import lombok.Data;", "import lombok.Data;\n\nimport java.util.List;")
s = s.replace("    private Integer status;\n}", "    private Integer status;\n    private List<HrDepartment> children;\n}")
write(p, s)

# 4. department mapper custom
p = os.path.join(J, "department", "mapper", "HrDepartmentMapper.java")
s = read(p).replace("public interface HrDepartmentMapper extends BaseMapper<HrDepartment, HrDepartmentQuery, HrDepartment> {\n}",
"""public interface HrDepartmentMapper extends BaseMapper<HrDepartment, HrDepartmentQuery, HrDepartment> {

    java.util.List<HrDepartment> selectAll(@org.apache.ibatis.annotations.Param("tenantId") Long tenantId);

    long countChildren(@org.apache.ibatis.annotations.Param("parentId") Long parentId);
}""")
write(p, s)
p = os.path.join(R, "department", "mapper", "HrDepartmentMapper.xml")
s = read(p).replace("</mapper>", """
    <select id="selectAll" resultType="cn.ronghuanet.hr.department.domain.HrDepartment">
        SELECT * FROM `hr_department`
        WHERE `tenant_id` = #{tenantId} AND `deleted` = 0
        ORDER BY `sort` ASC, `id` ASC
    </select>

    <select id="countChildren" resultType="long">
        SELECT COUNT(*) FROM `hr_department` WHERE `parent_id` = #{parentId} AND `deleted` = 0
    </select>
</mapper>""")
write(p, s)

# 5. employee mapper countByDept
p = os.path.join(J, "employee", "mapper", "HrEmployeeMapper.java")
s = read(p).replace("public interface HrEmployeeMapper extends BaseMapper<HrEmployee, HrEmployeeQuery, HrEmployee> {\n}",
"""public interface HrEmployeeMapper extends BaseMapper<HrEmployee, HrEmployeeQuery, HrEmployee> {

    long countByDept(@org.apache.ibatis.annotations.Param("deptId") Long deptId);
}""")
write(p, s)
p = os.path.join(R, "employee", "mapper", "HrEmployeeMapper.xml")
s = read(p).replace("</mapper>", """
    <select id="countByDept" resultType="long">
        SELECT COUNT(*) FROM `hr_employee` WHERE `dept_id` = #{deptId} AND `deleted` = 0
    </select>
</mapper>""")
write(p, s)

# 6. leave balance mapper selectByEmployee
p = os.path.join(J, "leavebalance", "mapper", "HrLeaveBalanceMapper.java")
s = read(p).replace("public interface HrLeaveBalanceMapper extends BaseMapper<HrLeaveBalance, HrLeaveBalanceQuery, HrLeaveBalance> {\n}",
"""public interface HrLeaveBalanceMapper extends BaseMapper<HrLeaveBalance, HrLeaveBalanceQuery, HrLeaveBalance> {

    HrLeaveBalance selectByEmployee(@org.apache.ibatis.annotations.Param("tenantId") Long tenantId,
                                    @org.apache.ibatis.annotations.Param("employeeId") Long employeeId,
                                    @org.apache.ibatis.annotations.Param("leaveType") String leaveType,
                                    @org.apache.ibatis.annotations.Param("year") Integer year);
}""")
write(p, s)
p = os.path.join(R, "leavebalance", "mapper", "HrLeaveBalanceMapper.xml")
s = read(p).replace("</mapper>", """
    <select id="selectByEmployee" resultType="cn.ronghuanet.hr.leavebalance.domain.HrLeaveBalance">
        SELECT * FROM `hr_leave_balance`
        WHERE `tenant_id` = #{tenantId} AND `employee_id` = #{employeeId}
          AND `leave_type` = #{leaveType} AND `year` = #{year} AND `deleted` = 0
        LIMIT 1
    </select>
</mapper>""")
write(p, s)

print("patched generated files")
