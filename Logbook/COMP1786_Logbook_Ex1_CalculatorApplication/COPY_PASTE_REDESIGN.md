# Copy-Paste Behavior Redesign - Implementation Summary

## Overview
The calculator's copy-paste behavior has been completely redesigned to follow strict, simple rules. The new system only allows copying/pasting data that the app itself produces, ensuring data integrity and preventing clipboard pollution.

## Design Principles

### Rule 1: Two Valid Data Types
The system recognizes only two types of clipboard data:

1. **Expression**: Format `A OP B` (e.g., "15 + 3")
   - Only created when the user has NOT pressed "="
   - `computed == false`

2. **Result**: Single numeric value (e.g., "18")
   - Only created when the user HAS pressed "="
   - `computed == true`
   - No operators, no "=" prefix

Any other text is rejected with an error message.

### Rule 2: Copy Depends on State, Not View

**Copy behavior is determined by `computed` flag:**

- **If `computed == true`** → Copy Result
  - Extract formatted value from `firstOperand`
  - Use `Calculator.format()` for consistent display
  - Plain text, no "=" prefix

- **If `computed == false`** → Copy Expression
  - Read expression directly from `txtExpression`
  - No reformatting or modification
  - Format: "A OP B" (exactly as displayed)

**Copy does NOT depend on which view is long-pressed** (txtExpression or txtResult).

### Rule 3: Paste Validation is Strict

**Paste workflow (in order):**

1. **Step 1**: Read clipboard text
   - If empty → show "Nothing to paste"

2. **Step 2**: Check if it's a valid Expression
   - Must be in format: "A OP B" (three tokens separated by spaces)
   - A and B must parse successfully with `Calculator.parse()`
   - OP must be one of: "+", "-", "−", "×", "÷", "x", "X", "/"
   - If valid → restore `firstOperand`, `currentOp`, `input`, set `computed = false`

3. **Step 3**: Check if it's a valid Result
   - Single numeric value only
   - No "=" prefix, no operators
   - Must parse successfully with `Calculator.parse()`
   - If valid → restore `firstOperand`, clear `input`, set `currentOp = null`, set `computed = true`

4. **Step 4**: Reject if neither
   - Show "Clipboard does not contain calculator data"
   - Never crash

## Implementation Changes

### 1. setupCopyToClipboard()

**Old Behavior:**
- Different handlers for txtResult (auto-paste if empty) and txtExpression (copy only)
- Complex heuristics for guessing copy intent
- Multiple branches with regex patterns

**New Behavior:**
- Both views show consistent popup menu with "Copy" and "Paste" options
- Menu order changed to "Copy" first, "Paste" second
- Both delegate to the same `performNewCopy()` and `performNewPaste()` methods
- Logic is state-based, not view-based

```java
private void setupCopyToClipboard() {
    // Long press on result: show menu with Copy/Paste options
    txtResult.setOnLongClickListener(v -> {
        PopupMenu menu = new PopupMenu(MainActivity.this, txtResult);
        menu.getMenu().add("Copy");
        menu.getMenu().add("Paste");
        menu.setOnMenuItemClickListener(item -> {
            String title = item.getTitle().toString();
            if ("Copy".equals(title)) {
                performNewCopy();
                return true;
            } else if ("Paste".equals(title)) {
                performNewPaste();
                return true;
            }
            return false;
        });
        menu.show();
        return true;
    });

    // Long press on expression: show menu with Copy/Paste options
    txtExpression.setOnLongClickListener(v -> {
        PopupMenu menu = new PopupMenu(MainActivity.this, txtExpression);
        menu.getMenu().add("Copy");
        menu.getMenu().add("Paste");
        menu.setOnMenuItemClickListener(item -> {
            String title = item.getTitle().toString();
            if ("Copy".equals(title)) {
                performNewCopy();
                return true;
            } else if ("Paste".equals(title)) {
                performNewPaste();
                return true;
            }
            return false;
        });
        menu.show();
        return true;
    });
}
```

### 2. performNewCopy()

**Replaces:** `performCopyFromResult()` (old method deleted)

**Logic:**

```
IF computed == true:
    Case A: Copy Result
    - Get formatted value from firstOperand
    - Strip any "=" prefix
    - Copy to clipboard with label "calculator_result"
    - Show "Result copied" toast
ELSE:
    Case B: Copy Expression
    - Get text from txtExpression
    - Copy as-is without modification
    - Copy to clipboard with label "calculator_expression"
    - Show "Expression copied" toast

Always:
    - Haptic feedback (MEDIUM)
    - If nothing to copy, show error toast
```

### 3. performNewPaste()

**Replaces:** `performPasteFromClipboard()` (old method deleted)

**Logic:**

```
Step 1: Read clipboard
    - If null or empty → show "Nothing to paste" and return

Step 2: Try to parse as Expression
    - Call tryParseClipboardAsExpression()
    - If successful → update UI, show success toast, haptic, return

Step 3: Try to parse as Result
    - Call tryParseClipboardAsResult()
    - If successful → update UI, show success toast, haptic, return

Step 4: Reject
    - Show "Clipboard does not contain calculator data"
```

### 4. tryParseClipboardAsExpression()

**New method** - Strict expression validation

```
Input: clipText (clipboard text)

Validation:
1. Split by spaces: must have at least 3 tokens
2. Parse tokens[0] as number A
3. Parse tokens[2..n] as number B
4. Verify tokens[1] is a valid operator

If all valid:
    - firstOperand = sanitized A
    - currentOp = normalized operator
    - input = sanitized B
    - computed = false
    - return true
Else:
    - return false
```

### 5. tryParseClipboardAsResult()

**New method** - Strict result validation

```
Input: clipText (clipboard text)

Validation:
1. Must NOT contain: "=", "+", "-", "×", "÷", "x", "X", "/"
2. Remove formatting commas
3. Must parse successfully with Calculator.parse()

If all valid:
    - firstOperand = sanitized value
    - input = cleared
    - currentOp = null
    - computed = true
    - return true
Else:
    - return false
```

### 6. normalizeOperator()

**New method** - Convert various operator symbols to app's canonical format

```
Input: opStr (operator string)

Mapping:
"+", "+" → getString(R.string.key_add)
"-", "−" → getString(R.string.key_sub)
"x", "X", "×" → getString(R.string.key_mul)
"/", "÷" → getString(R.string.key_divide)

Return: normalized operator or null if not recognized
```

### 7. toast()

**New method** - Simple helper for displaying toast messages

```java
private void toast(String msg) {
    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
}
```

## Methods Deleted

The following complex methods have been removed:

1. **performCopyFromResult()** - Had complex heuristics for guessing intent
2. **performPasteFromClipboard()** - Had 6 different fallback branches with regex

These replacements eliminate:
- Complex branching logic
- Multiple regex patterns
- Debug toast messages
- Fallback heuristics that extract numbers from arbitrary text
- Backwards compatibility with old clipboard formats

## Key Improvements

### 1. Clarity
- Copy logic is simple: check `computed` flag, done
- Paste logic is straightforward: try expression → try result → reject
- No ambiguous branching or heuristics

### 2. Strictness
- Only app-generated data is accepted
- Prevents clipboard pollution from other apps
- No extraction of numbers from arbitrary text
- Clear error messages when data is invalid

### 3. Maintainability
- No regex patterns to debug
- Each step has a clear responsibility
- Easy to extend if new data formats are needed

### 4. User Experience
- Consistent behavior on both views
- Clear menu options
- Predictable validation
- Helpful error messages

## Testing Scenarios

### Copy Scenarios

1. **Copy Expression (computed = false)**
   ```
   User enters: 15 + 3
   Clipboard receives: "15 + 3"
   Toast: "Expression copied"
   ```

2. **Copy Result (computed = true)**
   ```
   User enters: 15 + 3 =
   Clipboard receives: "18"
   Toast: "Result copied"
   ```

3. **Copy when empty**
   ```
   User long-presses with no data
   Toast: "Nothing to copy"
   ```

### Paste Scenarios

1. **Paste Expression**
   ```
   Clipboard: "15 + 3"
   Result: firstOperand="15", currentOp="+", input="3", computed=false
   Display shows: "15 + 3" in txtExpression
   Toast: "Pasted from clipboard"
   ```

2. **Paste Result**
   ```
   Clipboard: "18"
   Result: firstOperand="18", input="", currentOp=null, computed=true
   Display shows: "= 18" in txtResult
   Toast: "Pasted from clipboard"
   ```

3. **Paste Invalid Data**
   ```
   Clipboard: "hello world"
   Result: No state change, display unchanged
   Toast: "Clipboard does not contain calculator data"
   ```

4. **Paste Empty Clipboard**
   ```
   Clipboard: "" or null
   Toast: "Nothing to paste"
   ```

## Clipboard Format

### Expression Format
```
Format: "A OP B"
Example: "15 + 3"
Stored with label: "calculator_expression"
```

### Result Format
```
Format: numeric value only, no operators or "="
Example: "18"
Example: "1,234.56"
Stored with label: "calculator_result"
```

## State Management

The design leverages the calculator's existing state:

- `firstOperand`: First operand or final result value
- `currentOp`: Current operator ("+", "−", "×", "÷") or null
- `input`: Currently entered second operand
- `computed`: Boolean flag
  - true = user pressed "=" and result is displayed
  - false = user is still entering expression

This state accurately represents the calculator's display and is used to determine copy behavior.

## Error Handling

### No Crashes
All validation uses try-catch with Calculator.parse(). Invalid data is safely rejected.

### Clear Messages
- "Nothing to paste" - empty clipboard
- "Clipboard does not contain calculator data" - invalid format
- "Expression copied" - success
- "Result copied" - success
- "Pasted from clipboard" - success

## Backward Compatibility

⚠️ **Breaking Change**: Old clipboard data may not paste correctly if it was in a non-standard format.

**Why this is acceptable:**
- Copy/paste is a convenience feature, not core functionality
- App has better data validation now
- Users will quickly re-copy with new app version
- Standard formats (number or "A OP B") still work

## Performance

- No regex compilation in hot paths
- Simple string operations only
- Early return on validation failure
- No iteration over clipboard history

## Future Enhancements

Possible extensions (not implemented):

1. Support for percentage results (e.g., "15%")
2. Support for multi-step expressions (e.g., "((15+3)*2)/4")
3. Clipboard history integration
4. Copy formatting options (custom separators)

## Summary

The new copy-paste system is **simpler**, **stricter**, and **clearer**. It enforces a clean boundary between app-generated data and external data, preventing corruption while maintaining a smooth user experience.

