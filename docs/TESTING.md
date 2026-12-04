# Testing Strategy

- **Unit & Fixture Tests (`KotlinServerAnalyzerTest`)**: Verifies positive and negative `.kt` fixtures under `src/test/resources/fixtures/` for every rule (`SK037-R01` .. `SK037-R07`), CLI exit codes (`0`, `1`, `2`), comment/string stripping, and input limit enforcement.
- **Property Tests (`TextPropertiesTest`)**: Uses jqwik to verify idempotence of text normalization and byte-for-byte determinism across repeated analyzer runs.
