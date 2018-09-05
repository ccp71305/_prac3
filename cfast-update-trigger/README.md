Build
=====

```
mvn clean verify package
```

Local deployment instructions
=============================
```
aws cloudformation package --template-file template.yaml --s3-bucket rvl001-dev-workspace --s3-prefix stream-reader --output-template-file packaged.yaml
aws cloudformation deploy --template-file packaged.yaml --stack-name stream-reader
```

General deployment instructions
=======================
```
s3_bucket=inttra-deployment
lambda_name=cfast-stream-reader
env=(int|qa|cvt|pr)

cd ../mercury-services
mvn clean verify package

aws cloudformation package --template-file ./cfast-update-trigger/${env}/template.yaml --s3-bucket ${s3_bucket} --s3-prefix ${lambda_name} --output-template-file packaged.yaml
aws cloudformation deploy --template-file ./packaged.yaml --stack-name ${lambda_name}
```