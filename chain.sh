#!/bin/bash
# chain.sh start <step-1-keep-dataweave|step-2-groovy> [options for camel run, such as --observe --chaos --console] | enrol [card token] | stop
B=$(cd "$(dirname "$0")" && pwd); . $B/env.sh; APPS="student-app-xapi:8081 enrollment-papi:8082 studio-sapi:8083 finerp-sapi:8084 payments-sapi:8085"
export FINERP_PASSWORD=local PROCESSOR_APIKEY=local STUDIO_APIKEY=local SAPI_CLIENTSECRET=local PAPI_CLIENTSECRET=local
case $1 in
start) V=${2%/}; shift 2; [ -d "$B/$V/finerp-sapi" ] || { echo "usage: chain.sh start step-1-keep-dataweave|step-2-groovy"; exit 1; }; mkdir -p $B/logs; m=9870
  # --port is needed with --observe and --console: without it they do not use camel.server.port
  for x in simulated-systems:9090 $APPS; do a=${x%:*}; p=${x#*:}; m=$((m+1)); d=$B/$V/$a; [ $a = simulated-systems ] && d=$B/test/$a
    (cd $d; nohup $CAMEL run . --name=$a --port=$p --prop=camel.management.port=$m "$@" > $B/logs/$a.log 2>&1 &)
    for i in $(seq 60); do curl -s -m 2 -o /dev/null localhost:$p/ && break; sleep 1; done; done; $CAMEL ps;;
enrol) id=corr-$RANDOM; curl -s -w '\nHTTP %{http_code} in %{time_total}s\n' -H "X-Correlation-ID: $id" -H "Idempotency-Key: key-$id" -H 'X-Student-Id: stu-001' -H 'Content-Type: application/json' -d "{\"classId\":\"cls-101\",\"cardToken\":\"${2:-tok_ok_1234}\"}" localhost:8081/api/me/enrollments;;
stop) for x in $APPS simulated-systems:0; do $CAMEL stop ${x%:*} >/dev/null 2>&1; done;;
esac
