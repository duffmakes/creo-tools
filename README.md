# creo-tools

Custom Creo Parametric ribbon buttons, written in Java with the free Object TOOLKIT Java (`com.ptc.pfc`) API.

| Button | What it does |
|---|---|
| Hello (test) | Shows a dialog. Proves the button chain works. |
| Report Materials | Lists every part (all assembly levels) and its material. Read-only. |
| Assign Al6061 | Gives `al6061` to every part with no material, so Mass Properties works. Leaves other parts alone. Doesn't save. |

Every click is logged to `%TEMP%\creo-tools.log`. Any error shows a dialog, so a button never "does nothing".

## First run (Windows PC with Creo)

1. Copy this folder to **`C:\creo-tools`**. The path must have no spaces.
2. **M0:** double-click `scripts\check_env.bat`. Send back `C:\creo-tools\check_env_output.txt`.
   - If it says there's no javac, install a JDK (e.g. Eclipse Temurin) whose version is at least the "Bundled Java" version, then rerun it.
3. Run `scripts\build.bat`. If it fails, send back the output.
4. Run `scripts\install.bat`. It writes `C:\creo-tools\protk.dat`.
5. In Creo, go to **Tools > Auxiliary Applications > Register**, pick `C:\creo-tools\protk.dat`, then click **Start**. The status should read *Running*.
6. Go to **File > Options > Customize Ribbon** and search for "Hello". Add the three commands to a new group, click OK, and click **Hello (test)**.

When something goes wrong, send back `%TEMP%\creo-tools.log`, plus `std.out` and the latest `trail.txt.*` from Creo's working folder.

To load the app automatically, add `toolkit_registry_file C:\creo-tools\protk.dat` to your `config.pro`.

After code changes: in Auxiliary Applications, **Stop** the app, run `build.bat`, then **Start** it again (or restart Creo).

## Settings
`creo-tools.properties` sets `material_name` and `material_dir`. Use forward slashes in paths. `install.bat` finds `al6061.mtl` on its own. The app only changes `pro_material_dir` for the current session, and only if Creo can't find the material otherwise.

The full how-to for adding new buttons will be in `WORKFLOW.md`.

## Dev testing on Linux (no Creo needed)
- `devtest/run.sh` compiles against hand-written PTC stand-ins and runs every button against a fake assembly. It tests our logic only.
- `devtest/compile_real.sh [java-release]` compiles against the real jars in `lib/`, copied from Creo's `Common Files\text\java`. `lib/` is never committed.
