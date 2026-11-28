package cn.ronghuanet.auth.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * 启动时尝试扫描平台应用（appId=1）的权限码；失败只打日志，不阻断业务启动。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PermissionScanRunner implements ApplicationRunner {

    private static final long PLATFORM_ADMIN_APP_ID = 1L;

    private final PermissionScanService permissionScanService;

    @Override
    public void run(ApplicationArguments args) {
        try {
            permissionScanService.scan(PLATFORM_ADMIN_APP_ID);
        } catch (Exception e) {
            log.warn("启动时权限扫描失败（不阻断启动）：{}", e.getMessage());
        }
    }
}
