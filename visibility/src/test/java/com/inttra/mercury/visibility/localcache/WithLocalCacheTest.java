package com.inttra.mercury.visibility.localcache;

import com.google.common.base.Ticker;
import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.Assert;
import org.junit.Before;
import org.junit.Test;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

public class WithLocalCacheTest {

    @WithLocalCache(cacheName = "mockCache1", expireAfterWriteInMinutes = 20)
    public Optional<MockReturn1> mockMethod1(MockParam1 param1, MockParam2 param2) {
        return Optional.of(new MockReturn1());
    }

    @WithLocalCache(cacheName = "mockCache2", maximumSize = 2)
    public List<MockReturn2> mockMethod2(MockParam1 param1, MockParam2 param2) {
        return List.of(new MockReturn2(), new MockReturn2());
    }

    @WithLocalCache(cacheName = "mockCache3")
    public List<MockReturn1> mockMethod3(MockParam1 param1, MockParam2 param2) {
        throw new MockException("Mock exception message");
    }

    @WithLocalCache(cacheName = "mockCache4")
    public MockReturn1 mockMethod4() {
        return new MockReturn1();
    }

    @WithLocalCache(cacheName = "mockCache5")
    public MockReturn1 mockMethod5() {
        return null;
    }

    int calledTimes = 0;
    @WithLocalCache(cacheName = "mockCache6")
    public MockReturn1 mockMethod6(MockParam1 param1) {
        calledTimes++;
        return null;
    }

    class MockReturn1 {}
    class MockReturn2 {}
    class MockParam1 {}
    class MockParam2 {}
    class MockException extends RuntimeException {
        public MockException(String message) {
            super(message);
        }
    }

    class FakeTicker extends Ticker {
        private final AtomicLong nanos = new AtomicLong();

        public FakeTicker advance(long time, TimeUnit timeUnit) {
            nanos.addAndGet(timeUnit.toNanos(time));
            return this;
        }

        @Override
        public long read() {
            return nanos.getAndAdd(0);
        }
    }


    private WithLocalCacheTest test;
    private LocalCacheProvider localCacheProvider;

    @Before
    public void before() {
        Injector injector = Guice.createInjector(new LocalCacheModule());
        test = injector.getInstance(WithLocalCacheTest.class);
        localCacheProvider = injector.getInstance(LocalCacheProvider.class);
    }

    @Test
    public void testSameObjectReturnedWhenSameMethodParams() {
        // params with null objects
        Optional<MockReturn1> r1 = test.mockMethod1(null, null);
        Optional<MockReturn1> r2 = test.mockMethod1(null, null);
        Assert.assertSame(r1.get(), r2.get());
        Assert.assertEquals(localCacheProvider.getNumberOfRecordInCache("mockCache1"), 1);

        // params with non null objects
        MockParam1 param1 = new MockParam1();
        Optional<MockReturn1> r3 = test.mockMethod1(param1, null);
        Optional<MockReturn1> r4 = test.mockMethod1(param1, null);
        Assert.assertSame(r3.get(), r4.get());
        Assert.assertEquals(localCacheProvider.getNumberOfRecordInCache("mockCache1"), 2);

        // params with non null objects
        MockParam2 param2 = new MockParam2();
        Optional<MockReturn1> r5 = test.mockMethod1(param1, param2);
        Optional<MockReturn1> r6 = test.mockMethod1(param1, param2);
        Assert.assertSame(r5.get(), r6.get());
        Assert.assertEquals(localCacheProvider.getNumberOfRecordInCache("mockCache1"), 3);
    }

    @Test
    public void testDifferentResultReturnedWhenDifferentMethodParams() {
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 0);

        // call two times with different params should save two record
        MockParam1 param1 = new MockParam1();
        MockParam2 param2 = new MockParam2();
        Optional<MockReturn1> r1 = test.mockMethod1(null, param2);
        Optional<MockReturn1> r2 = test.mockMethod1(param1, null);
        Assert.assertNotEquals(r1.get(), r2.get());
        Assert.assertEquals(localCacheProvider.getNumberOfRecordInCache("mockCache1"), 2);
    }

    @Test
    public void testReturnTypeAsExpected() {
        MockParam1 param1 = new MockParam1();
        MockParam2 param2 = new MockParam2();
        Optional<MockReturn1> r2= test.mockMethod1(param1, param2);
        Assert.assertSame(r2.get().getClass(), MockReturn1.class);

        List<MockReturn2> r1= test.mockMethod2(param1, null);
        Assert.assertEquals(r1.size(), 2);
        Assert.assertSame(r1.get(0).getClass(), MockReturn2.class);
    }

    @Test
    public void testNumberOfCacheCreated() {
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 0);

        // method 1 created the first cache
        test.mockMethod1(null, null);
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 1);

        // method 2 created the second cache
        test.mockMethod2(null, null);
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 2);

        // call method 1 again does not create more cache type
        test.mockMethod1(null, null);
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 2);

    }

    @Test
    public void testCallMethodWithException() {
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 0);

        boolean exceptionHappens = false;
        try {
            test.mockMethod3(null, null);
        } catch (Exception e) {
            exceptionHappens = true;
            Assert.assertEquals(e.getMessage(), "java.lang.RuntimeException: com.inttra.mercury.visibility.localcache.WithLocalCacheTest$MockException: Mock exception message");
        }
        Assert.assertTrue(exceptionHappens);
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 1);
        Assert.assertEquals(localCacheProvider.getNumberOfRecordInCache("mockCache3"), 0);
    }

    @Test
    public void testWithNoParam() {
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 0);

        MockReturn1 r1 = test.mockMethod4();
        MockReturn1 r2 = test.mockMethod4();
        Assert.assertSame(r1.getClass(), MockReturn1.class);
        Assert.assertSame(r1, r2);
    }

    @Test
    public void testReturnNull() {
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 0);

        MockReturn1 r1 = test.mockMethod5();
        Assert.assertSame(r1, null);
        Assert.assertEquals(localCacheProvider.getNumberOfRecordInCache("mockCache5"), 1);
    }

    @Test
    public void testCacheHitOrMiss() {

        // method not called when cache hit
        MockParam1 param1 = new MockParam1();
        test.mockMethod6(param1);
        Assert.assertEquals(1, test.calledTimes);
        test.mockMethod6(param1);
        Assert.assertEquals(1, test.calledTimes);

        // method called when cache miss
        test.mockMethod6(null);
        Assert.assertEquals(2, test.calledTimes);
    }

    @Test
    public void testCacheExpiry() {
        FakeTicker fakeTicker = new FakeTicker();
        localCacheProvider.ticker = fakeTicker;


        MockParam1 param1 = new MockParam1();
        MockParam2 param2 = new MockParam2();
        test.mockMethod1(param1, param2);
        Assert.assertEquals(1, localCacheProvider.getNumberOfRecordInCache("mockCache1"));

        // check after 10 min
        fakeTicker.advance(10, TimeUnit.MINUTES);
        MethodInvocationKeyWrapper keyWrapper = new MethodInvocationKeyWrapper(List.of(param1, param2));
        Assert.assertNotNull(localCacheProvider.getIfPresent("mockCache1", keyWrapper));
        Assert.assertEquals(1, localCacheProvider.getNumberOfRecordInCache("mockCache1"));

        // check after 21 min
        fakeTicker.advance(11, TimeUnit.MINUTES);
        Assert.assertNull(localCacheProvider.getIfPresent("mockCache1", keyWrapper));
        Assert.assertEquals(0, localCacheProvider.getNumberOfRecordInCache("mockCache1"));
    }

    @Test
    public void testCacheSizeLimit() {
        MockParam1 param1 = new MockParam1();
        MockParam2 param2 = new MockParam2();
        MethodInvocationKeyWrapper key1 = new MethodInvocationKeyWrapper(List.of(param1, param2));
        MethodInvocationKeyWrapper key2 = new MethodInvocationKeyWrapper(Arrays.asList(null, param2));
        MethodInvocationKeyWrapper key3 = new MethodInvocationKeyWrapper(Arrays.asList(param1, null));

        // first record
        List<MockReturn2> result1 = test.mockMethod2(param1, param2);
        Assert.assertEquals(1, localCacheProvider.getNumberOfRecordInCache("mockCache2"));

        // second record
        List<MockReturn2> result2 = test.mockMethod2(null, param2);
        Assert.assertEquals(2, localCacheProvider.getNumberOfRecordInCache("mockCache2"));
        Assert.assertSame(result1, localCacheProvider.getIfPresent("mockCache2", key1));
        Assert.assertSame(result2, localCacheProvider.getIfPresent("mockCache2", key2));

        // third record but size still 2, result1 got kicked out from cache
        List<MockReturn2> result3 = test.mockMethod2(param1, null);
        Assert.assertEquals(2, localCacheProvider.getNumberOfRecordInCache("mockCache2"));
        Assert.assertSame(result2, localCacheProvider.getIfPresent("mockCache2", key2));
        Assert.assertSame(result3, localCacheProvider.getIfPresent("mockCache2", key3));
        Assert.assertNull(localCacheProvider.getIfPresent("mockCache2", key1));

    }
}
