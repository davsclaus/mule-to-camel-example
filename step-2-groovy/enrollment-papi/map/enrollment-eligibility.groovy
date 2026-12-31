// The rules, checked before anything is written. All that fail are returned; the route picks the first.
import java.time.OffsetDateTime

def started = !OffsetDateTime.parse(variable.studioClass.startsAt).isAfter(OffsetDateTime.parse(variable.requestedAt))

def violations = []
if (variable.student.status != 'ACTIVE')     violations << 'STUDENT_INACTIVE'
if (started)                                 violations << 'CLASS_ALREADY_STARTED'
if (variable.studioClass.availableSeats <= 0) violations << 'CLASS_FULL'

result = groovy.json.JsonOutput.toJson([eligible: violations.isEmpty(), violations: violations])
