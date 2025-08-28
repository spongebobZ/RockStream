package io.xiaocwan.rockstream.connection;

import lombok.extern.slf4j.Slf4j;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 简单的 StarRocks JDBC 连接提供者
 * 支持存算分离架构的单个连接管理
 */
@Slf4j
public class SimpleConnectionProvider {
    
    private final ConnectionConfig config;
    private volatile Connection connection;
    private volatile boolean closed = false;
    
    /**
     * 构造函数
     * @param config 连接配置
     */
    public SimpleConnectionProvider(ConnectionConfig config) {
        this.config = config;
        
        // 加载 MySQL JDBC 驱动
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            log.info("MySQL JDBC 驱动加载成功");
        } catch (ClassNotFoundException e) {
            log.error("MySQL JDBC 驱动加载失败", e);
            throw new RuntimeException("MySQL JDBC 驱动加载失败", e);
        }
    }
    
    /**
     * 获取数据库连接
     * 如果连接不存在或已失效，会自动创建新连接
     * @return 数据库连接
     * @throws SQLException 获取连接失败
     */
    public Connection getConnection() throws SQLException {
        if (closed) {
            throw new SQLException("连接提供者已关闭");
        }
        
        // 检查当前连接是否有效
        if (connection != null && isConnectionValid(connection)) {
            log.debug("复用现有连接");
            return connection;
        }
        
        // 关闭无效连接
        if (connection != null) {
            try {
                connection.close();
                log.debug("关闭无效连接");
            } catch (SQLException e) {
                log.warn("关闭无效连接时发生异常", e);
            }
        }
        
        // 创建新连接
        connection = createConnection();
        log.info("创建新的 StarRocks 连接");
        return connection;
    }
    
    /**
     * 检查连接是否可用
     * @return 连接是否可用
     */
    public boolean isConnected() {
        return connection != null && isConnectionValid(connection) && !closed;
    }
    
    /**
     * 创建新的数据库连接
     * @return 数据库连接
     */
    private Connection createConnection() throws SQLException {
        try {
            String jdbcUrl = config.buildJdbcUrl();
            Properties props = new Properties();
            props.setProperty("user", config.getUsername());
            props.setProperty("password", config.getPassword());
            
            Connection newConnection = DriverManager.getConnection(jdbcUrl, props);
            
            // 设置连接属性
            newConnection.setAutoCommit(true);
            
            log.debug("成功创建 StarRocks 连接: {}", jdbcUrl);
            return newConnection;
            
        } catch (SQLException e) {
            log.error("创建 StarRocks 连接失败: {}", e.getMessage(), e);
            throw e;
        }
    }
    
    /**
     * 检查连接是否有效
     * @param conn 数据库连接
     * @return 连接是否有效
     */
    private boolean isConnectionValid(Connection conn) {
        if (conn == null) {
            return false;
        }
        
        try {
            return !conn.isClosed() && conn.isValid(5); // 5秒超时
        } catch (SQLException e) {
            log.debug("连接有效性检查失败", e);
            return false;
        }
    }
    
    /**
     * 重新连接
     * 强制关闭当前连接并创建新连接
     * @return 新的数据库连接
     * @throws SQLException 重连失败
     */
    public Connection reconnect() throws SQLException {
        log.info("执行重新连接操作");
        
        // 关闭现有连接
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                log.warn("关闭现有连接时发生异常", e);
            }
        }
        
        // 创建新连接
        connection = createConnection();
        log.info("重新连接成功");
        return connection;
    }
    
    /**
     * 获取连接状态信息
     */
    public ConnectionStatus getStatus() {
        return ConnectionStatus.builder()
                .connected(isConnected())
                .closed(closed)
                .host(config.getHost())
                .port(config.getPort())
                .database(config.getDatabase())
                .username(config.getUsername())
                .build();
    }
    
    /**
     * 关闭连接
     */
    public void close() {
        if (closed) {
            return;
        }
        
        closed = true;
        
        if (connection != null) {
            try {
                connection.close();
                log.info("StarRocks 连接已关闭");
            } catch (SQLException e) {
                log.warn("关闭连接时发生异常", e);
            }
            connection = null;
        }
    }
    
    /**
     * 连接状态信息
     */
    @lombok.Data
    @lombok.Builder
    public static class ConnectionStatus {
        private boolean connected;
        private boolean closed;
        private String host;
        private int port;
        private String database;
        private String username;
    }
}
