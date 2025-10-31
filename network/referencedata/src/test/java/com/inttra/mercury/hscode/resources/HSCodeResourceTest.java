package com.inttra.mercury.hscode.resources;

import com.inttra.mercury.base.IntegrationTest;
import com.inttra.mercury.referencedata.base.ReferenceDataIntegrationTestBase;
import org.junit.*;
import org.junit.experimental.categories.Category;

@Category(IntegrationTest.class)
public class HSCodeResourceTest extends ReferenceDataIntegrationTestBase {

    private static HSCodeResource instance;

    @BeforeClass
    public static void before() {
        instance = getInstance(HSCodeResource.class);
    }

    @Test
    public void getAllChapters() {
        Assert.assertEquals(97, instance.getAllChapters().size());
    }

    @Test
    public void getChapterByChapterCode() {
        Assert.assertEquals(1, instance.getChapterByChapterCode("01").size());
    }

    @Test
    public void getSubChaptersForChapter() {
        Assert.assertEquals(6, instance.getSubChaptersForChapter("01").size());
    }

    @Test
    public void getSubChaptersForSubChapterCode() {
        Assert.assertEquals(1, instance.getSubChaptersForSubChapterCode("01", "0101").size());
    }

    @Test
    public void getHSCodesForSubChapter() {
        Assert.assertEquals(4, instance.getHSCodesForSubChapter("01", "0101").size());
    }

    @Test
    public void getHSCode() {
        Assert.assertEquals(1, instance.getHSCode("01", "0101", "010121").size());
    }

    @Test
    public void searchHSCode() {
        Assert.assertEquals(756, instance.searchHSCode("01").size());
    }

    @Test
    public void searchHSCodeString() {
        Assert.assertEquals(14, instance.searchHSCode("Mules").size());
    }
}