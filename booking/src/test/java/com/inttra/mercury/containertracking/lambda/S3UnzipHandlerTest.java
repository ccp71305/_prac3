package com.inttra.mercury.containertracking.lambda;

import java.util.Collections;
import java.util.List;
import java.util.regex.Pattern;

import org.mockito.Mockito;
import org.testng.Assert;
import org.testng.annotations.Test;

import com.amazonaws.services.s3.AmazonS3;
import com.inttra.mercury.containertracking.lambda.S3UnzipHandler;
import com.inttra.mercury.util.CollectionSupport;

public class S3UnzipHandlerTest {

	@Test
	public void testIsS3SourceMatch() {

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);
		
		S3UnzipHandler handler = new S3UnzipHandler(
				"environment",
				"targetBucket", 
				s3, 
				"sourceBucket", 
				Pattern.compile("TT_.*\\.zip"), 
				Collections.emptyList());
		
		Assert.assertTrue(handler.isS3SourceMatch("sourceBucket", "TT_134338_20180601.zip"));
		Assert.assertFalse(handler.isS3SourceMatch("sourceBucket", "TT_134338_20180601zip"));
		Assert.assertFalse(handler.isS3SourceMatch("sourceBucket", "PREFIX/TT_134338_20180601.zip"));
		Assert.assertFalse(handler.isS3SourceMatch("sourceBucket", "PREFIX/TT_134338_20180601.txt"));
	}

	@Test
	public void testIsZipEntryMatch() {

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);
		
		S3UnzipHandler handler = new S3UnzipHandler(
				"environment",
				"targetBucket", 
				s3, 
				"sourceBucket", 
				Pattern.compile("TT_.*\\.zip"), 
				S3UnzipHandler.DEFAULT_ZIP_ENTRY_NAME_PATTERNS);
		
		List<String> entriesToProcess = CollectionSupport.list(
				"IFTSTA_IN_HEADER_134338_20180601102845.dat",
				"IFTSTA_IN_CONSIGN_STATUS_134338_20180601101710.dat",
				"IFTSTA_IN_STATUS_DATE_134338_20180601103031.dat",
				"IFTSTA_IN_STATUS_EQUIP_134338_20180601100605.dat",
				"IFTSTA_IN_STATUS_LOC_134338_20180601100240.dat",
				"IFTSTA_IN_STATUS_REF_134338_20180601100306.dat",
				"IFTSTA_IN_STATUS_TRANS_134338_20180601104307.dat");
		
		for (String entryToProcess : entriesToProcess) {
			Assert.assertTrue(handler.isZipEntryMatch(entryToProcess));
		}
		
		List<String> entriesToSkip = CollectionSupport.list(
				"ALIAS_134338_20180601100229.dat",
				"ALIAS_ENTITY_134338_20180601100222.dat",
				"IFTSTA_IN_STATUS_TRANSLOC_134338_20180601100353.dat",
				"IFTSTA_IN_STATUS_TRANSLOC_DATE_134338_20180601100443.dat",
				"IFTSTA_OUT_CONSIGN_STATUS_134338_20180601105804.dat",
				"IFTSTA_OUT_HEADER_134338_20180601105953.dat",
				"IFTSTA_OUT_STATUS_DATE_134338_20180601110010.dat",
				"IFTSTA_OUT_STATUS_EQUIP_134338_20180601110244.dat",
				"IFTSTA_OUT_STATUS_LOC_134338_20180601110213.dat",
				"IFTSTA_OUT_STATUS_REF_134338_20180601105854.dat",
				"IFTSTA_OUT_STATUS_TRANSLOCDATE_134338_20180601110348.dat",
				"IFTSTA_OUT_STATUS_TRANSLOC_134338_20180601110042.dat",
				"IFTSTA_OUT_STATUS_TRANS_134338_20180601110317.dat",
				"SE_SHIPMENT_EVENT_134338_20180601100205.dat",
				"SE_SHIPMENT_PARTY_134338_20180601093956.dat",
				"SE_SHIPMENT_PARTY_LINK_134338_20180601094416.dat",
				"SE_SHIPMENT_PARTY_TP_LINK_134338_20180601095408.dat",
				"SE_SHIPMENT_PRODUCT_EVENT_LINK_134338_20180601095256.dat",
				"SE_SHIPMENT_PRODUCT_LINK_134338_20180601095736.dat",
				"TS_TRANSPORTATION_EVENT_134338_20180601100237.dat",
				"elt_batch_audit_134338_20180601110651.dat",
				"elt_stg_process_audit_134338_20180601110651.dat");
		
		for (String entryToSkip : entriesToSkip) {
			Assert.assertFalse(handler.isZipEntryMatch(entryToSkip), entryToSkip);
		}

	}

	@Test
	public void testCalcKey() {

		AmazonS3 s3 = Mockito.mock(AmazonS3.class);
		
		S3UnzipHandler handler = new S3UnzipHandler(
				"environment",
				"targetBucket", 
				s3, 
				"sourceBucket", 
				Pattern.compile("TT_.*\\.zip"), 
				S3UnzipHandler.DEFAULT_ZIP_ENTRY_NAME_PATTERNS);
		
		String zipKey = "production/on-going/source/tt/TT_134338_20180601.zip";
		
		List<String> entryNames = CollectionSupport.list(
				"IFTSTA_IN_CONSIGN_STATUS_134338_20180601101710.dat", "IFTSTA_IN_CONSIGN_STATUS",
				"IFTSTA_IN_STATUS_DATE_134338_20180601103031.dat", "IFTSTA_IN_STATUS_DATE",
				"IFTSTA_IN_STATUS_EQUIP_134338_20180601100605.dat", "IFTSTA_IN_STATUS_EQUIP",
				"IFTSTA_IN_STATUS_LOC_134338_20180601100240.dat", "IFTSTA_IN_STATUS_LOC",
				"IFTSTA_IN_STATUS_REF_134338_20180601100306.dat", "IFTSTA_IN_STATUS_REF",
				"IFTSTA_IN_STATUS_TRANS_134338_20180601104307.dat", "IFTSTA_IN_STATUS_TRANS");
		
		for (int i = 0, len = entryNames.size(); i < len; i+=2) {
			String entryName = entryNames.get(i);
			String expectedKey = String.format("environment/%s/zip=%s/%s", entryNames.get(i + 1), zipKey.replaceAll("/", "_"), entryName);
			Assert.assertTrue(handler.isZipEntryMatch(entryName));
			String key = handler.calcKey(zipKey, entryName);
			Assert.assertNotNull(key);
			Assert.assertEquals(key, expectedKey);
		}
		

	}
}
