package com.xiaocwan.connection;

import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * SimpleConnectionProvider 使用示例
 * 演示如何在 StarRocks 存算分离架构下使用连接提供者
 */
@Slf4j
public class ConnectionProviderExample {
    
    private final SimpleConnectionProvider connectionProvider;
    
    public ConnectionProviderExample() {
        // 创建连接配置
        ConnectionConfig config = ConnectionConfig.builder()
                .host("127.0.0.1")           // StarRocks FE 节点地址
                .port(9030)                   // 查询端口
                .database("test_db")          // 数据库名称
                .username("root")             // 用户名
                .password("")                 // 密码
                .connectionTimeout(30000)     // 连接超时30秒
                .readTimeout(60000)           // 读取超时60秒
                .build();
        
        // 创建连接提供者
        this.connectionProvider = new SimpleConnectionProvider(config);
    }
    
    /**
     * 演示基本查询操作
     */
    public void demonstrateBasicQuery() {
        try {
            // 获取连接
            Connection connection = connectionProvider.getConnection();
            log.info("获取数据库连接成功");
            
            // 执行查询
            String sql = "SELECT DATABASE(), VERSION(), NOW()";
            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    log.info("当前数据库: {}", rs.getString(1));
                    log.info("StarRocks 版本: {}", rs.getString(2));
                    log.info("当前时间: {}", rs.getString(3));
                }
            }
            
        } catch (SQLException e) {
            log.error("执行查询时发生异常", e);
        }
    }
    
    /**
     * 演示表操作
     */
    public void demonstrateTableOperations() {
        try {
            Connection connection = connectionProvider.getConnection();
            
            // 创建测试表
            String createTableSql = "CREATE TABLE IF NOT EXISTS test_table (" +
                    "id BIGINT NOT NULL, " +
                    "name VARCHAR(100), " +
                    "create_time DATETIME DEFAULT CURRENT_TIMESTAMP" +
                    ") DISTRIBUTED BY HASH(id) BUCKETS 8";
                
            try (PreparedStatement stmt = connection.prepareStatement(createTableSql)) {
                stmt.executeUpdate();
                log.info("创建测试表成功");
            }
            
            // 插入测试数据
            String insertSql = "INSERT INTO test_table (id, name) VALUES (?, ?)";
            try (PreparedStatement stmt = connection.prepareStatement(insertSql)) {
                for (int i = 1; i <= 5; i++) {
                    stmt.setLong(1, i);
                    stmt.setString(2, "测试用户" + i);
                    stmt.addBatch();
                }
                int[] results = stmt.executeBatch();
                log.info("批量插入数据完成，影响行数: {}", results.length);
            }
            
            // 查询数据
            String selectSql = "SELECT * FROM test_table ORDER BY id";
            try (PreparedStatement stmt = connection.prepareStatement(selectSql);
                 ResultSet rs = stmt.executeQuery()) {
                
                log.info("查询结果:");
                while (rs.next()) {
                    log.info("ID: {}, 姓名: {}, 创建时间: {}", 
                            rs.getLong("id"), 
                            rs.getString("name"), 
                            rs.getTimestamp("create_time"));
                }
            }
            
        } catch (SQLException e) {
            log.error("执行表操作时发生异常", e);
        }
    }
    
    /**
     * 演示连接状态监控
     */
    public void demonstrateConnectionMonitoring() {
        // 获取连接状态
        SimpleConnectionProvider.ConnectionStatus status = connectionProvider.getStatus();
        
        log.info("=== 连接状态信息 ===");
        log.info("是否已连接: {}", status.isConnected());
        log.info("是否已关闭: {}", status.isClosed());
        log.info("主机地址: {}", status.getHost());
        log.info("端口: {}", status.getPort());
        log.info("数据库: {}", status.getDatabase());
        log.info("用户名: {}", status.getUsername());
    }
    
    /**
     * 演示重新连接功能
     */
    public void demonstrateReconnect() {
        try {
            log.info("演示重新连接功能");
            
            // 获取初始连接
            connectionProvider.getConnection();
            log.info("初始连接获取成功");
            
            // 强制重新连接
            Connection connection = connectionProvider.reconnect();
            log.info("重新连接成功");
            
            // 验证连接是否可用
            String sql = "SELECT 'reconnect test' as message";
            try (PreparedStatement stmt = connection.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                
                if (rs.next()) {
                    log.info("重连后连接验证成功: {}", rs.getString("message"));
                }
            }
            
        } catch (SQLException e) {
            log.error("重新连接演示时发生异常", e);
        }
    }
    
    /**
     * 演示资源清理
     */
    public void cleanup() {
        connectionProvider.close();
        log.info("连接已关闭，资源清理完成");
    }
    
    /**
     * 主函数演示完整使用流程
     */
    public static void main(String[] args) {
        ConnectionProviderExample example = new ConnectionProviderExample();
        
        try {
            // 基本查询
            example.demonstrateBasicQuery();
            
            // 表操作
            example.demonstrateTableOperations();
            
            // 连接状态监控
            example.demonstrateConnectionMonitoring();
            
            // 重新连接演示
            example.demonstrateReconnect();
            
        } catch (Exception e) {
            log.error("演示过程中发生异常", e);
        } finally {
            // 清理资源
            example.cleanup();
        }
    }
}
