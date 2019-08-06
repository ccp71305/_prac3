import sys
from awsglue.transforms import *
from awsglue.utils import getResolvedOptions
from pyspark.context import SparkContext
from awsglue.context import GlueContext

import re
import logging
import boto3
from botocore.client import Config
from datetime import datetime, timedelta
from zipfile import ZipFile, ZIP_DEFLATED
from email.mime.multipart import MIMEMultipart
from email.mime.text import MIMEText

# Set root script logger
rootLogger = logging.getLogger()
rootLogger.setLevel(logging.ERROR)

# Set module logger
log = logging.getLogger("osng_report")
c_handler = logging.StreamHandler(sys.stdout)
c_format = logging.Formatter('%(name)s: [%(asctime)s] [%(levelname)s] %(message)s')
c_handler.setLevel(logging.INFO)
c_handler.setFormatter(c_format)
log.addHandler(c_handler)
log.setLevel(logging.INFO)
log.info("Start OS Report")

# Set Program Variables
args = getResolvedOptions(sys.argv, ['JOB_NAME', 'bucket', 'reportLocation', 'database', 'table', 'fromAddress', 'toAddress'])
s3Bucket = args['bucket']
reportLocation = args['reportLocation']
database = args['database']
table = args['table']
fromAddress = args['fromAddress']
toAddress = list(args['toAddress'].split(","))
currentProcessDate = datetime.utcnow().date() - timedelta(days=1)
s3Prefix = reportLocation + str(currentProcessDate)

# CSV Files
csvPrefix = s3Prefix + "/csv"
csvPath = "s3://" + s3Bucket + "/" + csvPrefix
csvFilePrefix = csvPrefix + "/"

# ZIP File
zipFile = "Schedule_Errors-" + datetime.utcnow().strftime('%Y_%m_%d_%H_%M_%S') + ".zip"
zipPrefix = s3Prefix + "/zip/"
s3ZipFilePrefix = zipPrefix + zipFile

log.info("Setup variables")

# Create Job Context
glueContext = GlueContext(SparkContext.getOrCreate())

# Load data from Glue Table
partitionPredicate = "(partition_0 == '{}')".format(currentProcessDate)
osReportTable = glueContext.create_dynamic_frame.from_catalog(database = database, table_name = table, transformation_ctx = "osReportTable", push_down_predicate  = partitionPredicate)
log.info("Current Process Date: %s, Partition %s, has rowCount %s", currentProcessDate, partitionPredicate, osReportTable.count())
if osReportTable.count() == 0:
    log.warn("No new files found. Ending now without a report")
else:
    log.info("Found files. Continue processing....")

    # Apply colum type and header mapping to data frame
    reportData = osReportTable.apply_mapping([("col0", "string", "Carrier", "string"),
                                              ("col0", "string", "Carrier Name", "string"),
                                              ("col1", "string", "Process Date", "string"),
                                              ("col2", "string", "Interchange Date", "string"),
                                              ("col3", "string", "Interchange ID", "string"),
                                              ("col4", "string", "Conveyance Reference Number", "string"),
                                              ("col5", "string", "Action Type", "string"),
                                              ("col6", "string", "Voyage Error Counts", "string"),
                                              ("col7", "string", "Error Message", "string")])
    log.info("Applied mapping")

    # Save reportData to S3, per SCAC code (carrier)
    df = reportData.toDF()
    df.repartition("Carrier").write.partitionBy("Carrier").mode("overwrite").option("header","true").csv(csvPath)
    log.info("Exported CSV files to S3: %s", csvPath)

    # Initialize S3 Client
    s3Client = boto3.client('s3', config=Config(signature_version='s3v4'))

    # Download csv files to "local" system.
    filePaths = []
    result2 = s3Client.list_objects_v2(Bucket=s3Bucket, Prefix=csvFilePrefix)
    for object in result2["Contents"]:
        if "Carrier" in object["Key"]:
            fileName = re.findall("=([a-zA-z]+)", object["Key"])[0] + "_Errors" + ".csv"
            s3Client.download_file(s3Bucket, object["Key"], fileName)
            filePaths.append(fileName)
    log.info("Collected %s CSV files", len(filePaths))

    # Zip CSV files
    with ZipFile(zipFile, "w", ZIP_DEFLATED) as zip:
        for file in filePaths:
            zip.write(file)

    # Upload ZIP file to S3
    s3Client.upload_file(zipFile, s3Bucket, s3ZipFilePrefix)
    log.info("Zipped CSV files to %s, uploaded to S3 as %s", zipFile, s3ZipFilePrefix)

    # Generate presigned url
    # Expires in 1 week (as seconds)
    url = s3Client.generate_presigned_url(
        ClientMethod='get_object',
        Params={
            'Bucket': s3Bucket,
            'Key': s3ZipFilePrefix
        },
        ExpiresIn=604800
    )
    log.info("Created URL for S3 zip file: %s", url)

    # Create Email
    sesClient = boto3.client(service_name='ses', region_name='us-east-1')
    msg = MIMEMultipart()
    msg['Subject'] = 'Schedule Errors'
    msg['From'] = fromAddress
    recipients = toAddress

    # What a recipient sees if they don't use an email reader
    msg.preamble = 'Multipart message.\n'

    # The url as body
    part = MIMEText(url, 'plain')
    msg.attach(part)

    # Send Email
    sesClient.send_raw_email(
        Source=msg['From'],
        Destinations=recipients,
        RawMessage={
            'Data': msg.as_string()
        })
    log.info("Emailed URL to %s", recipients)
    log.info("End report")
