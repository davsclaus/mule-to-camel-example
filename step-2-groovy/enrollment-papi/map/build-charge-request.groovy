// Charge request for the Payments API. The price comes from the studio, never from the client.
def (request, student, studioClass, reservation) = [variable.request, variable.student, variable.studioClass, variable.reservation]

result = groovy.json.JsonOutput.toJson([
    reference    : reservation.id,
    amount       : studioClass.price,
    customer     : [id: student.id, name: student.name, email: student.email],
    paymentMethod: [type: request.paymentMethod.type, token: request.paymentMethod.token],
    description  : "Matrícula ${studioClass.title}".take(80)
])
