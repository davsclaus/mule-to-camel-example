def (studioClass, charge) = [variable.studioClass, variable.charge]

result = groovy.json.JsonOutput.toJson([
    id       : variable.reservation.id,
    status   : 'CONFIRMED',
    studentId: variable.request.studentId,
    classInfo: [id: studioClass.id, title: studioClass.title, startsAt: studioClass.startsAt],
    amount   : studioClass.price,
    charge   : [id: charge.id, status: charge.status],
    erpSync  : variable.erpSync
])
