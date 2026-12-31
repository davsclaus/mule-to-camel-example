def messages = [
    CLASS_FULL           : 'Esta aula lotou. Que tal outro horário?',
    CLASS_NOT_FOUND      : 'Não encontramos esta aula. Atualize a agenda e tente de novo.',
    CLASS_ALREADY_STARTED: 'Esta aula já começou. Escolha um próximo horário.',
    PAYMENT_DECLINED     : 'Pagamento não aprovado. Confira os dados do cartão ou use outro.',
    STUDENT_INACTIVE     : 'Seu cadastro está inativo. Fale com a recepção do estúdio.',
    RESERVATION_EXPIRED  : 'Sua reserva expirou durante o pagamento. O valor será estornado.'
]

result = groovy.json.JsonOutput.toJson([
    code         : body.code ?: 'UNEXPECTED',
    message      : messages[body.code] ?: 'Não foi possível concluir sua inscrição agora. Tente de novo em instantes.',
    correlationId: body.correlationId ?: header['X-Correlation-ID']
])
