package main.java.com.ratelimiter.tools;

import java.util.List;

public interface StoreState {

    List<Long> getTimeStamps(String key);
    void addTimeStamp(String key, long timeStamp);
    void clearTimestampsOlder(String key, long boundTime);
    Long getOldestTimestamp(String key);
}
