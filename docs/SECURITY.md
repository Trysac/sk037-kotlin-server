# Security and Threat Model

## Threat Model

`kotlin-server` analyzes untrusted Kotlin source files statically.

1. **No Code Execution**: Analyzed `.kt` files are never compiled or executed.
2. **No Network or Environment Access**: Neither the Kotlin library nor the POSIX skill scripts perform network calls or read environment variables.
3. **Resource Limits**:
   - Maximum single file size: 1 MiB (`MAX_FILE_BYTES = 1_048_576`).
   - Maximum files per scan: 5,000 (`MAX_FILES_SCANNED = 5_000`).
   - Maximum brace nesting depth: 256 (`MAX_BRACE_DEPTH = 256`).
   - Error messages are sanitized and capped at 200 characters.
