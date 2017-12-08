#!/bin/bash
NOW=$(date +"%m.%d.%Y.%H.%M")
PRO=($(ps -ef | grep -i oceanschedules | grep -v grep))
if [ -z $PRO ]; then
  date
  echo "Process is running."
else
  date
 echo "Process is not running."
 nohup java -jar /app/oceanschedules-loader/oceanschedules-loader-$VERSION.jar /app/oceanschedules-loader/config.yaml >> /app/oceanschedules-loader/osloader.log &
fi
