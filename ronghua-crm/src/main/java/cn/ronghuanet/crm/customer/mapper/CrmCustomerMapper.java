package cn.ronghuanet.crm.customer.mapper;

import cn.ronghuanet.crm.customer.domain.CrmCustomer;
import cn.ronghuanet.crm.customer.query.CrmCustomerQuery;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface CrmCustomerMapper {

    List<CrmCustomer> selectPage(@Param("q") CrmCustomerQuery query,
                                 @Param("tenantId") Long tenantId,
                                 @Param("userId") Long userId,
                                 @Param("dataScope") int dataScope,
                                 @Param("deptId") Long deptId,
                                 @Param("deptIds") List<Long> deptIds);

    long count(@Param("q") CrmCustomerQuery query,
               @Param("tenantId") Long tenantId,
               @Param("userId") Long userId,
               @Param("dataScope") int dataScope,
               @Param("deptId") Long deptId,
               @Param("deptIds") List<Long> deptIds);

    CrmCustomer selectById(@Param("id") Long id, @Param("tenantId") Long tenantId);

    int insertOrgUser(@Param("userId") Long userId,
                      @Param("username") String username,
                      @Param("nickname") String nickname,
                      @Param("phone") String phone,
                      @Param("email") String email);

    int insertOrgCustomer(@Param("customerId") Long customerId,
                          @Param("userId") Long userId,
                          @Param("gender") Integer gender,
                          @Param("city") String city);

    int updateOrgUser(@Param("userId") Long userId,
                      @Param("nickname") String nickname,
                      @Param("phone") String phone,
                      @Param("email") String email);

    int updateOrgCustomer(@Param("customerId") Long customerId,
                          @Param("gender") Integer gender,
                          @Param("city") String city);

    int insertExt(@Param("id") Long id,
                  @Param("tenantId") Long tenantId,
                  @Param("customerId") Long customerId,
                  @Param("ownerId") Long ownerId,
                  @Param("deptId") Long deptId,
                  @Param("tags") String tags,
                  @Param("poolStatus") String poolStatus,
                  @Param("creditLimit") java.math.BigDecimal creditLimit,
                  @Param("paymentTerms") String paymentTerms,
                  @Param("remark") String remark);

    int updateExt(@Param("customerId") Long customerId,
                  @Param("tenantId") Long tenantId,
                  @Param("ownerId") Long ownerId,
                  @Param("deptId") Long deptId,
                  @Param("tags") String tags,
                  @Param("creditLimit") java.math.BigDecimal creditLimit,
                  @Param("paymentTerms") String paymentTerms,
                  @Param("remark") String remark);

    int deleteExt(@Param("customerId") Long customerId, @Param("tenantId") Long tenantId);
}
