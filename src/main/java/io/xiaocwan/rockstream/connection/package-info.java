/**
 * 数据库连接管理模块
 * 
 * <p>提供StarRocks数据库连接的配置和管理功能，支持存算分离架构。
 * 
 * <h2>包含的类：</h2>
 * <ul>
 *   <li>{@link io.xiaocwan.rockstream.connection.ConnectionConfig} - 连接配置类，封装StarRocks数据库连接参数</li>
 *   <li>{@link io.xiaocwan.rockstream.connection.SimpleConnectionProvider} - 简单连接提供者，管理单个JDBC连接的生命周期</li>
 * </ul>
 * 
 * <h2>配置说明：</h2>
 * <ul>
 *   <li><strong>host:</strong> StarRocks FE节点地址</li>
 *   <li><strong>port:</strong> JDBC查询端口（默认9030）</li>
 *   <li><strong>database:</strong> 目标数据库名称</li>
 *   <li><strong>connectionTimeout:</strong> 连接超时时间（默认30秒）</li>
 *   <li><strong>useSSL:</strong> 是否启用SSL加密连接</li>
 * </ul>
 * 
 * <h2>使用示例：</h2>
 * <pre>{@code
 * ConnectionConfig config = ConnectionConfig.builder()
 *     .host("localhost")
 *     .port(9030)
 *     .database("test_db")
 *     .username("root")
 *     .password("")
 *     .build();
 * 
 * SimpleConnectionProvider provider = new SimpleConnectionProvider(config);
 * Connection conn = provider.getConnection();
 * }</pre>
 * 
 * @author xiaocwan
 * @see java.sql.Connection
 */
package io.xiaocwan.rockstream.connection;
