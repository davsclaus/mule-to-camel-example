def number = body.NR_DOCUMENTO
assert number != null : 'The ERP sent no document number'

result = groovy.json.JsonOutput.toJson([
    id               : "rcv-$number".toString(),
    reference        : variable.reference,
    status           : body.ST_TITULO == 'L' ? 'SETTLED' : 'OPEN',
    erpDocumentNumber: number
])
