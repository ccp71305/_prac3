package com.inttra.mercury.booking.dynamodb;

import com.amazonaws.services.dynamodbv2.AmazonDynamoDB;
import com.amazonaws.services.dynamodbv2.datamodeling.DynamoDBMapper;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.inttra.mercury.booking.config.BookingConfig;
import com.inttra.mercury.booking.dao.BookingDetailDao;
import com.inttra.mercury.booking.lambda.S3ArchiveHandler;
import com.inttra.mercury.booking.model.BookingDetail;
import com.inttra.mercury.dynamo.respository.module.DynamoDbConfig;
import io.dropwizard.core.setup.Bootstrap;
import net.sourceforge.argparse4j.inf.Argument;
import net.sourceforge.argparse4j.inf.Namespace;
import net.sourceforge.argparse4j.inf.Subparser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedConstruction;
import org.mockito.MockedStatic;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class S3ArchiveTest {

    private S3Archive s3Archive;

    @BeforeEach
    void setUp() {
        s3Archive = new S3Archive();
    }

    @Test
    void testConstructor() {
        assertNotNull(new S3Archive());
    }

    @Test
    void testConfigure() {
        Subparser subparser = mock(Subparser.class);
        Argument argument = mock(Argument.class);
        when(subparser.addArgument(any(String[].class))).thenReturn(argument);
        when(argument.dest(anyString())).thenReturn(argument);
        when(argument.type(any(Class.class))).thenReturn(argument);
        when(argument.required(anyBoolean())).thenReturn(argument);
        when(argument.help(anyString())).thenReturn(argument);
        when(argument.nargs(anyString())).thenReturn(argument); // Add if used

        s3Archive.configure(subparser);

        verify(subparser, atLeastOnce()).addArgument(any(String[].class));
    }

    @Test
    void testRun() throws Exception {
        BookingConfig bookingConfig = mock(BookingConfig.class);
        DynamoDbConfig dynamoDbConfig = mock(DynamoDbConfig.class);
        AmazonDynamoDB amazonDynamoDB = mock(AmazonDynamoDB.class);
        DynamoDBMapper dynamoDBMapper = mock(DynamoDBMapper.class);
        BookingDetailDao bookingDetailDao = mock(BookingDetailDao.class);
        AmazonS3 amazonS3 = mock(AmazonS3.class);
        Namespace namespace = mock(Namespace.class);
        Bootstrap<BookingConfig> bootstrap = mock(Bootstrap.class);

        when(bookingConfig.getDynamoDbConfig()).thenReturn(dynamoDbConfig);
        when(bookingConfig.getS3ArchiveBucket()).thenReturn("bucket");
        when(namespace.get("inttraReferenceNumber")).thenReturn("ref123");
        List<BookingDetail> details = Collections.singletonList(mock(BookingDetail.class));
        when(bookingDetailDao.findByInttraReferenceNumber(anyString())).thenReturn(details);

        try (
                MockedStatic<AmazonS3ClientBuilder> s3BuilderStatic = mockStatic(AmazonS3ClientBuilder.class);
                MockedStatic<DynamoSupport> dynamoSupportStatic = mockStatic(DynamoSupport.class);
                MockedConstruction<BookingDetailDao> bookingDetailDaoConstruction = mockConstruction(BookingDetailDao.class, (mock, context) -> {
                    when(mock.findByInttraReferenceNumber(anyString())).thenReturn(details);
                });
                MockedConstruction<S3ArchiveHandler> s3ArchiveHandlerConstruction = mockConstruction(
                        S3ArchiveHandler.class,
                        (mock, context) -> when(mock.writeToS3(anyList())).thenReturn(null) // or suitable value
                );
        ) {
            AmazonS3ClientBuilder s3Builder = mock(AmazonS3ClientBuilder.class);
            s3BuilderStatic.when(AmazonS3ClientBuilder::standard).thenReturn(s3Builder);
            when(s3Builder.withClientConfiguration(any())).thenReturn(s3Builder);
            when(s3Builder.build()).thenReturn(amazonS3);

            dynamoSupportStatic.when(() -> DynamoSupport.newClient(any())).thenReturn(amazonDynamoDB);
            dynamoSupportStatic.when(() -> DynamoSupport.newMapper(any(), any())).thenReturn(dynamoDBMapper);
            dynamoSupportStatic.when(() -> DynamoSupport.newDynamoDBMapperConfig(any())).thenReturn(null);

            s3Archive.run(bootstrap, namespace, bookingConfig);

            // Verify S3ArchiveHandler.writeToS3 was called
            S3ArchiveHandler handler = s3ArchiveHandlerConstruction.constructed().get(0);
            verify(handler).writeToS3(details);
        }
    }

    @Test
    void testRunThrowsException() throws Exception {
        BookingConfig bookingConfig = mock(BookingConfig.class);
        Namespace namespace = mock(Namespace.class);
        Bootstrap<BookingConfig> bootstrap = mock(Bootstrap.class);

        when(bookingConfig.getDynamoDbConfig()).thenThrow(new RuntimeException("fail"));

        assertThrows(RuntimeException.class, () ->
                s3Archive.run(bootstrap, namespace, bookingConfig)
        );
    }
}