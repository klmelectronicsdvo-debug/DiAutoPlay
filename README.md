# DiAutoPlay

DiAuto + DiPlay in one app: one icon, a home screen with two tiles.

## Build (easiest)
Windows: extract the ZIP (right-click > Extract All), open the folder, double-click `publish.bat`.
Linux/macOS: `./publish.sh`. It creates a GitHub repo, builds in the cloud and saves `out/DiAutoPlay.apk`.
If the build fails, the window prints the error; the `build-log` artifact on the Actions page has the full log.

## Layout
- `app/`      new host app (HomeActivity; package id from gradle.properties `appId`)
- `diauto/`   DiAuto as a library (+ `contract/`)
- `mobile/`, `common/`, `shared/`  DiPlay
- `MERGE_REPORT.txt`  what the merge changed automatically
- `NOTICE.md`, `LICENSE`, `licenses/`  licences (combined work is AGPL-3.0)
