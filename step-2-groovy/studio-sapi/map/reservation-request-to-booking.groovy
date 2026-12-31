result = groovy.json.JsonOutput.toJson([
    member_id : body.studentId,
    session_id: body.classId,
    hold      : true   // a hold expires by itself when it is not confirmed
])
