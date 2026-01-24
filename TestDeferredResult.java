import org.springframework.web.context.request.async.DeferredResult;

public class TestDeferredResult {
    public static void main(String[] args) {
        System.out.println("Testing DeferredResult behavior with null executor...");
        
        DeferredResult<String> result = new DeferredResult<>(1000L);
        
        try {
            // Simulate null executor
            Consumer<DeferredResult<String>> nullExecutor = null;
            nullExecutor.accept(result);
        } catch (Exception e) {
            System.out.println("Caught exception: " + e.getMessage());
            result.setErrorResult("SETUP_ERROR: " + e.getMessage());
            System.out.println("After setErrorResult, hasResult: " + result.hasResult());
            System.out.println("Result: " + result.getResult());
        }
    }
}
