import sys
from awsglue.transforms import *
from awsglue.utils import getResolvedOptions
from pyspark.context import SparkContext
from awsglue.context import GlueContext
from awsglue.job import Job
from datetime import datetime, timedelta
from awsglue.dynamicframe import DynamicFrame
import boto3
from zipfile import ZipFile, ZIP_DEFLATED
from email import encoders
from email.mime.multipart import MIMEMultipart, MIMEBase
from email.mime.text import MIMEText
import re
import logging

## @params: [JOB_NAME]
args = getResolvedOptions(sys.argv, ['JOB_NAME', 'bucket', 'reportLocation', 'database', 'table', 'fromAddress', 'toAddress'])

# Create Job Context
sc = SparkContext()
glueContext = GlueContext(sc)
spark = glueContext.spark_session
job = Job(glueContext)
job.init(args['JOB_NAME'], args)

# Set Program Arguments
s3Bucket = args['bucket']
reportLocation = args['reportLocation']
database = args['database']
table = args['table']
fromAddress = args['fromAddress']
toAddress = list(args['toAddress'].split(","))

# Initialize S3 Client
s3Client = boto3.client("s3")

# Set Logger
log = logging.getLogger(__name__)
handler = logging.StreamHandler(sys.stdout)
handler.setFormatter(logging.Formatter('%(asctime)s %(message)s'))
handler.setLevel(logging.INFO)
log.addHandler(handler)
log.setLevel(logging.INFO)

# Read Data
currentProcessDate = datetime.utcnow().date() - timedelta(days=1)
partitionPredicate = "(partition_0 == '{}')".format(currentProcessDate)
datasource0 = glueContext.create_dynamic_frame.from_catalog(database = database, table_name = table, transformation_ctx = "datasource0", push_down_predicate  = partitionPredicate)
if datasource0.count() == 0:
    log.info("No Error Files to Process")
    sys.exit()

applymapping1 = ApplyMapping.apply(frame = datasource0, mappings = [("col0", "string", "Carrier", "string"),("col0", "string", "Carrier Name", "string"), ("col1", "string", "Process Date", "string"), ("col2", "string", "Interchange Date", "string"), ("col3", "string", "Interchange ID", "string"), ("col4", "string", "Conveyance Reference Number", "string"), ("col5", "string", "Action Type", "string"), ("col6", "string", "Voyage Error Counts", "string"), ("col7", "string", "Error Message", "string")], transformation_ctx = "applymapping1")

# Store files as csv partitioned by Carrier Names
path = "s3://" + s3Bucket + "/" + reportLocation + str(currentProcessDate)
df = applymapping1.toDF()
df.repartition("Carrier").write.partitionBy("Carrier").mode("overwrite").option("header","true").csv(path)


# Zip csv files
s3Prefix = reportLocation + str(currentProcessDate) + "/"
filePaths = []
result2 = s3Client.list_objects_v2(Bucket=s3Bucket, Prefix= s3Prefix)
for object in result2["Contents"]:
    if "Carrier" in object["Key"]:
        fileName = re.findall("=([a-zA-z]+)", object["Key"])[0] + "_Errors" + ".csv"
        s3Client.download_file(s3Bucket, object["Key"], fileName)
        filePaths.append(fileName)


with ZipFile("Schedule_Errors.zip", "w", ZIP_DEFLATED) as zip:
   for file in filePaths:
       zip.write(file)

s3Client.upload_file("Schedule_Errors.zip", s3Bucket, s3Prefix + "Schedule_Errors.zip")

# Generate presigned url
# Expires in 90 days (as seconds)
key = s3Prefix + "Schedule_Errors.zip"
url = s3Client.generate_presigned_url(
    ClientMethod='get_object',
    ExpiresIn=7776000,
    Params={
        'Bucket': s3Bucket,
        'Key': key
    })


# Create SES Client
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
        'Data': msg.as_string(),
    })

job.commit()