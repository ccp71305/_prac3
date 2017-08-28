#!/bin/bash
NOW=$(date +"%m.%d.%Y.%H.%M")
PRO=($(ps -ef | grep -i oceanschedules | grep -v grep))
if [ ! -z $PRO ]; then
  date
  echo "Process is running."
else
  date
 echo "Process is not running."
 nohup java -jar /app/oceanschedules-loader/oceanschedules-loader-17-08-23.265.jar config.yaml >> /app/oceanschedules-loader/osloader.log &
fi
