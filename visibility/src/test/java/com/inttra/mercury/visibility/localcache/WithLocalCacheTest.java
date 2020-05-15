package com.inttra.mercury.visibility.localcache;

import com.google.inject.Guice;
import com.google.inject.Injector;
import org.junit.Assert;
import org.junit.Test;

import java.util.List;
import java.util.Optional;

public class WithLocalCacheTest {

    @WithLocalCache(cacheName = "mockCache1")
    public Optional<MockReturn1> mockMethod1(MockParam1 param1, MockParam2 param2) {
        return Optional.of(new MockReturn1());
    }

    @WithLocalCache(cacheName = "mockCache2")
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

    class MockReturn1 {}
    class MockReturn2 {}
    class MockParam1 {}
    class MockParam2 {}
    class MockException extends RuntimeException {
        public MockException(String message) {
            super(message);
        }
    }

    @Test
    public void testSameObjectReturnedWhenSameMethodParams() {
        Injector injector = Guice.createInjector(new LocalCacheModule());
        WithLocalCacheTest test = injector.getInstance(WithLocalCacheTest.class);
        LocalCacheProvider localCacheProvider = injector.getInstance(LocalCacheProvider.class);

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
        Injector injector = Guice.createInjector(new LocalCacheModule());
        WithLocalCacheTest test = injector.getInstance(WithLocalCacheTest.class);
        LocalCacheProvider localCacheProvider = injector.getInstance(LocalCacheProvider.class);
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
        Injector injector = Guice.createInjector(new LocalCacheModule());
        WithLocalCacheTest test = injector.getInstance(WithLocalCacheTest.class);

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
        Injector injector = Guice.createInjector(new LocalCacheModule());
        WithLocalCacheTest test = injector.getInstance(WithLocalCacheTest.class);
        LocalCacheProvider localCacheProvider = injector.getInstance(LocalCacheProvider.class);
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
        Injector injector = Guice.createInjector(new LocalCacheModule());
        WithLocalCacheTest test = injector.getInstance(WithLocalCacheTest.class);
        LocalCacheProvider localCacheProvider = injector.getInstance(LocalCacheProvider.class);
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
        Injector injector = Guice.createInjector(new LocalCacheModule());
        WithLocalCacheTest test = injector.getInstance(WithLocalCacheTest.class);
        LocalCacheProvider localCacheProvider = injector.getInstance(LocalCacheProvider.class);
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 0);

        MockReturn1 r1 = test.mockMethod4();
        MockReturn1 r2 = test.mockMethod4();
        Assert.assertSame(r1.getClass(), MockReturn1.class);
        Assert.assertSame(r1, r2);
    }

    @Test
    public void testReturnNull() {
        Injector injector = Guice.createInjector(new LocalCacheModule());
        WithLocalCacheTest test = injector.getInstance(WithLocalCacheTest.class);
        LocalCacheProvider localCacheProvider = injector.getInstance(LocalCacheProvider.class);
        Assert.assertEquals(localCacheProvider.getNumberOfCaches(), 0);

        MockReturn1 r1 = test.mockMethod5();
        Assert.assertSame(r1, null);
        Assert.assertEquals(localCacheProvider.getNumberOfRecordInCache("mockCache5"), 1);
    }

}
