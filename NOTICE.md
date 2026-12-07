# DiAutoPlay - combined work

This project combines two open-source projects into one Android app:

* **DiAuto** (v0.3.12) - AGPL-3.0, a fork of Open Headunit / Headunit Revived,
  originally by Michael A. Reid. Source: https://github.com/shihabal3amri/DiAuto
* **DiPlay** (v0.2.22) - GPL-3.0, based on xcertplay (GPL-3.0). Source: https://github.com/shilapi/xcertplay
  and the DiPlay repository. DiPlay's home/settings UI adapts DiAuto.

The combined work is distributed under the **GNU AGPL-3.0** (see `LICENSE`); GPL-3.0 section 13 allows
GPL-3.0 and AGPL-3.0 code to be combined this way. The complete source for any APK built from this repository
is this repository. Original copyright and third-party notices are preserved under `licenses/`.

Changes made for the merge: both app modules became library modules; DiAuto's native library
`local_hotspot_radio` was renamed `da_local_hotspot_radio`; a handful of clashing resource names in DiAuto
were prefixed `da_`; both original LAUNCHER entries were replaced by one `HomeActivity`.

Android Auto is a trademark of Google. CarPlay is a trademark of Apple Inc. No affiliation or endorsement
by Google, Apple or BYD is implied.
