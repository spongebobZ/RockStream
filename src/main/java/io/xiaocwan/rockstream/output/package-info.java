/**
 * 输出格式化模块
 * 
 * <p>负责将数据格式化并输出到StarRocks，支持Stream Load协议。
 * 
 * <h2>包含的类：</h2>
 * <ul>
 *   <li>{@link io.xiaocwan.rockstream.output.StarRocksOutputFormat} - StarRocks输出格式接口，定义数据输出的统一规范</li>
 *   <li>{@link io.xiaocwan.rockstream.output.StarRocksPipeOutputFormat} - 管道输出格式实现，使用Stream Load方式写入数据</li>
 *   <li>{@link io.xiaocwan.rockstream.output.StreamLoadHeader} - Stream Load请求头定义，封装HTTP请求头信息</li>
 *   <li>{@link io.xiaocwan.rockstream.output.StreamLoadHeaderBuilder} - Stream Load请求头构建器，提供流式API构建请求头</li>
 * </ul>
 * 
 * <h2>工作原理：</h2>
 * <ol>
 *   <li>数据通过StarRocksOutputFormat接口统一处理</li>
 *   <li>StarRocksPipeOutputFormat将数据转换为JSON格式</li>
 *   <li>使用HTTP POST方式调用StarRocks的Stream Load API</li>
 *   <li>StreamLoadHeader配置请求参数（时区、批次大小等）</li>
 * </ol>
 * 
 * @author xiaocwan
 * @see <a href="https://docs.starrocks.io/zh/docs/loading/StreamLoad/">StarRocks Stream Load文档</a>
 */
package io.xiaocwan.rockstream.output;
