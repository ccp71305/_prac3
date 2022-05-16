#!/bin/bash
set -e

cat <<_EOF_> /home/hadoop/jvm_bootstrap.sh
#!/bin/bash
while true; do
NODEPROVISIONSTATE=\`sed -n '/localInstance [{]/,/[}]/{
/nodeProvisionCheckinRecord [{]/,/[}]/ {
/status: / { p }
/[}]/a
}
/[}]/a
}' /emr/instance-controller/lib/info/job-flow-state.txt | awk ' { print \$2 }'\`
if [ "\$NODEPROVISIONSTATE" == "SUCCESSFUL" ];
then
  sleep 10
  echo `date` : "Running my post provision bootstrap post Hadoop software install"
  echo "Java Before change"
  java -version
  update-alternatives --set java /usr/lib/jvm/java-11-amazon-corretto.x86_64/bin/java
  echo "Java After change"
  java -version
  exit;
fi
echo `date`" : Waiting for Hadoop to install"
sleep 5s
done
_EOF_

echo "Executing /home/hadoop/jvm_bootstrap.sh"
sudo bash /home/hadoop/jvm_bootstrap.sh 2>&1 | tee /home/hadoop/jvm_bootstrap.sh.log &
exit 0