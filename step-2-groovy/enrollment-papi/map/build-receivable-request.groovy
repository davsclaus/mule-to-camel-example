// Receivable for the ERP API. The card is charged already, so it is due on the day it is issued.
def (student, studioClass) = [variable.student, variable.studioClass]

result = groovy.json.JsonOutput.toJson([
    reference       : variable.reservation.id,
    customer        : [document: student.document, name: student.name, email: student.email],
    amount          : studioClass.price,
    issueDate       : variable.businessDate,
    dueDate         : variable.businessDate,
    costCenter      : 'CLASSES',
    description     : "Matrícula ${studioClass.title}".take(60),
    paymentReference: variable.charge.id
])
