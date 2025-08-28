# StarRocks Writer 使用指南

## SimpleWriter - 简单批量写入
```java
// 创建writer
SimpleWriter writer = new SimpleWriter(
    "database_name", // 数据库名
    "table_name",    // 表名
    "fe-host",       // FE节点地址
    8030,            // Load端口
    "username",      // 用户名
    "password",      // 密码
    "Asia/Shanghai"  // 时区
);

// 准备数据
List<Map<String, Object>> rows = Arrays.asList(
    Map.of("id", 1, "name", "张三", "age", 25),
    Map.of("id", 2, "name", "李四", "age", 30)
);

// 写入数据
writer.invoke(rows);
```

## FixedWriter - 固定字段部分更新
```java
// 定义要更新的字段（必须包含主键）
Set<String> partialColumns = Set.of("id", "name", "status");

// 创建writer
FixedWriter writer = new FixedWriter(
    "database_name", // 数据库名
    "table_name",    // 表名
    "fe-host",       // FE节点地址
    8030,            // Load端口
    "username",      // 用户名
    "password",      // 密码
    "Asia/Shanghai", // 时区
    partialColumns   // 要更新的字段
);

// 准备部分字段数据
List<Map<String, Object>> rows = Arrays.asList(
    Map.of("id", 1, "name", "张三新", "status", "active"),
    Map.of("id", 2, "status", "inactive") // 只更新status
);

// 写入数据
writer.invoke(rows);
```

## MixWriter - 智能混合写入

### 单主键场景
```java
// 创建writer
MixWriter writer = MixWriter.builder()
    .db("database_name")           // 数据库名
    .table("table_name")           // 表名
    .primaryKeys(Set.of("id"))     // 单主键字段
    .feHost("fe-host")             // FE节点地址
    .loadPort(8030)                // Load端口
    .jdbcPort(9030)                // JDBC端口
    .username("username")          // 用户名
    .password("password")          // 密码
    .zoneId("Asia/Shanghai")       // 时区
    .enableCache(true)             // 启用缓存
    .cacheTtl(600)                // 缓存10分钟
    .build();

// 准备混合结构数据
List<Map<String, Object>> rows = Arrays.asList(
    Map.of("id", 1, "name", "张三"),        // 只有部分字段
    Map.of("id", 2, "age", 25),            // 不同的字段组合
    Map.of("id", 3, "name", "王五", "age", 30) // 完整字段
);

// 写入数据
writer.invoke(rows);
```

### 多主键场景
```java
// 创建writer - 复合主键
MixWriter writer = MixWriter.builder()
    .db("database_name")
    .table("table_name")
    .primaryKeys(Set.of("user_id", "product_id"))  // 多主键字段
    .feHost("fe-host")
    .loadPort(8030)
    .jdbcPort(9030)
    .username("username")
    .password("password")
    .zoneId("Asia/Shanghai")
    .enableCache(true)
    .cacheTtl(300)
    .build();

// 准备数据
List<Map<String, Object>> rows = Arrays.asList(
    Map.of("user_id", 1001, "product_id", 2001, "quantity", 5),
    Map.of("user_id", 1002, "product_id", 2002, "price", 99.9),
    Map.of("user_id", 1001, "product_id", 2003, "quantity", 2, "price", 159.0)
);

// 写入数据
writer.invoke(rows);
```

## 选择指南

| Writer | 使用场景 |
|--------|----------|
| `SimpleWriter` | 数据完整，简单批量写入 |
| `FixedWriter` | 固定字段，部分更新 |
| `MixWriter` | 字段不固定，需要智能处理和缓存 |
