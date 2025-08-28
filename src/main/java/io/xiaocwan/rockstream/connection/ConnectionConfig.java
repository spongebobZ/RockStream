package io.xiaocwan.rockstream.connection;

import lombok.Builder;
import lombok.Data;

/**
 * StarRocks 数据库连接配置类
 * 支持存算分离架构的连接参数配置
 */
@Data
@Builder
public class ConnectionConfig {
    
    /**
     * StarRocks FE 节点地址
     */
    private String host;
    
    /**
     * StarRocks 查询端口，默认 9030
     */
    @Builder.Default
    private int port = 9030;
    
    /**
     * 数据库名称
     */
    private String database;
    
    /**
     * 用户名
     */
    private String username;
    
    /**
     * 密码
     */
    private String password;
    
    /**
     * 连接超时时间（毫秒），默认 30 秒
     */
    @Builder.Default
    private int connectionTimeout = 30000;
    
    /**
     * 读取超时时间（毫秒），默认 60 秒
     */
    @Builder.Default
    private int readTimeout = 60000;
    
    /**
     * 是否启用 SSL 连接，默认 false
     */
    @Builder.Default
    private boolean useSSL = false;
    
    /**
     * 字符集编码，默认 UTF-8
     */
    @Builder.Default
    private String characterEncoding = "UTF-8";
    
    /**
     * 构建 JDBC 连接 URL
     */
    public String buildJdbcUrl() {
        StringBuilder url = new StringBuilder();
        url.append("jdbc:mysql://")
           .append(host)
           .append(":")
           .append(port)
           .append("/")
           .append(database);
        
        // 添加连接参数
        url.append("?useUnicode=true")
           .append("&characterEncoding=").append(characterEncoding)
           .append("&useSSL=").append(useSSL)
           .append("&allowPublicKeyRetrieval=true")
           .append("&serverTimezone=Asia/Shanghai")
           .append("&connectTimeout=").append(connectionTimeout)
           .append("&socketTimeout=").append(readTimeout);
        
        return url.toString();
    }
}
