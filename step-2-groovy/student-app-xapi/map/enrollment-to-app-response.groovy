def brl = { value -> 'R$ ' + String.format(Locale.of('pt', 'BR'), '%,.2f', value.toString().toBigDecimal()) }

result = groovy.json.JsonOutput.toJson([
    enrollmentId  : body.id,
    headline      : 'Inscrição confirmada!',
    classTitle    : body.classInfo?.title,
    classStartsAt : body.classInfo?.startsAt,
    amountLabel   : brl(body.amount.value),
    receiptPending: body.erpSync?.status != 'SYNCED'
])
