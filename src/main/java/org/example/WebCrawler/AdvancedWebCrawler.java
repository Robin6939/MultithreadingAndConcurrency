package org.example.WebCrawler;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/*
Implement a multi-threaded, BFS-ordered crawler that starts from a URL and returns all in-domain pages up to a
given maxDepth and maxPages. Use a fixed thread pool and ensure clean termination (no hangs, no leaks).
 */

/*
This solution is more like DFS with parallelism
 */

/*
Parallel DFS + future.get() can deadlock
With a fixed thread pool, every worker blocking on its children’s future.get() can starve the pool
(children can’t start because all threads are blocked). This is exactly the pitfall you noted.
 */

public class AdvancedWebCrawler {

    public static class CompoundUrl {
        String url;
        int depth;

        CompoundUrl(String url, int depth) {
            this.url = url;
            this.depth = depth;
        }

        public boolean equals(Object o) {
            if(this==o)
                return true;
            if(!(o instanceof CompoundUrl))
                return false;
            CompoundUrl other = (CompoundUrl)o;
            return this.url.equals(other.url);
        }

        public int hashCode() {
            return this.url.hashCode();
        }
    }

    String hostUrl;
    int maxDepth;
    AtomicInteger maxPages;
    ExecutorService executor;
    int numWorkers = Runtime.getRuntime().availableProcessors();
    Set<CompoundUrl> visitedUrls = ConcurrentHashMap.newKeySet();
    BlockingQueue<CompoundUrl> queue;
    int timeout; //in seconds

    AdvancedWebCrawler(String hostUrl, int maxDepth, int maxPages) {
        this.hostUrl = hostUrl;
        this.queue = new LinkedBlockingQueue<CompoundUrl>();
        this.maxDepth = maxDepth;
        this.maxPages = new AtomicInteger(maxPages);
        executor = Executors.newFixedThreadPool(numWorkers);
        this.timeout = Integer.MAX_VALUE;
    }

    AdvancedWebCrawler(String hostUrl, int maxDepth, int maxPages, int timeout) {
        this(hostUrl, maxDepth, maxPages);
        this.timeout = timeout;
    }

    void crawl() {
        CompoundUrl hostCompoundUrl = new CompoundUrl(hostUrl, 0);
        executor.submit(() -> {
            worker(hostCompoundUrl);
        });

        try {
            executor.shutdown();//no new tasks will be added
            if(executor.awaitTermination(timeout, TimeUnit.SECONDS)) { //waiting for the current tasks
                System.out.println("WebCrawler has been terminated upon timeout");
            } else {
                System.out.println("WebCrawler has been terminated");
            }
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    void worker(CompoundUrl startCompoundUrl) {
        if(startCompoundUrl.depth > maxDepth || maxPages.decrementAndGet() < 0) {
            return;
        }
        List<String> nextUrls = HtmlParser.getUrls(startCompoundUrl.url);
        List<Future<?>> futures = new ArrayList<>();
        for(String nextUrl : nextUrls) {
            CompoundUrl nextCompoundUrl = new CompoundUrl(nextUrl, startCompoundUrl.depth + 1);
            if(nextUrl.startsWith(hostUrl) && visitedUrls.add(nextCompoundUrl)) {
                futures.add(executor.submit(() -> {worker(nextCompoundUrl);}));
            }
        }

        try {
            for(Future<?> future: futures) {
                future.get();
            }
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException(e);
        }
    }
}
