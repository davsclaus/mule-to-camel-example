result = groovy.json.JsonOutput.toJson([
    studentId    : variable.studentId,   // from the token of the student, never from the request
    classId      : body.classId,
    paymentMethod: [type: 'CARD_TOKEN', token: body.cardToken]
])
