package cn.ronghuanet.basic.context;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 网关验牌后透传到业务的当前登录用户。
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginUser {

    private Long userId;
    private Long tenantId;
    private String username;
    private String realm;
    private String clientId;
    private String sid;
}
