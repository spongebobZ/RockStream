/**
 * JSON处理工具模块
 * 
 * <p>提供JSON序列化和反序列化的工具类，用于数据格式转换。
 * 
 * <h2>包含的类：</h2>
 * <ul>
 *   <li>{@link io.xiaocwan.rockstream.json.JsonUtil} - JSON工具类，提供对象与JSON字符串互转功能</li>
 * </ul>
 * 
 * <h2>主要功能：</h2>
 * <ul>
 *   <li>Java对象序列化为JSON字符串</li>
 *   <li>JSON字符串反序列化为Java对象</li>
 *   <li>Map/List等集合类型的JSON转换</li>
 *   <li>处理日期时间格式</li>
 * </ul>
 * 
 * <h2>使用场景：</h2>
 * <ul>
 *   <li>数据写入StarRocks前的格式转换</li>
 *   <li>复杂对象的序列化处理</li>
 *   <li>HTTP请求数据的格式化</li>
 * </ul>
 * 
 * @author xiaocwan
 * @see com.fasterxml.jackson.databind.ObjectMapper
 */
package io.xiaocwan.rockstream.json;
