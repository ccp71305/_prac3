import sys
from awsglue.transforms import *
from pyspark.context import SparkContext
from awsglue.context import GlueContext

import argparse
import re
import logging
import boto3
from botocore.client import Config
from datetime import datetime, timedelta
from zipfile import ZipFile, ZIP_DEFLATED
from email.mime.multipart import MIMEMultipart
from email.mime.text import MIMEText

def getSignedUrl(bucket, key, ssmAccess, ssmSecret):
    # 7 days represented in seconds
    urlDurationInSeconds = 7 * 24 * 60 * 60

    # Get credentials from SSM
    ssmClient = boto3.client('ssm', region_name='us-east-1')
    accessKey = ssmClient.get_parameter( Name=ssmAccess, WithDecryption=True )['Parameter']['Value']
    secretKey = ssmClient.get_parameter( Name=ssmSecret, WithDecryption=True )['Parameter']['Value']

    url = None
    try :
        # Create S3 client using credentials
        s3Signert = boto3.client( 's3',
                                  aws_access_key_id=accessKey,
                                  aws_secret_access_key=secretKey,
                                  region_name='us-east-1',
                                  config=Config(signature_version='s3v4')
                                  )
        # Create signed url using temporary credentials, for 4 days
        url = s3Signert.generate_presigned_url( ClientMethod='get_object',
                                                Params={
                                                    'Bucket': bucket,
                                                    'Key': key
                                                },
                                                ExpiresIn=urlDurationInSeconds )
    except Exception as e:
        log.error("Failed to create signed URL: {}".format(e))
    return url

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

# Get input params
parser = argparse.ArgumentParser()
parser.add_argument("--database", help="AWS Glue database")
parser.add_argument("--table", help="AWS Glue table name")
parser.add_argument("--bucket", help="S3 Bucket name")
parser.add_argument("--reportLocation", help="S3 path of OS report output location")
parser.add_argument("--fromAddress", help="From email address")
parser.add_argument("--toAddress", help="To emal address")
parser.add_argument("--ssmAccess", help="IAM user access key")
parser.add_argument("--ssmSecret", help="IAM user secret key")
parser.add_argument("--reportDate", help="Date for running report in YYYY-MM-DD format")
args, unknown = parser.parse_known_args()
log.info("args = %s", args)
log.info("unknown = %s", unknown)

# Set Program Variables
toAddress = list(args.toAddress.split(","))
currentProcessDate = datetime.utcnow().date() - timedelta(days=1)
if (not args.reportDate == None):
    log.info("Report date: %s", args.reportDate)
    currentProcessDate = args.reportDate
s3Prefix = args.reportLocation + str(currentProcessDate)

# CSV Files
csvPrefix = s3Prefix + "/csv"
csvPath = "s3://" + args.bucket + "/" + csvPrefix
csvFilePrefix = csvPrefix + "/"

# ZIP File
zipFile = "Schedule_Errors-" + datetime.utcnow().strftime('%Y_%m_%d_%H_%M_%S') + ".zip"
zipPrefix = s3Prefix + "/zip/"
s3ZipFilePrefix = zipPrefix + zipFile

####  START PROCESSING  ###
log.info("Start Processing")
# Create Job Context
glueContext = GlueContext(SparkContext.getOrCreate())

# Load data from Glue Table
partitionPredicate = "(partition_0 == '{}')".format(currentProcessDate)
osReportTable = glueContext.create_dynamic_frame.from_catalog(database = args.database,
                                                              table_name = args.table,
                                                              transformation_ctx = "osReportTable",
                                                              push_down_predicate  = partitionPredicate)
log.info("Current Process Date: %s, Partition %s, has rowCount %s", currentProcessDate, partitionPredicate, osReportTable.count())
if osReportTable.count() == 0:
    log.info("No new files found. Ending now without a report")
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
    result2 = s3Client.list_objects_v2(Bucket=args.bucket, Prefix=csvFilePrefix)
    for object in result2["Contents"]:
        if "Carrier" in object["Key"]:
            fileName = re.findall("=([a-zA-z]+)", object["Key"])[0] + "_Errors" + ".csv"
            s3Client.download_file(args.bucket, object["Key"], fileName)
            filePaths.append(fileName)
    log.info("Collected %s CSV files", len(filePaths))

    # Zip CSV files
    with ZipFile(zipFile, "w", ZIP_DEFLATED) as zip:
        for file in filePaths:
            zip.write(file)

    # Upload ZIP file to S3
    s3Client.upload_file(zipFile, args.bucket, s3ZipFilePrefix)
    log.info("Zipped CSV files to %s, uploaded to S3 as %s", zipFile, s3ZipFilePrefix)

    # Get signed URL
    url = getSignedUrl(args.bucket, s3ZipFilePrefix, args.ssmAccess, args.ssmSecret)
    log.info("Created URL for S3 zip file: %s", url)

    # Create Email
    sesClient = boto3.client(service_name='ses', region_name='us-east-1')
    msg = MIMEMultipart()
    msg['Subject'] = 'Schedule Errors'
    msg['From'] = args.fromAddress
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
