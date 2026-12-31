#!/bin/bash
# replay.sh <step-1-keep-dataweave|step-2-groovy> [app] : play the recorded cases, and the requests that must be refused, against the apps, one app at a time
B=$(cd "$(dirname "$0")/../.." && pwd); . $B/env.sh; V=${1%/}
[ -d "$B/$V/finerp-sapi" ] || { echo "usage: replay.sh step-1-keep-dataweave|step-2-groovy [app]"; exit 1; }
O=$B/test/replay/results/$V; mkdir -p $O
export FINERP_PASSWORD=ce-test-finerp-password PROCESSOR_APIKEY=ce-test-processor-apiKey STUDIO_APIKEY=ce-test-studio-apiKey SAPI_CLIENTSECRET=ce-test-sapi-clientSecret PAPI_CLIENTSECRET=ce-test-papi-clientSecret
port() { case $1 in student-app-xapi) echo 8081;; enrollment-papi) echo 8082;; studio-sapi) echo 8083;; finerp-sapi) echo 8084;; payments-sapi) echo 8085;; esac; }
for A in ${2:-finerp-sapi payments-sapi studio-sapi student-app-xapi enrollment-papi}; do
  T=""; for k in finerp processor studio sapi papi; do T="$T --prop=$k.timeoutMs=2000"; done
  (cd $B/$V/$A; exec $CAMEL run . --name=$A $T) > $O/$A.log 2>&1 &
  for i in $(seq 90); do curl -s -m 2 -o /dev/null localhost:$(port $A)/ && break; sleep 1; done; sleep 1
  node $B/test/replay/replay.mjs $A all $O/$A.json
  CASES=refused-cases node $B/test/replay/replay.mjs $A all $O/$A-refused.json
  $CAMEL stop $A >/dev/null; wait
done
