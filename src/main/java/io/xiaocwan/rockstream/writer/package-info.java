/**
 * 数据写入器模块
 * 
 * <p>提供多种数据写入策略，支持不同的业务场景需求。
 * 
 * <h2>包含的类：</h2>
 * <ul>
 *   <li>{@link io.xiaocwan.rockstream.writer.SimpleWriter} - 简单批量写入器，适用于完整数据的批量写入</li>
 *   <li>{@link io.xiaocwan.rockstream.writer.FixedWriter} - 固定字段写入器，支持指定字段的部分更新</li>
 *   <li>{@link io.xiaocwan.rockstream.writer.MixWriter} - 智能混合写入器，支持不同字段组合和缓存优化</li>
 *   <li>{@link io.xiaocwan.rockstream.writer.GroupDeliver} - 分组数据分发器，用于数据分组和批次管理</li>
 * </ul>
 * 
 * <h2>选择指南：</h2>
 * <table border="1">
 *   <tr><th>Writer</th><th>使用场景</th></tr>
 *   <tr><td>SimpleWriter</td><td>数据完整，简单批量写入</td></tr>
 *   <tr><td>FixedWriter</td><td>固定字段，部分更新</td></tr>
 *   <tr><td>MixWriter</td><td>字段不固定，需要智能处理和缓存</td></tr>
 * </table>
 * 
 * @author xiaocwan
 * @see io.xiaocwan.rockstream.output
 * @see io.xiaocwan.rockstream.filler
 */
package io.xiaocwan.rockstream.writer;
