package cn.ronghuanet.basic.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;
import org.springdoc.core.utils.SpringDocUtils;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Knife4j / OpenAPI 配置。
 * 启动后访问 http://127.0.0.1:9000/doc.html
 */
@Configuration
public class Knife4jConfig {

    public Knife4jConfig() {
        // 实际 JSON 中 Long/long 已序列化为字符串，让 Knife4j schema 也按 string 展示
        SpringDocUtils.getConfig().replaceWithClass(Long.class, String.class);
    }

    @Bean
    public OpenAPI platformOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("融华企业平台 API")
                        .description("统一返回 {code, msg, data}；分页返回 {list, total}。"
                                + "Long/long（含所有 ID）以字符串返回，避免 JavaScript 精度丢失。"
                                + "覆盖组织域 10 张表、认证域 10 张表的基础 CRUD；关联表使用 MyBatis 嵌套查询；"
                                + "不包含登录、JWT、权限。")
                        .version("1.0.0")
                        .contact(new Contact().name("ronghuanet")))
                .servers(List.of(new Server().url("http://127.0.0.1:9000").description("本地环境")));
    }
}
