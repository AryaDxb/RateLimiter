package main.java.com.ratelimiter.api;

import main.java.com.ratelimiter.tools.StoreState;

import java.time.Clock;
import java.util.List;

public class SlidingWindowLogAPI implements RateLimiter {

    private final Integer maxRequests;
    private final long windowSize;
    private final StoreState storeState;
    private final Clock clock;

    public SlidingWindowLogAPI(StoreState storeState, Integer maxRequests, long windowSize){
        this.maxRequests = maxRequests;
        this.windowSize = windowSize;
        this.clock = Clock.systemUTC();
        this.storeState = storeState;
    }

    @Override
    public boolean allowRequest(String userId){
        Long currentTime = clock.millis();
        Long windowBoundary = currentTime - windowSize;

        List<Long> userLog = storeState.getTimeStamps(userId);

        synchronized (userLog) {
           storeState.clearTimestampsOlder(userId, windowBoundary);
           if(userLog.size() < maxRequests){
               storeState.addTimeStamp(userId, currentTime);
               return true;
           }
            return false;
        }
    }

    @Override
    public long getRetryAfterMs(String userId){
       long currentTime = clock.millis();
       long windowBound = currentTime - windowSize;
       List<Long> userLog = storeState.getTimeStamps(userId);

       synchronized (userLog) {
           storeState.clearTimestampsOlder(userId, windowBound);

           if(userLog.size() < maxRequests){
               return 0L;
           }

           Long oldestTimeStamp = storeState.getOldestTimestamp(userId);
           if(oldestTimeStamp == null) {
               return 0L;
           }

           long nextAvailable = oldestTimeStamp + windowSize;
           long timeRemaining = nextAvailable - currentTime;

           return Math.max(0, timeRemaining);

       }
    }
}
