package cn.ronghuanet.crm.common.context;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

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
