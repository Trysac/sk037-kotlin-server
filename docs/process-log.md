# Process log: sk037

Written from the factory ledger; the last gate rounds were repaired by hand.

## Time

- Generation and fix rounds in the factory: 3881 s of model time
- Hand fix: 150 min

## Tokens

- Calls: 14
- input_tokens: 1768028
- output_tokens: 110682
- Cost: USD 3.5057

| Phase | Calls | Input | Output | USD |
|---|---|---|---|---|
| fix-1 | 3 | 426770 | 8042 | 0.4547 |
| fix-2 | 3 | 461730 | 8469 | 0.4850 |
| fix-3 | 3 | 532405 | 8685 | 0.5324 |
| fix-4 | 2 | 323666 | 3527 | 0.3005 |
| generation | 3 | 23457 | 81959 | 1.7330 |

## Errors, causes and fixes

- The factory ran out of its fix budget with the gates still failing.
- Hand fix cause: 27 detekt violations (god object, throws, complexity, KDoc, long regexes) and two failing fixture tests: R06 regex missed CoroutineScope(Job()).launch, R07 ignored expression-body functions
- Hand fix: split analyzer into Patterns, LineCleaner, BraceCounter, CodeStructure, FunctionSpan, SourceScanner; nested-paren scope regex; expression-body span by indentation; KDoc added

## Decisions

- See docs/decisions/.

## Verification

- The factory gate image ran scripts/check.sh to exit 0 after the hand fix.
