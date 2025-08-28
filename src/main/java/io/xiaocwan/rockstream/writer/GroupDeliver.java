package io.xiaocwan.rockstream.writer;

import lombok.Getter;

import java.util.*;

public class GroupDeliver {
    private final float SIZE_THRESHOLD;
    @Getter
    private List<Collection<Map<String, Object>>> sameGroups;
    @Getter
    private Collection<Map<String, Object>> diffGroup;

    public GroupDeliver(float sizeThreshold) {
        SIZE_THRESHOLD = sizeThreshold;
    }

    public void deliver(Collection<Map<String, Object>> rows) {
        this.sameGroups = findSameGroups(rows);
        this.diffGroup = rows;
    }

    /**
     * 寻找相同字段的行
     * @param rows
     * @return
     */
    private List<Collection<Map<String, Object>>> findSameGroups(Collection<Map<String, Object>> rows) {
        // 使用Map来存储不同key组合对应的行列表
        Map<Set<String>, Collection<Map<String, Object>>> keyToRowsMap = new HashMap<>();
        
        // 第一遍遍历：收集所有行并按key分组
        for (Map<String, Object> row : rows) {
            Set<String> keys = row.keySet();
            keyToRowsMap.computeIfAbsent(keys, k -> new ArrayList<>()).add(row);
        }
        
        // 第二遍遍历：只移除那些有多个相同key的行
        Iterator<Map<String, Object>> iterator = rows.iterator();
        while (iterator.hasNext()) {
            Map<String, Object> row = iterator.next();
            Set<String> keys = row.keySet();

           if(!keyToRowsMap.containsKey(keys)) {
                continue;
           }
            
            // 只有当该key组合对应多个row时，才从原始集合中移除
            if (keyToRowsMap.get(keys).size() > 1 && (float) keyToRowsMap.get(keys).size() / rows.size() >= SIZE_THRESHOLD) {
                iterator.remove();
            } else {
                // 否则从map中移除
                keyToRowsMap.remove(keys);
            }
        }
        
        // 返回那些有多个row且达到分组阈值的分组
        return new ArrayList<>(keyToRowsMap.values());
    }
}
