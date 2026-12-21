#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
ANDROID_DIR="$ROOT/work/android"
MANIFEST="$ANDROID_DIR/app/src/main/AndroidManifest.xml"

test -f "$MANIFEST" || { echo "Android manifest not found: $MANIFEST" >&2; exit 1; }
test -f "$ANDROID_DIR/app/src/main/java/com/valspritefy/core/SpritefyProcessor.kt"
test -f "$ANDROID_DIR/app/src/main/java/com/valspritefy/ui/SpritefyActivity.kt"

python3 - "$MANIFEST" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
text = path.read_text(encoding="utf-8")
activity_name = "com.valspritefy.ui.SpritefyActivity"
if activity_name not in text:
    start = text.find("<application")
    if start < 0:
        raise SystemExit("AndroidManifest.xml has no <application> element")
    end = text.find(">", start)
    if end < 0:
        raise SystemExit("Could not locate <application> opening tag")
    activity = '''
        <activity
            android:name="com.valspritefy.ui.SpritefyActivity"
            android:exported="true"
            android:label="Val Spritefy">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
'''
    text = text[:end + 1] + activity + text[end + 1:]
    path.write_text(text, encoding="utf-8")
    print("Added the Val Spritefy launcher activity.")
else:
    print("Val Spritefy launcher activity already present.")
PY


# The compile-only CI path has no proprietary Qualcomm SDK. Keep the normal app build
# unchanged, but let the workflow opt out of the preBuild QNN staging dependency while
# compiling Kotlin sources only.
python3 - "$ANDROID_DIR/app/build.gradle.kts" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
text = path.read_text(encoding="utf-8")
old = "if (!ncnnOnly) {"
new = 'if (!ncnnOnly && System.getenv("SPRITEFY_KOTLIN_ONLY") != "1") {'
if old in text and new not in text:
    path.write_text(text.replace(old, new, 1), encoding="utf-8")
    print("Added compile-only switch for QNN staging.")
PY


# Register the standalone app module in the unpacked Android host project.
python3 - "$ANDROID_DIR/settings.gradle.kts" <<'PY'
from pathlib import Path
import sys

path = Path(sys.argv[1])
text = path.read_text(encoding="utf-8")
if 'include(":spritefy")' not in text:
    text = text.rstrip() + '\\ninclude(":spritefy")\\n'
    path.write_text(text, encoding="utf-8")
    print("Registered :spritefy in settings.gradle.kts.")
PY

echo "Val Spritefy overlay is ready."
