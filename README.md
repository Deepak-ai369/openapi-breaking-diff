# openapi-breaking-diff

[![License: MIT](https://img.shields.io/badge/license-MIT-blue.svg)](LICENSE)

Someone renames a query parameter and the mobile app breaks two days later. This tool compares two OpenAPI 3 specs (JSON) and lists the changes that break existing clients. Exit code 1 if it finds any, so you can use it in CI.

Detects: removed paths, removed operations, removed parameters, parameter type changes, new required parameters, removed response codes, new required request bodies.

Limits: JSON specs only (convert YAML first), `$ref` is not resolved, request/response schema bodies are not compared yet.

No dependencies (small built-in JSON parser). Java 11+.

## Run

```bash
mkdir out && javac -d out src/main/java/dev/deepak/openapidiff/*.java
java -cp out dev.deepak.openapidiff.OpenApiDiff samples/v1.json samples/v2.json
```

## Sample output

```
5 breaking change(s):
  - Parameter type changed: query:limit in GET /users (integer -> string)
  - New required parameter: header:tenant in GET /users
  - Response removed: 404 in GET /users
  - Operation removed: DELETE /users
  - Path removed: /orders
```

## License

MIT, see [LICENSE](LICENSE).
