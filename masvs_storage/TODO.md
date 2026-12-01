# TODO

Ways to expose the internal-storage "secret" (`sensitive_info.txt`) to another app (e.g. `masvs_malicious`).

Note: `MODE_WORLD_READABLE` / `MODE_WORLD_WRITEABLE` are not an option. Since API 24 `openFileOutput()` throws a `SecurityException` for them, and `/data/data/<pkg>` is `drwx------` anyway.

- [ ] **1. Insecure `FileProvider` / `ContentProvider`**
  - Declare a provider with `android:exported="true"` or `grantUriPermissions="true"`.
  - Use an overly broad paths XML (e.g. `<files-path path="" />` or `<root-path>`).
    - [ ] `<files-path path="" />`
    - [ ] `<root-path>`
  - Malicious app opens `content://com.themis.masvs_storage.<authority>/...` and reads the file.

- [ ] **2. Write to external / shared storage**
  - Save to `getExternalFilesDir()`, `MediaStore` or `Downloads` instead of `filesDir`.
  - Malicious app reads it from shared storage (behavior depends on API level / scoped storage).

- [ ] **3. Leak through an exported component**
  - Exported activity, service or receiver that returns the file contents.
  - Or a path-traversal bug in one that reads files by a caller-supplied name.

- [ ] **4. World-accessible permissions via `chmod`**
  - `File.setReadable(true, false)` on the file.
  - Also loosen the parent dir (`filesDir`), otherwise the sandbox still blocks access.
  - Mainly demonstrates that the sandbox holds.

- [ ] **5. Backup extraction**
  - `android:allowBackup` defaults to `true` (not set in the manifest).
  - Pull the file with `adb backup` or cloud backup / device transfer.
  - Not another app, but needs no code changes.
