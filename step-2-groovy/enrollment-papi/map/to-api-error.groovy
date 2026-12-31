// Error type to HTTP status, public code and message. The cause is only told for 4xx.
def catalog = [
    'ENROLLMENT:STUDENT_NOT_FOUND'    : [404, 'STUDENT_NOT_FOUND', 'Aluno não encontrado'],
    'ENROLLMENT:CLASS_NOT_FOUND'      : [404, 'CLASS_NOT_FOUND', 'Aula não encontrada'],
    'ENROLLMENT:CLASS_FULL'           : [409, 'CLASS_FULL', 'Aula sem vagas'],
    'ENROLLMENT:RESERVATION_EXPIRED'  : [409, 'RESERVATION_EXPIRED', 'A reserva expirou antes da confirmação; o pagamento será estornado'],
    'ENROLLMENT:STUDENT_INACTIVE'     : [422, 'STUDENT_INACTIVE', 'Cadastro do aluno inativo'],
    'ENROLLMENT:CLASS_ALREADY_STARTED': [422, 'CLASS_ALREADY_STARTED', 'A aula já começou'],
    'ENROLLMENT:PAYMENT_DECLINED'     : [422, 'PAYMENT_DECLINED', 'Pagamento não aprovado'],
    'ENROLLMENT:INTEGRATION_ERROR'    : [500, 'INTEGRATION_ERROR', 'Falha de integração'],
    'ENROLLMENT:COMPENSATION_FAILED'  : [500, 'INTEGRATION_ERROR', 'Falha de integração'],
    'ENROLLMENT:ERP_REJECTED'         : [500, 'INTEGRATION_ERROR', 'Falha de integração'],
    'STUDIO:UNAVAILABLE'              : [503, 'UPSTREAM_UNAVAILABLE', 'Um sistema necessário está indisponível; tente novamente com a mesma Idempotency-Key'],
    'PAYMENTS:UNAVAILABLE'            : [503, 'UPSTREAM_UNAVAILABLE', 'Um sistema necessário está indisponível; tente novamente com a mesma Idempotency-Key'],
    'FINERP:UNAVAILABLE'              : [503, 'UPSTREAM_UNAVAILABLE', 'Um sistema necessário está indisponível; tente novamente com a mesma Idempotency-Key'],
    'MULE:RETRY_EXHAUSTED'            : [503, 'UPSTREAM_UNAVAILABLE', 'Um sistema necessário está indisponível; tente novamente com a mesma Idempotency-Key'],
]
def (status, code, message) = catalog[variable.errorType] ?: [500, 'INTERNAL_ERROR', 'Erro inesperado']

def error = [code: code, message: message, correlationId: header['X-Correlation-ID'] ?: exchange.exchangeId]
if (status < 500 && exception?.message) error.details = [exception.message]

result = groovy.json.JsonOutput.toJson([status: status, body: error])
