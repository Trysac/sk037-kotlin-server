# Hand fix

The factory exhausted its fix budget with the gates still failing; the code was repaired by hand on 2026-12-03.

- Cause: 27 detekt violations (god object, throws, complexity, KDoc, long regexes) and two failing fixture tests: R06 regex missed CoroutineScope(Job()).launch, R07 ignored expression-body functions
- Fix: split analyzer into Patterns, LineCleaner, BraceCounter, CodeStructure, FunctionSpan, SourceScanner; nested-paren scope regex; expression-body span by indentation; KDoc added
- Effort: about 150 minutes.
