import main.java.com.ratelimiter.tools.InMemoryStoreState;
import main.java.com.ratelimiter.api.RateLimiter;
import main.java.com.ratelimiter.api.SlidingWindowLogAPI;
import main.java.com.ratelimiter.tools.StoreState;

public class TestRateLimiterAPI {
    public static void main(String[] args) throws InterruptedException {

         StoreState store = new InMemoryStoreState();

         //each user limited 100 request per minute
         RateLimiter rateLimiter = new SlidingWindowLogAPI(store,100, 60000);

         String userNumber1 = "John";
         String userNumber2 = "Doe";

         System.out.println("Request 1 (userNumber2): " + (rateLimiter.allowRequest(userNumber1) ? "Allowed" : "Denied"));
         System.out.println("Request 2 (userNumber1): " + (rateLimiter.allowRequest(userNumber1) ? "Allowed" : "Denied"));

         System.out.println("Request 3 (userNumber1): " + (rateLimiter.allowRequest(userNumber1) ? "Allowed" : "Denied"));
         System.out.println("Request 4 (userNumber2): " + (rateLimiter.allowRequest(userNumber2) ? "Allowed" : "Denied"));

         long retryMs = rateLimiter.getRetryAfterMs(userNumber1);
         System.out.printf("=> Retry : %d ms\n", retryMs);

         System.out.println("\n Sleep 450 seconds");
         Thread.sleep(450);

         long adjustRetry = rateLimiter.getRetryAfterMs(userNumber1);
         System.out.printf("=> Updated retry : %d ms\n", adjustRetry);

         System.out.println("Sleeping through remaining window");
         Thread.sleep(750);

         System.out.printf("=> Current retry status: %d ms\n", rateLimiter.getRetryAfterMs(userNumber1));
         System.out.println("Request 4 : " +(rateLimiter.allowRequest(userNumber1) ? "Allowed" : "Denied"));

    }
}