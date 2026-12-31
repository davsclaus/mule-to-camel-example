result = groovy.json.JsonOutput.toJson([
    id            : body.id,
    title         : body.name?.trim(),
    modality      : body.kind?.toUpperCase(),
    startsAt      : body.starts_at,
    capacity      : body.capacity,
    availableSeats: Math.max(body.capacity - body.booked, 0),   // the studio accepts overbooking
    price         : [value: body.price_cents / 100, currency: 'BRL']
])
