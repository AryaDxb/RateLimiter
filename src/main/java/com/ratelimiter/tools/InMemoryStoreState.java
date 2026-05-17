package main.java.com.ratelimiter.tools;

import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;

public class InMemoryStoreState implements StoreState {
    private final ConcurrentHashMap<String, List<Long>> storage = new ConcurrentHashMap<>();

    @Override
    public List<Long> getTimeStamps(String key) {
        return storage.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>());
    }

    @Override
    public void addTimeStamp(String key, long timeStamp) {
        storage.computeIfAbsent(key, k -> new CopyOnWriteArrayList<>()).add(timeStamp);
    }

    @Override
    public void clearTimestampsOlder(String key, long boundTime) {
        List<Long> logs = storage.get(key);
        if (logs != null){
            logs.removeIf(timeStamp -> timeStamp <= boundTime);
        }
    }

    @Override
    public Long getOldestTimestamp(String key){
        List<Long> logs = storage.get(key);
        if(logs == null || logs.isEmpty()){
            return null;
        }

        return logs.get(0);
    }


}
