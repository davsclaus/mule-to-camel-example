def states = [held: 'HELD', confirmed: 'CONFIRMED', cancelled: 'CANCELLED']

def status = states[body.state]
if (!status) throw new IllegalArgumentException("Estado de booking desconhecido: ${body.state}")

def reservation = [id: body.booking_id, studentId: body.member_id, classId: body.session_id, status: status]
if (body.hold_expires_at != null) reservation.expiresAt = body.hold_expires_at

result = groovy.json.JsonOutput.toJson(reservation)
