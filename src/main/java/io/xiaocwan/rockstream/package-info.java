/**
 * RockStream - StarRocks数据写入框架
 * 
 * <p>这是一个高性能的StarRocks数据写入和缓存框架，支持灵活的数据填充策略和智能缓存优化。
 * 
 * <h2>主要功能模块：</h2>
 * <ul>
 *   <li>{@link io.xiaocwan.rockstream.writer} - 数据写入器模块</li>
 *   <li>{@link io.xiaocwan.rockstream.filler} - 数据填充器模块</li>
 *   <li>{@link io.xiaocwan.rockstream.output} - 输出格式化模块</li>
 *   <li>{@link io.xiaocwan.rockstream.connection} - 数据库连接管理模块</li>
 *   <li>{@link io.xiaocwan.rockstream.json} - JSON处理工具模块</li>
 * </ul>
 * 
 * <h2>快速开始：</h2>
 * <pre>{@code
 * // 简单写入
 * SimpleWriter writer = SimpleWriter.builder()
 *     .db("test_db")
 *     .table("test_table")
 *     .feHost("localhost")
 *     .username("root")
 *     .password("")
 *     .build();
 * 
 * List<Map<String, Object>> rows = Arrays.asList(
 *     Map.of("id", 1, "name", "张三")
 * );
 * writer.invoke((Collection<Object>) (Collection<?>) rows);
 * }</pre>
 * 
 * @author xiaocwan
 * @version 1.0.0
 * @since 2024
 */
package io.xiaocwan.rockstream;
