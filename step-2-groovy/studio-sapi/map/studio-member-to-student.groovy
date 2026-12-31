result = groovy.json.JsonOutput.toJson([
    id      : body.id,
    name    : body.full_name?.trim(),
    email   : body.email?.trim()?.toLowerCase(),
    document: body.tax_id?.replaceAll(/\D/, ''),
    status  : body.active == true ? 'ACTIVE' : 'INACTIVE'
])
