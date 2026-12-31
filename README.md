# Five Mule applications on Apache Camel

[mule-api-led](https://github.com/JohnnyMatteus/mule-api-led) is a public example of an API-led design in Mule 4: a student
enrols in a class from a phone, and five applications hold the seat, charge the card and register the sale in the ERP.
This project has those five applications on Apache Camel, in YAML and without Java, with the same API contracts and the
same answers.

| Folder | What |
|---|---|
| [`original`](original) | The Mule source, unchanged |
| [`step-1-keep-dataweave`](step-1-keep-dataweave) | On Camel, with the DataWeave files of Mule, unchanged |
| [`step-2-groovy`](step-2-groovy) | The result: the same routes, with the mappings in Groovy |
| [`test/replay`](test/replay) | 238 cases recorded on Mule, 40 requests that the API contract refuses, and the script that plays them |
| [`test/citrus`](test/citrus) | Two [Citrus](https://citrusframework.org/) tests: the ERP application, and all five together |
| [`test/chaos`](test/chaos) | Three failure experiments |
| [`test/simulated-systems`](test/simulated-systems) | The studio, the payment processor and the ERP, simulated in Camel |

| Application | Port | What it does |
|---|---|---|
| `student-app-xapi` | 8081 | The API of the phone app |
| `enrollment-papi` | 8082 | The enrolment, step by step, and the undo when a step fails |
| `studio-sapi` | 8083 | Students, classes and seats |
| `finerp-sapi` | 8084 | Receivables in the ERP. The smallest one: start reading here |
| `payments-sapi` | 8085 | Card payments |

![The enrolment application, drawn by the Camel CLI](images/enrolment-overview.png)

## Before you start

You need Java 21 or later, [JBang](https://www.jbang.dev/), and Node.js for the replay script.

**The example needs Camel 4.25**, which is not released yet. The scripts use the latest 4.25.0-SNAPSHOT, see `env.sh`.

## Run

```bash
./chain.sh start step-2-groovy     # all five applications and the simulated systems
./chain.sh enrol                   # one enrolment
./chain.sh enrol tok_declined      # a declined card: the seat is given back
./chain.sh stop
```

To see what happens inside, start with `./chain.sh start step-2-groovy --observe --console`, and then run `camel tui`.

## Test

```bash
(cd test/replay && npm install)
test/replay/replay.sh step-1-keep-dataweave
test/replay/replay.sh step-2-groovy
test/replay/replay.sh step-2-groovy finerp-sapi     # one application
```

The replay starts one application at a time, plays the systems that it calls, and compares every call and every answer
with the recording.

```bash
. ./env.sh
export FINERP_PASSWORD=local PROCESSOR_APIKEY=local STUDIO_APIKEY=local SAPI_CLIENTSECRET=local PAPI_CLIENTSECRET=local
export CITRUS_CAMEL_JBANG_VERSION=4.25.0-SNAPSHOT
(cd test/citrus && $CAMEL test run enrolment.citrus.it.yaml)
```

## From Mule to Camel

| In Mule | In Camel | Where to look |
|---|---|---|
| APIkit router with an OpenAPI contract | `rest` with `openApi`, and the same contract file | `errors.camel.yaml`, `api/openapi.yaml` |
| Flow per operation | Route with the `operationId` as its `direct` name | `finerp-sapi.camel.yaml` |
| `flow-ref` | `to` with `direct` | `finerp-sapi.camel.yaml` |
| `ee:transform` with a `.dwl` file | `transform` with `datasonnet` (step 1) or `groovy` (step 2) | `dw/`, `map/` |
| `set-variable`, `vars.x` | `setVariable`, `variable.x` | `finerp-sapi.camel.yaml` |
| `http:request` | `to` with `http`, in a route of its own | `call-finerp` |
| `until-successful` | `routeConfiguration` with `redeliveryPolicy` | `retry` in `errors.camel.yaml` |
| Global error handler | `routeConfiguration` with `onException` | `errors.camel.yaml` |
| APIkit errors (400, 404, 405, 406, 415) | `clientError`, with a template per status | `errors.camel.yaml` |
| Properties per environment | `application.properties`, and environment variables for the secrets | `application.properties` |

## Good to know

- **The recordings are from Mule, with one fix.** They were made on Mule Community Edition 4.9.0 by Williams Penka (RMIA).
  The original has a defect in `enrollment-papi`: every paid enrolment answers 500, after the card was charged. It was
  fixed before the recording. The source in `original` still has it.
- **The 40 refused requests are not recordings.** They were written for this project from the error catalog in the Mule
  source.
- **Some texts are in Portuguese**, because they are part of the original API.
- **A student can be charged without getting a seat**, when the studio system fails just after the payment. The Mule
  version is designed this way too. `test/chaos/studio-fails-after-charge.chaos` shows it.
- **This is an example.** All systems and data are made up, and there was no load test. `student-app-xapi` trusts the
  `X-Student-Id` header, as in Mule, so it must only be reachable through a gateway that sets that header.
- **An AI assistant (Claude Code) did the migration**, directed and reviewed by a person.

## Credits and licences

- The Mule applications, API contracts, DataWeave files and texts are by [Johnny Santos](https://github.com/JohnnyMatteus/mule-api-led),
  under the MIT licence: [`original/LICENSE`](original/LICENSE). `original` is commit
  [`6c24874`](https://github.com/JohnnyMatteus/mule-api-led/tree/6c248749b877d9daafcbfe4f7487170e6d779743), without the
  `.github` folder and `CLAUDE.md`. The contracts in both steps and the `.dwl` files in step 1 are copies of it.
- The recorded cases are from [mule-api-led-camel](https://github.com/maggwilly/mule-api-led-camel) by Williams Penka,
  under the MIT licence: [`test/replay/cases/LICENSE`](test/replay/cases/LICENSE). That project is another migration of the same
  applications, to Camel on Quarkus. Read about it on the [RMIA blog](https://blog.rmia.io/migrating-mulesoft-applications-to-camel/).
- Everything else is under the [Apache License 2.0](LICENSE).

Mule, MuleSoft and DataWeave are trademarks of their owner. This project is not connected to MuleSoft.
